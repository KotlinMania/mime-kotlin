// port-lint: source benches/parse.rs
package io.github.kotlinmania.mime.benches.parse

import io.github.kotlinmania.mime.benches.cmp.Bencher
import io.github.kotlinmania.mime.parse
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.asBytes
import kotlin.test.Test
import kotlin.test.assertEquals

public fun benchFromStr(b: Bencher) {
    val s = "text/plain"
    b.bytes = s.asBytes().len().toULong()
    b.iter { parse(s) }
}

public fun benchFromStrCharsetUtf8(b: Bencher) {
    val s = "text/plain; charset=utf-8"
    b.bytes = s.asBytes().len().toULong()
    b.iter { parse(s) }
}

public fun benchFromStrExtended(b: Bencher) {
    val s = "text/plain; charset=utf-8; foo=bar"
    b.bytes = s.asBytes().len().toULong()
    b.iter { parse(s) }
}

class ParseBenchTest {
    @Test
    fun runParseBenchmarks() {
        val b = Bencher()
        benchFromStr(b)
        benchFromStrCharsetUtf8(b)
        benchFromStrExtended(b)
        assertEquals(3, b.iterations)
    }
}
