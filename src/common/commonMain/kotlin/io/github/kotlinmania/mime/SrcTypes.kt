package io.github.kotlinmania.mime

internal sealed class Source {
    data class Atom(
        val field0: UByte,
        val field1: String,
    ) : Source()

    data class Dynamic(
        val value: String,
    ) : Source()

    fun asRef(): String =
        when (this) {
            is Atom -> field1
            is Dynamic -> value
        }
}

internal sealed class ParamSource {
    data class Utf8(
        val value: Int,
    ) : ParamSource() {
        val semicolon: Int get() = value
    }

    data class Custom(
        val field0: Int,
        val field1: MutableList<Pair<Indexed, Indexed>>,
    ) : ParamSource() {
        val semicolon: Int get() = field0
        val params: MutableList<Pair<Indexed, Indexed>> get() = field1
    }

    data object None : ParamSource()
}

// Params ===================
internal sealed class ParamsInner {
    data object Utf8 : ParamsInner()

    class Custom(
        val source: Source,
        val params: List<Pair<Indexed, Indexed>>,
        var index: Int = 0,
    ) : ParamsInner()

    data object None : ParamsInner()
}

internal sealed class Atoms {
    data object Dynamic : Atoms()

    data object StarStar : Atoms()

    data object TextStar : Atoms()

    data object TextPlain : Atoms()

    data object TextPlainUtf8 : Atoms()

    data object TextHtml : Atoms()

    data object TextHtmlUtf8 : Atoms()

    data object TextCss : Atoms()

    data object TextCssUtf8 : Atoms()

    data object TextJavascript : Atoms()

    data object TextXml : Atoms()

    data object TextEventStream : Atoms()

    data object TextCsv : Atoms()

    data object TextCsvUtf8 : Atoms()

    data object TextTabSeparatedValues : Atoms()

    data object TextTabSeparatedValuesUtf8 : Atoms()

    data object TextVcard : Atoms()

    data object ImageStar : Atoms()

    data object ImageJpeg : Atoms()

    data object ImageGif : Atoms()

    data object ImagePng : Atoms()

    data object ImageBmp : Atoms()

    data object ImageSvg : Atoms()

    data object FontWoff : Atoms()

    data object FontWoff2 : Atoms()

    data object ApplicationJson : Atoms()

    data object ApplicationJavascript : Atoms()

    data object ApplicationJavascriptUtf8 : Atoms()

    data object ApplicationWwwFormUrlencoded : Atoms()

    data object ApplicationOctetStream : Atoms()

    data object ApplicationMsgpack : Atoms()

    data object ApplicationPdf : Atoms()

    data object MultipartFormData : Atoms()

    private fun kmDiscriminant(): Int =
        when (this) {
            Dynamic -> 0
            StarStar -> 1
            TextStar -> 2
            TextPlain -> 3
            TextPlainUtf8 -> 4
            TextHtml -> 5
            TextHtmlUtf8 -> 6
            TextCss -> 7
            TextCssUtf8 -> 8
            TextJavascript -> 9
            TextXml -> 10
            TextEventStream -> 11
            TextCsv -> 12
            TextCsvUtf8 -> 13
            TextTabSeparatedValues -> 14
            TextTabSeparatedValuesUtf8 -> 15
            TextVcard -> 16
            ImageStar -> 17
            ImageJpeg -> 18
            ImageGif -> 19
            ImagePng -> 20
            ImageBmp -> 21
            ImageSvg -> 22
            FontWoff -> 23
            FontWoff2 -> 24
            ApplicationJson -> 25
            ApplicationJavascript -> 26
            ApplicationJavascriptUtf8 -> 27
            ApplicationWwwFormUrlencoded -> 28
            ApplicationOctetStream -> 29
            ApplicationMsgpack -> 30
            ApplicationPdf -> 31
            MultipartFormData -> 32
        }

    fun toByte(): Byte = kmDiscriminant().toByte()

    fun toUByte(): UByte = kmDiscriminant().toUByte()

    fun toShort(): Short = kmDiscriminant().toShort()

    fun toUShort(): UShort = kmDiscriminant().toUShort()

    fun toInt(): Int = kmDiscriminant()

    fun toUInt(): UInt = kmDiscriminant().toUInt()

    fun toLong(): Long = kmDiscriminant().toLong()

    fun toULong(): ULong = kmDiscriminant().toULong()
}
