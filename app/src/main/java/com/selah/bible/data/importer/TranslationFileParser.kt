package com.selah.bible.data.importer

import com.selah.bible.domain.model.Testament
import kotlinx.serialization.json.Json

class TranslationFormatException(message: String, cause: Throwable? = null) : Exception(message, cause)

object TranslationFileParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parse(fileName: String, rawContent: String): ParsedTranslation {
        val trimmed = rawContent.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) {
            throw TranslationFormatException("The selected file is empty.")
        }

        val lowerName = fileName.lowercase()
        return when {
            lowerName.endsWith(".json") || trimmed.startsWith("{") -> parseJson(trimmed)
            lowerName.endsWith(".tsv") || lowerName.endsWith(".txt") -> parseDelimited(fileName, trimmed)
            else -> throw TranslationFormatException(
                "Unsupported file format. Please choose a .json, .tsv, or .txt translation file."
            )
        }
    }

    fun parseJson(rawJson: String): ParsedTranslation {
        val payload = try {
            json.decodeFromString<JsonTranslationPayload>(rawJson)
        } catch (e: Exception) {
            throw TranslationFormatException(
                "Could not read JSON translation file: ${e.message ?: "invalid structure"}",
                e
            )
        }

        val code = payload.code.trim().uppercase()
        val name = payload.name.trim()
        if (code.isEmpty() || name.isEmpty()) {
            throw TranslationFormatException("Translation JSON must include non-empty 'code' and 'name' fields.")
        }
        if (payload.books.isEmpty()) {
            throw TranslationFormatException("Translation JSON does not contain any books.")
        }

        val parsedBooks = payload.books.mapNotNull { book ->
            val verses = book.chapters.flatMap { chapter ->
                chapter.verses.mapNotNull { verse ->
                    val text = verse.text.trim()
                    if (chapter.number <= 0 || verse.number <= 0 || text.isEmpty()) {
                        null
                    } else {
                        ParsedVerse(
                            chapter = chapter.number,
                            verse = verse.number,
                            text = text,
                            heading = verse.heading?.trim()?.takeIf { it.isNotEmpty() }
                        )
                    }
                }
            }

            if (book.number <= 0 || book.name.isBlank() || verses.isEmpty()) {
                null
            } else {
                val cleanName = book.name.trim()
                val short = book.shortName?.trim()?.takeIf { it.isNotEmpty() }
                    ?: cleanName.take(3)
                ParsedBook(
                    bookNumber = book.number,
                    name = cleanName,
                    shortName = short,
                    testament = Testament.fromCode(book.testament).code,
                    verses = verses
                )
            }
        }

        if (parsedBooks.isEmpty()) {
            throw TranslationFormatException("No valid books or verses were found in the translation file.")
        }

        return ParsedTranslation(
            code = code,
            name = name,
            language = payload.language.trim().ifEmpty { "en" },
            copyright = payload.copyright?.trim()?.takeIf { it.isNotEmpty() },
            license = payload.license?.trim()?.takeIf { it.isNotEmpty() },
            description = payload.description?.trim()?.takeIf { it.isNotEmpty() },
            books = parsedBooks.sortedBy { it.bookNumber }
        )
    }

    /**
     * Parses tab-separated or pipe-separated rows:
     * bookNumber | bookName | shortName | testament | chapter | verse | text [| heading]
     * Lines starting with '#' or blank lines are skipped.
     */
    fun parseDelimited(fileName: String, content: String): ParsedTranslation {
        val lines = content.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .toList()

        if (lines.isEmpty()) {
            throw TranslationFormatException("No data lines found in file.")
        }

        val delimiter = if (lines.first().contains("\t")) "\t" else "|"
        val grouped = linkedMapOf<Int, MutableBookAccumulator>()

        for ((index, line) in lines.withIndex()) {
            val parts = line.split(delimiter)
            if (parts.size < 7) {
                if (index == 0 && parts.any { it.equals("chapter", ignoreCase = true) }) {
                    continue // Header row
                }
                continue
            }

            val bookNumber = parts[0].trim().toIntOrNull() ?: continue
            val bookName = parts[1].trim()
            val shortName = parts[2].trim().ifEmpty { bookName.take(3) }
            val testament = Testament.fromCode(parts[3].trim()).code
            val chapter = parts[4].trim().toIntOrNull() ?: continue
            val verse = parts[5].trim().toIntOrNull() ?: continue
            val text = parts[6].trim()
            val heading = parts.getOrNull(7)?.trim()?.takeIf { it.isNotEmpty() }

            if (bookNumber <= 0 || bookName.isEmpty() || chapter <= 0 || verse <= 0 || text.isEmpty()) {
                continue
            }

            val acc = grouped.getOrPut(bookNumber) {
                MutableBookAccumulator(bookNumber, bookName, shortName, testament)
            }
            acc.verses.add(ParsedVerse(chapter = chapter, verse = verse, text = text, heading = heading))
        }

        if (grouped.isEmpty()) {
            throw TranslationFormatException(
                "Could not parse rows. Expected: bookNumber${delimiter}bookName${delimiter}shortName${delimiter}testament${delimiter}chapter${delimiter}verse${delimiter}text"
            )
        }

        val baseName = fileName.substringBeforeLast('.').trim().ifEmpty { "IMPORTED" }
        val code = baseName.replace(Regex("[^A-Za-z0-9]+"), "_").uppercase().take(12).ifEmpty { "CUSTOM" }

        return ParsedTranslation(
            code = code,
            name = baseName.replace('_', ' '),
            language = "en",
            copyright = null,
            license = null,
            description = "Imported from $fileName",
            books = grouped.values
                .sortedBy { it.bookNumber }
                .map { ParsedBook(it.bookNumber, it.name, it.shortName, it.testament, it.verses) }
        )
    }

    private data class MutableBookAccumulator(
        val bookNumber: Int,
        val name: String,
        val shortName: String,
        val testament: String,
        val verses: MutableList<ParsedVerse> = mutableListOf()
    )
}
