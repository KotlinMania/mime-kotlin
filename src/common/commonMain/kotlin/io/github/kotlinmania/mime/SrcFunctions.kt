package io.github.kotlinmania.mime

import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.asBytes
import io.github.kotlinmania.rustlang.core.str.len

private fun asciiLowerByte(b: UByte): UByte =
    if (b in 0x41u..0x5au) (b + 0x20u).toUByte() else b

internal fun toAsciiLowercase(s: String): String {
    var hasUpper = false
    for (ch in s) {
        if (ch in 'A'..'Z') {
            hasUpper = true
            break
        }
    }
    if (!hasUpper) return s
    val out = StringBuilder(s.len())
    for (ch in s) {
        out.append(if (ch in 'A'..'Z') (ch.code + 0x20).toChar() else ch)
    }
    return out.toString()
}

// Mime ============
internal fun eqAscii(a: String, b: String): Boolean {
    val aBytes = a.asBytes()
    val bBytes = b.asBytes()
    if (aBytes.len() != bBytes.len()) return false
    for (idx in 0 until aBytes.len()) {
        if (asciiLowerByte(aBytes[idx]) != asciiLowerByte(bBytes[idx])) {
            return false
        }
    }
    return true
}

internal fun mimeEqStr(mime: Mime, s: String): Boolean =
    when (val matchVal1 = mime.params) {
        is ParamSource.Utf8 -> {
            val semicolon1 = matchVal1.value
            if (mime.source.asRef().len() == s.len()) {
                eqAscii(mime.source.asRef(), s)
            } else {
                paramsEq(semicolon1, mime.source.asRef(), s)
            }
        }
        else -> {
            when (val semicolon = mime.semicolon()) {
                null -> eqAscii(mime.source.asRef(), s)
                else -> paramsEq(semicolon, mime.source.asRef(), s)
            }
        }
    }

internal fun paramsEq(semicolon: Int, a: String, b: String): Boolean {
    if (b.len() < semicolon + 1) return false
    if (!eqAscii(a.substring(0 until semicolon), b.substring(0 until semicolon))) return false

    // check for quotes, LWS, and for case sensitive names
    var a2 = a.substring(semicolon + 1)
    var b2 = b.substring(semicolon + 1)
    var sensitive: Boolean

    while (true) {
        a2 = a2.trim()
        b2 = b2.trim()

        val aEmpty = a2.len() == 0
        val bEmpty = b2.len() == 0
        when {
            aEmpty && bEmpty -> return true
            aEmpty || bEmpty -> return false
        }

        // name
        val aIdx = a2.indexOf('=').takeIf { it >= 0 } ?: return false
        val aName = a2.substring(0 until aIdx).trimStart()
        val bIdx = b2.indexOf('=').takeIf { it >= 0 } ?: return false
        val bName = b2.substring(0 until bIdx).trimStart()
        if (!eqAscii(aName, bName)) {
            return false
        }
        sensitive = !nameEqStr(CHARSET, aName)
        a2 = a2.substring(0 until aIdx)
        b2 = b2.substring(0 until bIdx)

        // value
        val aQuoted =
            if (a2.asBytes()[0] == 34u.toUByte()) {
                a2 = a2.substring(1)
                true
            } else {
                false
            }
        val bQuoted =
            if (b2.asBytes()[0] == 34u.toUByte()) {
                b2 = b2.substring(1)
                true
            } else {
                false
            }

        val aEnd =
            if (aQuoted) {
                a2.indexOf('"').takeIf { it >= 0 } ?: return false
            } else {
                a2.indexOf(';').takeIf { it >= 0 } ?: a2.len()
            }

        val bEnd =
            if (bQuoted) {
                b2.indexOf('"').takeIf { it >= 0 } ?: return false
            } else {
                b2.indexOf(';').takeIf { it >= 0 } ?: b2.len()
            }

        if (sensitive) {
            if (!eqAscii(a2.substring(0 until aEnd), b2.substring(0 until bEnd))) {
                return false
            }
        } else {
            if (a2.substring(0 until aEnd) != b2.substring(0 until bEnd)) {
                return false
            }
        }
        a2 = a2.substring(aEnd)
        b2 = b2.substring(bEnd)
    }
}

// Name ============
internal fun nameEqStr(name: Name, s: String): Boolean =
    if (name.insensitive) {
        eqAscii(name.source, s)
    } else {
        name.source == s
    }

public fun String.eq(mime: Mime): Boolean = mimeEqStr(mime, this)

public fun String.eq(other: Name): Boolean = nameEqStr(other, this)

internal fun fromStr(s: String): Mime =
    Mime.fromStrResult(s).unwrapOrElse { err -> throw err }
