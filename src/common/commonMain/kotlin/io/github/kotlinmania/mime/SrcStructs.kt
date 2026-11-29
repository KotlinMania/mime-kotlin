@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.mime

import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.cmp
import io.github.kotlinmania.rustlang.core.str.len
import kotlin.native.HiddenFromObjC
import io.github.kotlinmania.rustlang.core.error.Error as StdError

/**
 * A single `(name, value)` media-type parameter entry yielded by [Params].
 */
public data class ParamEntry(
    public val name: Name,
    public val value: Name,
) {
    /** Alias for [name] preserving tuple-style property access. */
    public val first: Name get() = name

    /** Alias for [value] preserving tuple-style property access. */
    public val second: Name get() = value
}

/**
 * Bounds on the remaining length of a [Params] iterator.
 */
public data class ParamsSizeHint(
    public val lower: Int,
    public val upper: Int?,
) {
    /** Alias for [lower] preserving tuple-style property access. */
    public val first: Int get() = lower

    /** Alias for [upper] preserving tuple-style property access. */
    public val second: Int? get() = upper
}

/**
 * A parsed mime or media type.
 */
public class Mime internal constructor(
    internal val source: Source,
    internal val slash: Int,
    internal val plus: Int?,
    internal val params: ParamSource,
) : Comparable<Mime> {
    public fun clone(): Mime = Mime(source, slash, plus, params)

    /**
     * Get the top level media type for this [Mime].
     */
    public fun type(): Name =
        Name(
            source = this.source.asRef().substring(0 until this.slash),
            insensitive = true,
        )

    /**
     * Get the subtype of this [Mime].
     */
    public fun subtype(): Name {
        val end = this.plus ?: (this.semicolon() ?: this.source.asRef().len())
        return Name(
            source = this.source.asRef().substring(this.slash + 1 until end),
            insensitive = true,
        )
    }

    /**
     * Get an optional +suffix for this [Mime].
     */
    public fun suffix(): Name? {
        val end = this.semicolon() ?: this.source.asRef().len()
        return this.plus?.let { idx ->
            Name(
                source = this.source.asRef().substring(idx + 1 until end),
                insensitive = true,
            )
        }
    }

    /**
     * Look up a parameter by [Name].
     */
    public fun getParam(attr: Name): Name? =
        this
            .params()
            .asSequence()
            .firstOrNull { entry -> attr == entry.name }
            ?.value

    /**
     * Look up a parameter by name string.
     */
    public fun getParam(attr: String): Name? =
        this
            .params()
            .asSequence()
            .firstOrNull { entry -> nameEqStr(entry.name, attr) }
            ?.value

    /**
     * Returns an iterator over the parameters.
     */
    public fun params(): Params {
        val inner =
            when (val matchVal = this.params) {
                is ParamSource.Utf8 -> ParamsInner.Utf8
                is ParamSource.Custom ->
                    ParamsInner.Custom(
                        source = this.source,
                        params = matchVal.field1,
                    )
                ParamSource.None -> ParamsInner.None
            }
        return Params(inner)
    }

    /**
     * Return a `String` of the [Mime]'s ["essence"][essence].
     *
     * [essence]: https://mimesniff.spec.whatwg.org/#mime-type-essence
     */
    public fun essenceStr(): String {
        val end = this.semicolon() ?: this.source.asRef().len()
        return this.source.asRef().substring(0 until end)
    }

    internal fun hasParams(): Boolean = this.params !is ParamSource.None

    internal fun semicolon(): Int? =
        when (val matchVal = this.params) {
            is ParamSource.Utf8 -> matchVal.value
            is ParamSource.Custom -> matchVal.field0
            ParamSource.None -> null
        }

    internal fun atom(): Int =
        when (val matchVal = this.source) {
            is Source.Atom -> matchVal.field0.toInt()
            else -> 0
        }

    public fun asStr(): String = this.source.asRef()

    public fun asRef(): String = this.source.asRef()

    public fun eq(other: Mime): Boolean {
        val a = this.atom()
        val b = other.atom()
        return if (a == 0 || b == 0) {
            mimeEqStr(this, other.source.asRef())
        } else {
            a == b
        }
    }

    public fun eq(s: String): Boolean = mimeEqStr(this, s)

    @HiddenFromObjC
    public fun cmp(other: Mime): Ordering = this.source.asRef().cmp(other.source.asRef())

    @HiddenFromObjC
    public fun partialCmp(other: Mime): Ordering = this.cmp(other)

    override fun compareTo(other: Mime): Int = this.cmp(other).toInt()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return when (other) {
            is Mime -> eq(other)
            is String -> eq(other)
            else -> false
        }
    }

    override fun hashCode(): Int = toAsciiLowercase(this.source.asRef()).hashCode()

    override fun toString(): String = this.source.asRef()

    @HiddenFromObjC
    public fun fmtDebug(f: StringBuilder) {
        DebugTuple(f, "Mime").field(this.source.asRef()).finish()
    }

    public companion object {
        @HiddenFromObjC
        public fun fromStrResult(s: String): Result<Mime, FromStrError> =
            parseResult(s).mapErr { e -> FromStrError(inner = e) }
    }
}

/**
 * An iterator of parsed mime values.
 */
