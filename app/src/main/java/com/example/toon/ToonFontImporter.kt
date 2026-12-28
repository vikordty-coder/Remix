package com.example.toon

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class ImportedFontEntry(
    val id: String,
    val displayName: String,
    val fileName: String
) {
    val fontKey: String get() = "imp_$id"
}

data class FontImportResult(
    val entry: ImportedFontEntry,
    val typeface: Typeface,
    val allEntries: List<ImportedFontEntry>
)

object ToonFontImporter {
    private const val DIR_NAME = "imported_fonts"
    private const val INDEX_FILE = "fonts_index.json"

    private fun dir(context: Context): File = File(context.filesDir, DIR_NAME).apply { mkdirs() }
    private fun indexFile(context: Context): File = File(dir(context), INDEX_FILE)

    fun loadSavedFonts(context: Context): Pair<List<ImportedFontEntry>, Map<String, Typeface>> {
        val entries = readIndex(context)
        val loaded = mutableMapOf<String, Typeface>()
        val valid = mutableListOf<ImportedFontEntry>()
        for (e in entries) {
            val f = File(dir(context), e.fileName)
            if (f.exists() && f.length() > 0L) {
                try {
                    loaded[e.fontKey] = Typeface.createFromFile(f)
                    valid.add(e)
                } catch (_: Exception) {
                    // skip corrupt font
                }
            }
        }
        return valid to loaded
    }

    suspend fun importFont(context: Context, uri: Uri, rawDisplayName: String): FontImportResult =
        withContext(Dispatchers.IO) {
            val cleanName = rawDisplayName
                .substringBeforeLast('.')
                .replace('_', ' ')
                .trim()
                .ifBlank { "Font Kustom" }
            val ext = rawDisplayName.substringAfterLast('.', "ttf").lowercase().let {
                if (it == "otf") "otf" else "ttf"
            }
            val id = UUID.randomUUID().toString().take(8)
            val fileName = "font_$id.$ext"
            val outFile = File(dir(context), fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Tidak bisa membaca file font")

            val tf = try {
                Typeface.createFromFile(outFile)
            } catch (e: Exception) {
                outFile.delete()
                error("File bukan font TTF/OTF yang valid")
            }

            val entry = ImportedFontEntry(id = id, displayName = cleanName, fileName = fileName)
            val updated = readIndex(context) + entry
            writeIndex(context, updated)
            FontImportResult(entry, tf, updated)
        }

    fun deleteFont(context: Context, id: String): List<ImportedFontEntry> {
        val existing = readIndex(context)
        val target = existing.find { it.id == id }
        if (target != null) {
            File(dir(context), target.fileName).delete()
        }
        val remaining = existing.filterNot { it.id == id }
        writeIndex(context, remaining)
        return remaining
    }

    private fun readIndex(context: Context): List<ImportedFontEntry> {
        val f = indexFile(context)
        if (!f.exists()) return emptyList()
        return try {
            val arr = JSONArray(f.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ImportedFontEntry(
                            id = o.optString("id"),
                            displayName = o.optString("displayName", "Font"),
                            fileName = o.optString("fileName")
                        )
                    )
                }
            }.filter { it.id.isNotBlank() && it.fileName.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeIndex(context: Context, entries: List<ImportedFontEntry>) {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("displayName", e.displayName)
                    .put("fileName", e.fileName)
            )
        }
        indexFile(context).writeText(arr.toString())
    }
}
