@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.mime

import kotlin.native.HiddenFromObjC

public val STAR: Name = Name(source = "*", insensitive = true)

public val TEXT: Name = Name(source = "text", insensitive = true)

public val IMAGE: Name = Name(source = "image", insensitive = true)

public val AUDIO: Name = Name(source = "audio", insensitive = true)

public val VIDEO: Name = Name(source = "video", insensitive = true)

public val APPLICATION: Name = Name(source = "application", insensitive = true)

public val MULTIPART: Name = Name(source = "multipart", insensitive = true)

public val MESSAGE: Name = Name(source = "message", insensitive = true)

public val MODEL: Name = Name(source = "model", insensitive = true)

public val FONT: Name = Name(source = "font", insensitive = true)

// common text/*
public val PLAIN: Name = Name(source = "plain", insensitive = true)

public val HTML: Name = Name(source = "html", insensitive = true)

public val XML: Name = Name(source = "xml", insensitive = true)

public val JAVASCRIPT: Name = Name(source = "javascript", insensitive = true)

public val CSS: Name = Name(source = "css", insensitive = true)

public val CSV: Name = Name(source = "csv", insensitive = true)

public val EVENT_STREAM: Name = Name(source = "event-stream", insensitive = true)

public val VCARD: Name = Name(source = "vcard", insensitive = true)

// common application/*
public val JSON: Name = Name(source = "json", insensitive = true)

public val WWW_FORM_URLENCODED: Name = Name(source = "x-www-form-urlencoded", insensitive = true)

public val MSGPACK: Name = Name(source = "msgpack", insensitive = true)

public val OCTET_STREAM: Name = Name(source = "octet-stream", insensitive = true)

public val PDF: Name = Name(source = "pdf", insensitive = true)

// common font/*
public val WOFF: Name = Name(source = "woff", insensitive = true)

public val WOFF2: Name = Name(source = "woff2", insensitive = true)

// multipart/*
public val FORM_DATA: Name = Name(source = "form-data", insensitive = true)

// common image/*
public val BMP: Name = Name(source = "bmp", insensitive = true)

public val GIF: Name = Name(source = "gif", insensitive = true)

public val JPEG: Name = Name(source = "jpeg", insensitive = true)

public val PNG: Name = Name(source = "png", insensitive = true)

public val SVG: Name = Name(source = "svg", insensitive = true)

// audio/*
public val BASIC: Name = Name(source = "basic", insensitive = true)

public val MPEG: Name = Name(source = "mpeg", insensitive = true)

public val MP4: Name = Name(source = "mp4", insensitive = true)

public val OGG: Name = Name(source = "ogg", insensitive = true)

// parameters
public val CHARSET: Name = Name(source = "charset", insensitive = true)

public val BOUNDARY: Name = Name(source = "boundary", insensitive = true)

public val UTF_8: Name = Name(source = "utf-8", insensitive = true)

