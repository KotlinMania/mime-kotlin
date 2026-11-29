// port-lint: source parse.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.mime

import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.asBytes
import io.github.kotlinmania.rustlang.core.str.len
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.error.Error as StdError

@HiddenFromObjC
public sealed class ParseError :
    Exception(),
    StdError {
    public data object MissingSlash : ParseError()

    public data object MissingEqual : ParseError()

    public data object MissingQuote : ParseError()

    public data class InvalidToken(
        public val pos: Int,
        public val byte: Int,
    ) : ParseError()

    internal fun s(): String =
        when (this) {
            MissingSlash -> "a slash (/) was missing between the type and subtype"
            MissingEqual -> "an equals sign (=) was missing between a parameter and its value"
            MissingQuote -> "a quote (\") was missing from a parameter value"
            is InvalidToken -> "an invalid token was encountered"
        }

    override fun description(): String = this.s()

    public fun fmt(f: StringBuilder) {
        f.append(toString())
    }

    override val message: String get() = toString()

    override fun toString(): String =
        when (this) {
            is InvalidToken -> "${this.s()}, ${byte.toString(16).uppercase()} at position $pos"
            else -> this.s()
        }
}

internal fun MimeIter.nextResult(): Result<Mime, String>? {
    val start = this.pos
    val bytes = this.source.asBytes()
    val len = bytes.len()
    if (start >= len) {
        return null
    }
    // Try parsing the whole remaining slice, until the end
    return when (val matchVal = parseResult(this.source.substring(start until this.source.len()))) {
        is Result.Ok -> {
            this.pos = len
            Result.Ok(matchVal.value)
        }
        is Result.Err -> {
            when (val err = matchVal.error) {
                is ParseError.InvalidToken -> {
                    val pos = err.pos
                    // The first token is immediately found to be wrong by parse. Skip it
                    if (pos == 0) {
                        this.pos += 1
                        return this.nextResult()
                    }
                    val slice = this.source.substring(start until start + pos)
                    // Try parsing the longest slice (until the first invalid token)
                    when (val subResult = parseResult(slice)) {
                        is Result.Ok -> {
                            this.pos = start + pos + 1
                            Result.Ok(subResult.value)
                        }
                        is Result.Err -> {
                            if (start + pos < len) {
                                // Skip this invalid slice,
                                // try parsing the remaining slice in the next iteration
                                this.pos = start + pos
                                Result.Err(slice)
                            } else {
                                null
                            }
                        }
                    }
                }
                // Do not process any other error condition: the slice is malformed and
                // no character is found to be invalid: a character is missing
                else -> null
            }
        }
    }
}

@HiddenFromObjC
public fun parseResult(s: String): Result<Mime, ParseError> {
    if (s == "*/*") {
        return Result.Ok(STAR_STAR)
    }

    val bytes = s.asBytes()
    val len = bytes.len()
    var i = 0

    var start: Int
    val slash: Int
    // toplevel
    while (true) {
        if (i >= len) {
            return Result.Err(ParseError.MissingSlash)
        }
        val c = bytes[i]
        when {
            isToken(c) -> i++
            c == 47u.toUByte() && i > 0 -> {
                slash = i
                start = i + 1
                i++
                break
            }
            else -> return Result.Err(ParseError.InvalidToken(pos = i, byte = c.toInt()))
        }
    }

    // sublevel
    var plus: Int? = null
    while (true) {
        if (i >= len) {
            return Result.Ok(
                Mime(
                    source = Source.Dynamic(toAsciiLowercase(s)),
                    slash = slash,
                    plus = plus,
                    params = ParamSource.None,
                ),
            )
        }
        val c = bytes[i]
        when {
            c == 43u.toUByte() && i > start -> {
                plus = i
                i++
            }
            c == 59u.toUByte() && i > start -> {
                start = i
                i++
                break
            }
            isToken(c) -> i++
            else -> return Result.Err(ParseError.InvalidToken(pos = i, byte = c.toInt()))
        }
    }

    // params
    val params =
        when (val tryResult = paramsFromStr(s, bytes, i, start)) {
            is Result.Ok -> tryResult.value
            is Result.Err -> return Result.Err(tryResult.error)
        }

    val src =
        when (params) {
            is ParamSource.Utf8 -> toAsciiLowercase(s)
            is ParamSource.Custom -> lowerAsciiWithParams(s, params.field0, params.field1)
            ParamSource.None -> {
                // Chop off the empty list
                toAsciiLowercase(s.substring(0 until start))
            }
        }

    return Result.Ok(
        Mime(
            source = Source.Dynamic(src),
            slash = slash,
            plus = plus,
            params = params,
        ),
    )
}

public fun parse(s: String): Mime =
    parseResult(s).unwrapOrElse { err -> throw err }

