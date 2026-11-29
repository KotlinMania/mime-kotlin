// port-lint: source benches/fmt.rs
package io.github.kotlinmania.mime.benches.fmt

import io.github.kotlinmania.mime.TEXT_PLAIN_UTF_8
import io.github.kotlinmania.mime.benches.cmp.Bencher
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.asBytes
import kotlin.test.Test
import kotlin.test.assertEquals

public fun benchFmt(b: Bencher) {
    val mime = TEXT_PLAIN_UTF_8
    b.bytes =
        mime
            .toString()
            .asBytes()
            .len()
            .toULong()
    val s = StringBuilder(64)
    b.iter {
        s.append(mime.toString())
        assertEquals("text/plain; charset=utf-8", s.toString())
        s.setLength(0)
    }
}

class FmtBenchTest {
    @Test
    fun runFmtBenchmark() {
        val b = Bencher()
        benchFmt(b)
        assertEquals(1, b.iterations)
    }
}