public val STAR_STAR: Mime =
    Mime(
        source = Source.Atom(Atoms.StarStar.toUByte(), "*/*"),
        slash = 1,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_STAR: Mime =
    Mime(
        source = Source.Atom(Atoms.TextStar.toUByte(), "text/*"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_PLAIN: Mime =
    Mime(
        source = Source.Atom(Atoms.TextPlain.toUByte(), "text/plain"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_PLAIN_UTF_8: Mime =
    Mime(
        source = Source.Atom(Atoms.TextPlainUtf8.toUByte(), "text/plain; charset=utf-8"),
        slash = 4,
        plus = null,
        params = ParamSource.Utf8(10),
    )

public val TEXT_HTML: Mime =
    Mime(
        source = Source.Atom(Atoms.TextHtml.toUByte(), "text/html"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_HTML_UTF_8: Mime =
    Mime(
        source = Source.Atom(Atoms.TextHtmlUtf8.toUByte(), "text/html; charset=utf-8"),
        slash = 4,
        plus = null,
        params = ParamSource.Utf8(9),
    )

public val TEXT_CSS: Mime =
    Mime(
        source = Source.Atom(Atoms.TextCss.toUByte(), "text/css"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_CSS_UTF_8: Mime =
    Mime(
        source = Source.Atom(Atoms.TextCssUtf8.toUByte(), "text/css; charset=utf-8"),
        slash = 4,
        plus = null,
        params = ParamSource.Utf8(8),
    )

public val TEXT_JAVASCRIPT: Mime =
    Mime(
        source = Source.Atom(Atoms.TextJavascript.toUByte(), "text/javascript"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_XML: Mime =
    Mime(
        source = Source.Atom(Atoms.TextXml.toUByte(), "text/xml"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_EVENT_STREAM: Mime =
    Mime(
        source = Source.Atom(Atoms.TextEventStream.toUByte(), "text/event-stream"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_CSV: Mime =
    Mime(
        source = Source.Atom(Atoms.TextCsv.toUByte(), "text/csv"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_CSV_UTF_8: Mime =
    Mime(
        source = Source.Atom(Atoms.TextCsvUtf8.toUByte(), "text/csv; charset=utf-8"),
        slash = 4,
        plus = null,
        params = ParamSource.Utf8(8),
    )

public val TEXT_TAB_SEPARATED_VALUES: Mime =
    Mime(
        source = Source.Atom(Atoms.TextTabSeparatedValues.toUByte(), "text/tab-separated-values"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val TEXT_TAB_SEPARATED_VALUES_UTF_8: Mime =
    Mime(
        source =
            Source.Atom(
                Atoms.TextTabSeparatedValuesUtf8.toUByte(),
                "text/tab-separated-values; charset=utf-8",
            ),
        slash = 4,
        plus = null,
        params = ParamSource.Utf8(25),
    )

public val TEXT_VCARD: Mime =
    Mime(
        source = Source.Atom(Atoms.TextVcard.toUByte(), "text/vcard"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val IMAGE_STAR: Mime =
    Mime(
        source = Source.Atom(Atoms.ImageStar.toUByte(), "image/*"),
        slash = 5,
        plus = null,
        params = ParamSource.None,
    )

public val IMAGE_JPEG: Mime =
    Mime(
        source = Source.Atom(Atoms.ImageJpeg.toUByte(), "image/jpeg"),
        slash = 5,
        plus = null,
        params = ParamSource.None,
    )

public val IMAGE_GIF: Mime =
    Mime(
        source = Source.Atom(Atoms.ImageGif.toUByte(), "image/gif"),
        slash = 5,
        plus = null,
        params = ParamSource.None,
    )

public val IMAGE_PNG: Mime =
    Mime(
        source = Source.Atom(Atoms.ImagePng.toUByte(), "image/png"),
        slash = 5,
        plus = null,
        params = ParamSource.None,
    )

public val IMAGE_BMP: Mime =
    Mime(
        source = Source.Atom(Atoms.ImageBmp.toUByte(), "image/bmp"),
        slash = 5,
        plus = null,
        params = ParamSource.None,
    )

public val IMAGE_SVG: Mime =
    Mime(
        source = Source.Atom(Atoms.ImageSvg.toUByte(), "image/svg+xml"),
        slash = 5,
        plus = 9,
        params = ParamSource.None,
    )

public val FONT_WOFF: Mime =
    Mime(
        source = Source.Atom(Atoms.FontWoff.toUByte(), "font/woff"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val FONT_WOFF2: Mime =
    Mime(
        source = Source.Atom(Atoms.FontWoff2.toUByte(), "font/woff2"),
        slash = 4,
        plus = null,
        params = ParamSource.None,
    )

public val APPLICATION_JSON: Mime =
    Mime(
        source = Source.Atom(Atoms.ApplicationJson.toUByte(), "application/json"),
        slash = 11,
        plus = null,
        params = ParamSource.None,
    )

public val APPLICATION_JAVASCRIPT: Mime =
    Mime(
        source = Source.Atom(Atoms.ApplicationJavascript.toUByte(), "application/javascript"),
        slash = 11,
        plus = null,
        params = ParamSource.None,
    )

public val APPLICATION_JAVASCRIPT_UTF_8: Mime =
    Mime(
        source =
            Source.Atom(
                Atoms.ApplicationJavascriptUtf8.toUByte(),
                "application/javascript; charset=utf-8",
            ),
        slash = 11,
        plus = null,
        params = ParamSource.Utf8(22),
    )

public val APPLICATION_WWW_FORM_URLENCODED: Mime =
    Mime(
        source =
            Source.Atom(
                Atoms.ApplicationWwwFormUrlencoded.toUByte(),
                "application/x-www-form-urlencoded",
            ),
        slash = 11,
        plus = null,
        params = ParamSource.None,
    )

public val APPLICATION_OCTET_STREAM: Mime =
    Mime(
        source = Source.Atom(Atoms.ApplicationOctetStream.toUByte(), "application/octet-stream"),
        slash = 11,
        plus = null,
        params = ParamSource.None,
    )

public val APPLICATION_MSGPACK: Mime =
    Mime(
        source = Source.Atom(Atoms.ApplicationMsgpack.toUByte(), "application/msgpack"),
        slash = 11,
        plus = null,
        params = ParamSource.None,
    )

public val APPLICATION_PDF: Mime =
    Mime(
        source = Source.Atom(Atoms.ApplicationPdf.toUByte(), "application/pdf"),
        slash = 11,
        plus = null,
        params = ParamSource.None,
    )

public val MULTIPART_FORM_DATA: Mime =
    Mime(
        source = Source.Atom(Atoms.MultipartFormData.toUByte(), "multipart/form-data"),
        slash = 9,
        plus = null,
        params = ParamSource.None,
    )

@HiddenFromObjC
@Deprecated("please use TEXT_JAVASCRIPT instead", ReplaceWith("TEXT_JAVASCRIPT"))
public val TEXT_JAVSCRIPT: Mime = TEXT_JAVASCRIPT
