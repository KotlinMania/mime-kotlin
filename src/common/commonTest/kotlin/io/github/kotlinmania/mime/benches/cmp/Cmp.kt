// port-lint: source benches/cmp.rs
package io.github.kotlinmania.mime.benches.cmp

import io.github.kotlinmania.mime.TEXT
import io.github.kotlinmania.mime.TEXT_CSS
import io.github.kotlinmania.mime.TEXT_PLAIN_UTF_8
import io.github.kotlinmania.mime.TEXT_XML
import io.github.kotlinmania.mime.parse
import io.github.kotlinmania.rustlang.core.str.len
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

public class Bencher {
    public var bytes: ULong = 0uL
    public var iterations: Int = 0
        private set

    public fun <R> iter(block: () -> R): R {
        iterations++
        return block()
    }
}

public fun benchEqParsed(b: Bencher) {
    val mime = parse("text/plain; charset=utf-8")
    b.bytes = mime.asRef().len().toULong()
    b.iter {
        assertEquals(TEXT_PLAIN_UTF_8, mime)
    }
}

public fun benchEqConsts(b: Bencher) {
    val mime = TEXT_PLAIN_UTF_8
    b.bytes = mime.asRef().len().toULong()
    b.iter {
        assertEquals(TEXT_PLAIN_UTF_8, mime)
    }
}

public fun benchNeConsts(b: Bencher) {
    val one = TEXT_XML
    val two = TEXT_CSS
    b.bytes = one.asRef().len().toULong()
    b.iter {
        assertNotEquals(one, two)
    }
}

public fun benchEqType(b: Bencher) {
    val mime = TEXT_PLAIN_UTF_8
    val name = TEXT
    b.bytes = name.asRef().len().toULong()
    b.iter {
        assertEquals(name, mime.type())
    }
}

class CmpBenchTest {
    @Test
    fun runCmpBenchmarks() {
        val b = Bencher()
        benchEqParsed(b)
        benchEqConsts(b)
        benchNeConsts(b)
        benchEqType(b)
        assertEquals(4, b.iterations)
    }
}