public class MimeIter(
    private val sourceText: String,
) : Iterator<MimeIter.Item> {
    internal var pos: Int = 0
    private var cached: Item? = null
    private var done: Boolean = false

    internal val source: String get() = sourceText

    public fun clone(): MimeIter {
        val copy = MimeIter(sourceText)
        copy.pos = pos
        copy.cached = cached
        copy.done = done
        return copy
    }

    /** Result variant returned by the iterator: either a parsed [Mime] or the offending substring. */
    public sealed class Item {
        public data class Ok(
            public val mime: Mime,
        ) : Item()

        public data class Err(
            public val slice: String,
        ) : Item()
    }

    private fun advance(): Item? =
        when (val nextVal = nextResult()) {
            null -> null
            is Result.Ok -> Item.Ok(nextVal.value)
            is Result.Err -> Item.Err(nextVal.error)
        }

    private fun ensureCached() {
        if (done || cached != null) return
        val nxt = advance()
        if (nxt == null) {
            done = true
        } else {
            cached = nxt
        }
    }

    override fun hasNext(): Boolean {
        ensureCached()
        return !done
    }

    override fun next(): Item {
        if (!hasNext()) {
            throw NoSuchElementException()
        }
        val current = cached ?: throw NoSuchElementException()
        cached = null
        return current
    }

    override fun toString(): String =
        buildString {
            DebugStruct(this, "MimeIter")
                .field("pos", pos)
                .field("source", sourceText)
                .finish()
        }

    public companion object {
        /**
         * A new iterator over mimes or media types.
         */
        public fun new(s: String): MimeIter = MimeIter(s)
    }
}

/**
 * A section of a [Mime].
 *
 * For instance, for the Mime `image/svg+xml`, it contains 3 [Name]s,
 * `image`, `svg`, and `xml`.
 *
 * In most cases, [Name]s are compared ignoring case.
 */
public class Name internal constructor(
    internal val source: String,
    internal val insensitive: Boolean,
) : Comparable<Name> {
    public fun clone(): Name = Name(source, insensitive)

    /**
     * Get the value of this [Name] as a string.
     */
    public fun asStr(): String = this.source

    public fun asRef(): String = this.source

    public fun eq(other: Name): Boolean =
        if (insensitive || other.insensitive) {
            eqAscii(source, other.source)
        } else {
            source == other.source
        }

    public fun eq(other: String): Boolean = nameEqStr(this, other)

    @HiddenFromObjC
    public fun cmp(other: Name): Ordering = this.source.cmp(other.source)

    override fun compareTo(other: Name): Int = this.cmp(other).toInt()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return when (other) {
            is Name -> nameEqStr(this, other.source)
            is String -> nameEqStr(this, other)
            else -> false
        }
    }

    override fun hashCode(): Int =
        if (insensitive) toAsciiLowercase(source).hashCode() else source.hashCode()

    override fun toString(): String = this.source

    public companion object
}

/**
 * An error when parsing a [Mime] from a string.
 */
@HiddenFromObjC
public class FromStrError internal constructor(
    public val inner: ParseError,
) : Exception("mime parse error: $inner"),
    StdError {
    internal fun s(): String = "mime parse error"

    override fun description(): String = this.s()

    override val message: String get() = "${this.s()}: ${this.inner}"

    override fun toString(): String = "${this.s()}: ${this.inner}"

    override fun equals(other: Any?): Boolean = other is FromStrError && inner == other.inner

    override fun hashCode(): Int = inner.hashCode()

    public companion object
}

internal data class Indexed(
    val field0: Int,
    val field1: Int,
) {
    val first: Int get() = field0
    val second: Int get() = field1

    fun clone(): Indexed = Indexed(field0, field1)
}

/**
 * An iterator over the parameters of a MIME.
 */
public class Params internal constructor(
    private var inner: ParamsInner,
) : Iterator<ParamEntry> {
    private var cached: ParamEntry? = null
    private var done: Boolean = false

    private fun advance(): ParamEntry? =
        when (val current = inner) {
            ParamsInner.Utf8 -> {
                val entry = ParamEntry(CHARSET, UTF_8)
                inner = ParamsInner.None
                entry
            }
            is ParamsInner.Custom -> {
                if (current.index >= current.params.len()) {
                    null
                } else {
                    val (nameIdx, valueIdx) = current.params[current.index++]
                    val name =
                        Name(
                            source = current.source.asRef().substring(nameIdx.first until nameIdx.second),
                            insensitive = true,
                        )
                    val value =
                        Name(
                            source = current.source.asRef().substring(valueIdx.first until valueIdx.second),
                            insensitive = name == CHARSET,
                        )
                    ParamEntry(name, value)
                }
            }
            ParamsInner.None -> null
        }

    private fun ensureCached() {
        if (done || cached != null) return
        val nxt = advance()
        if (nxt == null) {
            done = true
        } else {
            cached = nxt
        }
    }

    override fun hasNext(): Boolean {
        ensureCached()
        return !done
    }

    override fun next(): ParamEntry {
        if (!hasNext()) {
            throw NoSuchElementException()
        }
        val current = cached ?: throw NoSuchElementException()
        cached = null
        return current
    }

    public fun sizeHint(): ParamsSizeHint {
        if (done) return ParamsSizeHint(0, 0)
        val cachedCount = if (cached != null) 1 else 0
        val innerCount =
            when (val current = inner) {
                ParamsInner.Utf8 -> 1
                is ParamsInner.Custom -> (current.params.len() - current.index).coerceAtLeast(0)
                ParamsInner.None -> 0
            }
        val total = cachedCount + innerCount
        return ParamsSizeHint(total, total)
    }

    override fun toString(): String =
        buildString {
            DebugStruct(this, "Params").finish()
        }

    public companion object
}
