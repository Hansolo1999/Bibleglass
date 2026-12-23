package com.selah.bible.data.importer

import kotlinx.serialization.Serializable

/**
 * Schema for importing a Bible translation offline from JSON.
 * See docs/IMPORT_FORMAT.md for specification.
 */
@Serializable
data class JsonTranslationPayload(
    val code: String,
    val name: String,
    val language: String = "en",
    val copyright: String? = null,
    val license: String? = null,
    val description: String? = null,
    val books: List<JsonBookPayload>
)

@Serializable
data class JsonBookPayload(
    val number: Int,
    val name: String,
    val shortName: String? = null,
    val testament: String = "OT",
    val chapters: List<JsonChapterPayload>
)

@Serializable
data class JsonChapterPayload(
    val number: Int,
    val verses: List<JsonVersePayload>
)

@Serializable
data class JsonVersePayload(
    val number: Int,
    val text: String,
    val heading: String? = null
)

data class ParsedTranslation(
    val code: String,
    val name: String,
    val language: String,
    val copyright: String?,
    val license: String?,
    val description: String?,
    val books: List<ParsedBook>
)

data class ParsedBook(
    val bookNumber: Int,
    val name: String,
    val shortName: String,
    val testament: String,
    val verses: List<ParsedVerse>
)

data class ParsedVerse(
    val chapter: Int,
    val verse: Int,
    val text: String,
    val heading: String? = null
)
