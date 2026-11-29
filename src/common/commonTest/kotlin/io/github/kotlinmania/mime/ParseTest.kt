// port-lint: tests parse.rs
package io.github.kotlinmania.mime

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ParseTest {
    @Test
    fun testLookupTables() {
        for ((i, valid) in TOKEN_MAP.withIndex()) {
            val c = i.toChar()
            val should =
                when {
                    c in 'a'..'z' ||
                        c in 'A'..'Z' ||
                        c in '0'..'9' ||
                        c == '!' ||
                        c == '#' ||
                        c == '$' ||
                        c == '%' ||
                        c == '&' ||
                        c == '\'' ||
                        c == '*' ||
                        c == '+' ||
                        c == '-' ||
                        c == '.' ||
                        c == '^' ||
                        c == '_' ||
                        c == '`' ||
                        c == '|' ||
                        c == '~' -> true
                    else -> false
                }
            assertEquals(should, valid, "'$c' ($i) should be $should")
        }
    }

    @Test
    fun testParseIterator() {
        run {
            val iter = MimeIter.new("application/json, application/json")
            assertTrue(iter.toString().startsWith("MimeIter"))
            assertEquals(parse("application/json"), (iter.next() as MimeIter.Item.Ok).mime)
            assertEquals(parse("application/json"), (iter.next() as MimeIter.Item.Ok).mime)
            assertFalse(iter.hasNext())
        }

        run {
            val iter = MimeIter.new("application/json")
            assertEquals(parse("application/json"), (iter.next() as MimeIter.Item.Ok).mime)
            assertFalse(iter.hasNext())
        }

        run {
            val iter = MimeIter.new("application/json;  ")
            assertEquals(parse("application/json"), (iter.next() as MimeIter.Item.Ok).mime)
            assertFalse(iter.hasNext())
        }
    }

    @Test
    fun testParseIteratorInvalid() {
        val iter = MimeIter.new("application/json, invalid, application/json")
        assertEquals(parse("application/json"), (iter.next() as MimeIter.Item.Ok).mime)
        assertEquals("invalid", (iter.next() as MimeIter.Item.Err).slice)
        assertEquals(parse("application/json"), (iter.next() as MimeIter.Item.Ok).mime)
        assertFalse(iter.hasNext())
    }

    @Test
    fun testParseIteratorAllInvalid() {
        // Exercises all-invalid input ("application, text") where the first slice yields Err and the
        // trailing malformed token without a slash terminates iteration, alongside the literal
        // "application/json, text/html" string from upstream parse.rs.
        val allInvalid = MimeIter.new("application, text")
        assertEquals("application", (allInvalid.next() as MimeIter.Item.Err).slice)
        assertFalse(allInvalid.hasNext())

        val validPair = MimeIter.new("application/json, text/html")
        assertEquals(parse("application/json"), (validPair.next() as MimeIter.Item.Ok).mime)
        assertEquals(parse("text/html"), (validPair.next() as MimeIter.Item.Ok).mime)
        assertFalse(validPair.hasNext())
    }
}