private fun paramsFromStr(
    s: String,
    bytes: List<UByte>,
    iterStart: Int,
    initialStart: Int,
): Result<ParamSource, ParseError> {
    val semicolon = initialStart
    var start = initialStart + 1
    var params: ParamSource = ParamSource.None
    var i = iterStart
    val len = bytes.len()

    paramsLoop@ while (start < s.len()) {
        val name: Indexed

        // name
        nameLoop@ while (true) {
            if (i >= len) {
                return Result.Err(ParseError.MissingEqual)
            }
            val c = bytes[i]
            when {
                c == 32u.toUByte() && i == start -> {
                    start = i + 1
                    i++
                    continue@paramsLoop
                }
                isToken(c) -> i++
                c == 61u.toUByte() && i > start -> {
                    name = Indexed(start, i)
                    start = i + 1
                    i++
                    break@nameLoop
                }
                else -> return Result.Err(ParseError.InvalidToken(pos = i, byte = c.toInt()))
            }
        }

        val value: Indexed
        // values must be restrict-name-char or "anything goes"
        var isQuoted = false

        valueLoop@ while (true) {
            if (isQuoted) {
                if (i >= len) {
                    return Result.Err(ParseError.MissingQuote)
                }
                val c = bytes[i]
                when {
                    c == 34u.toUByte() && i > start -> {
                        value = Indexed(start, i)
                        i++
                        break@valueLoop
                    }
                    isRestrictedQuotedChar(c) -> i++
                    else -> return Result.Err(ParseError.InvalidToken(pos = i, byte = c.toInt()))
                }
            } else {
                if (i >= len) {
                    value = Indexed(start, s.len())
                    start = s.len()
                    break@valueLoop
                }
                val c = bytes[i]
                when {
                    c == 34u.toUByte() && i == start -> {
                        isQuoted = true
                        start = i + 1
                        i++
                    }
                    isToken(c) -> i++
                    c == 59u.toUByte() && i > start -> {
                        value = Indexed(start, i)
                        start = i + 1
                        i++
                        break@valueLoop
                    }
                    else -> return Result.Err(ParseError.InvalidToken(pos = i, byte = c.toInt()))
                }
            }
        }

        if (isQuoted) {
            wsLoop@ while (true) {
                if (i >= len) {
                    // eof
                    start = s.len()
                    break@wsLoop
                }
                val c = bytes[i]
                when (c) {
                    59u.toUByte() -> {
                        // next param
                        start = i + 1
                        i++
                        break@wsLoop
                    }
                    32u.toUByte() -> {
                        // skip whitespace
                        i++
                    }
                    else -> return Result.Err(ParseError.InvalidToken(pos = i, byte = c.toInt()))
                }
            }
        }

        when (val current = params) {
            is ParamSource.Utf8 -> {
                val base = current.value + 2
                val charset = Indexed(base, "charset".len() + base)
                val utf8 = Indexed(charset.second + 1, charset.second + "utf-8".len() + 1)
                params =
                    ParamSource.Custom(
                        semicolon,
                        mutableListOf(Pair(charset, utf8), Pair(name, value)),
                    )
            }
            is ParamSource.Custom -> {
                current.field1.add(Pair(name, value))
            }
            ParamSource.None -> {
                if (semicolon + 2 == name.first &&
                    nameEqStr(CHARSET, s.substring(name.first until name.second))
                ) {
                    if (nameEqStr(UTF_8, s.substring(value.first until value.second))) {
                        params = ParamSource.Utf8(semicolon)
                        continue@paramsLoop
                    }
                }
                params = ParamSource.Custom(semicolon, mutableListOf(Pair(name, value)))
            }
        }
    }
    return Result.Ok(params)
}

private fun lowerAsciiWithParams(
    s: String,
    semi: Int,
    params: List<Pair<Indexed, Indexed>>,
): String {
    val owned = StringBuilder(s)
    for (k in 0 until semi) {
        val ch = owned[k]
        if (ch in 'A'..'Z') {
            owned[k] = (ch.code + 0x20).toChar()
        }
    }

    for ((nameIdx, valueIdx) in params) {
        for (k in nameIdx.first until nameIdx.second) {
            val ch = owned[k]
            if (ch in 'A'..'Z') {
                owned[k] = (ch.code + 0x20).toChar()
            }
        }
        // Since we just converted this part of the string to lowercase,
        // we can skip the case-insensitive check and compare directly.
        if (owned.substring(nameIdx.first, nameIdx.second) == CHARSET.source) {
            for (k in valueIdx.first until valueIdx.second) {
                val ch = owned[k]
                if (ch in 'A'..'Z') {
                    owned[k] = (ch.code + 0x20).toChar()
                }
            }
        }
    }

    return owned.toString()
}

internal val TOKEN_MAP: BooleanArray =
    booleanArrayOf(
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        true,
        false,
        true,
        true,
        true,
        true,
        true,
        false,
        false,
        true,
        true,
        false,
        true,
        true,
        false,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        false,
        false,
        false,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        true,
        false,
        true,
        false,
        true,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
        false,
    )

internal fun isToken(c: UByte): Boolean = TOKEN_MAP[c.toInt()]

internal fun isRestrictedQuotedChar(c: UByte): Boolean = c > 31u.toUByte() && c != 127u.toUByte()
