package com.example.toon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

data class ImportedAssetEntry(
    val key: String,       // e.g. b_sawah, t_petani, x_petani_senang, o_cangkul
    val kind: String,      // "bg", "tokoh", "pose", "objek"
    val folder: String,    // latar, tokoh, hewan, ikan, kendaraan, tanaman, bunga, bangunan, perabot, makanan, barang
    val baseName: String,  // e.g. petani
    val pose: String = "", // senang, sedih, marah, kaget, ketawa, bicara, jalan1, jalan2, tidur, tunjuk
    val filePath: String
)

data class ZipImportResult(
    val entries: List<ImportedAssetEntry>,
    val bitmaps: Map<String, Bitmap>,
    val skippedCount: Int
)

object ToonZipImporter {
    private const val DIR_NAME = "imported_assets"
    private const val INDEX_NAME = "assets_index.json"

    val VALID_FOLDERS = setOf(
        "latar", "tokoh", "hewan", "ikan", "kendaraan",
        "tanaman", "bunga", "bangunan", "perabot", "makanan", "barang"
    )

    val VALID_POSES = setOf(
        "senang", "sedih", "marah", "kaget", "ketawa",
        "bicara", "jalan1", "jalan2", "tidur", "tunjuk"
    )

    private val IMAGE_EXTS = setOf("png", "jpg", "jpeg", "webp")

    private fun assetsDir(context: Context): File = File(context.filesDir, DIR_NAME).apply { mkdirs() }
    private fun indexFile(context: Context): File = File(assetsDir(context), INDEX_NAME)

    suspend fun importZip(context: Context, uri: Uri): ZipImportResult = withContext(Dispatchers.IO) {
        val dir = assetsDir(context)
        val newEntries = mutableListOf<ImportedAssetEntry>()
        val bitmaps = mutableMapOf<String, Bitmap>()
        var skipped = 0

        context.contentResolver.openInputStream(uri)?.use { raw ->
            ZipInputStream(raw.buffered()).use { zis ->
                var ze = zis.nextEntry
                while (ze != null) {
                    if (!ze.isDirectory) {
                        val safeEntryName = ze.name.replace('\\', '/')
                        val parts = safeEntryName.split("/").filter { it.isNotBlank() }
                        val fileName = parts.lastOrNull()?.lowercase() ?: ""
                        val ext = fileName.substringAfterLast('.', "")
                        if (ext in IMAGE_EXTS && !fileName.startsWith("._") && !safeEntryName.contains("..")) {
                            val folder = parts.dropLast(1).lastOrNull()?.lowercase()
                                ?.takeIf { it in VALID_FOLDERS } ?: guessFolderFromPrefix(fileName)
                            val stem = fileName.substringBeforeLast('.')
                            val parsed = parseAssetName(stem, folder)
                            if (parsed != null) {
                                val (key, kind, baseName, pose) = parsed
                                val outFile = File(dir, "${key}.$ext")
                                FileOutputStream(outFile).use { fos ->
                                    zis.copyTo(fos)
                                }
                                val bmp = decodeBounded(outFile, if (kind == "bg") 1280 else 720)
                                if (bmp != null) {
                                    newEntries.add(
                                        ImportedAssetEntry(
                                            key = key,
                                            kind = kind,
                                            folder = folder,
                                            baseName = baseName,
                                            pose = pose,
                                            filePath = outFile.absolutePath
                                        )
                                    )
                                    bitmaps[key] = bmp
                                } else {
                                    outFile.delete()
                                    skipped++
                                }
                            } else {
                                skipped++
                            }
                        }
                    }
                    zis.closeEntry()
                    ze = zis.nextEntry
                }
            }
        } ?: throw IllegalStateException("Tidak dapat membuka berkas ZIP")

        val merged = (loadIndex(context).associateBy { it.key } + newEntries.associateBy { it.key }).values.toList()
        saveIndex(context, merged)
        ZipImportResult(entries = merged, bitmaps = bitmaps, skippedCount = skipped)
    }

    suspend fun loadSavedAssets(context: Context): Pair<List<ImportedAssetEntry>, Map<String, Bitmap>> =
        withContext(Dispatchers.IO) {
            val entries = loadIndex(context).filter { File(it.filePath).exists() }
            val bmps = mutableMapOf<String, Bitmap>()
            entries.forEach { entry ->
                decodeBounded(File(entry.filePath), if (entry.kind == "bg") 1280 else 720)?.let {
                    bmps[entry.key] = it
                }
            }
            entries to bmps
        }

    fun deleteAsset(context: Context, key: String): List<ImportedAssetEntry> {
        val current = loadIndex(context)
        current.find { it.key == key }?.let { File(it.filePath).delete() }
        val updated = current.filterNot { it.key == key }
        saveIndex(context, updated)
        return updated
    }

    fun clearAll(context: Context) {
        assetsDir(context).listFiles()?.forEach { it.delete() }
    }

    private fun guessFolderFromPrefix(fileName: String): String = when {
        fileName.startsWith("b_") -> "latar"
        fileName.startsWith("t_") || fileName.startsWith("x_") -> "tokoh"
        else -> "barang"
    }

    private data class ParsedName(val key: String, val kind: String, val baseName: String, val pose: String)

    private fun parseAssetName(rawStem: String, folder: String): ParsedName? {
        val stem = rawStem.lowercase().replace(Regex("[^a-z0-9_]+"), "_").trim('_')
        if (stem.isBlank()) return null
        return when {
            stem.startsWith("b_") -> {
                val base = stem.removePrefix("b_").ifBlank { return null }
                ParsedName(key = "b_$base", kind = "bg", baseName = base, pose = "")
            }
            stem.startsWith("t_") -> {
                val base = stem.removePrefix("t_").ifBlank { return null }
                ParsedName(key = "t_$base", kind = "tokoh", baseName = base, pose = "")
            }
            stem.startsWith("x_") -> {
                val rest = stem.removePrefix("x_")
                val matchedPose = VALID_POSES.firstOrNull { rest.endsWith("_$it") }
                if (matchedPose != null) {
                    val base = rest.removeSuffix("_$matchedPose").ifBlank { return null }
                    ParsedName(key = "x_${base}_$matchedPose", kind = "pose", baseName = base, pose = matchedPose)
                } else {
                    val last = rest.substringAfterLast('_', "")
                    val base = rest.substringBeforeLast('_', rest).ifBlank { return null }
                    ParsedName(key = "x_${base}_$last", kind = "pose", baseName = base, pose = last)
                }
            }
            stem.startsWith("o_") -> {
                val base = stem.removePrefix("o_").ifBlank { return null }
                ParsedName(key = "o_$base", kind = "objek", baseName = base, pose = "")
            }
            folder == "latar" -> ParsedName(key = "b_$stem", kind = "bg", baseName = stem, pose = "")
            folder == "tokoh" -> ParsedName(key = "t_$stem", kind = "tokoh", baseName = stem, pose = "")
            else -> ParsedName(key = "o_$stem", kind = "objek", baseName = stem, pose = "")
        }
    }

    private fun decodeBounded(file: File, maxDim: Int): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, opts)
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
            var sample = 1
            while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) sample *= 2
            BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
        } catch (_: Exception) {
            null
        }
    }

    private fun loadIndex(context: Context): List<ImportedAssetEntry> {
        val f = indexFile(context)
        if (!f.exists()) return emptyList()
        return try {
            val arr = JSONArray(f.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ImportedAssetEntry(
                            key = o.optString("key"),
                            kind = o.optString("kind"),
                            folder = o.optString("folder", "barang"),
                            baseName = o.optString("baseName"),
                            pose = o.optString("pose", ""),
                            filePath = o.optString("filePath")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveIndex(context: Context, entries: List<ImportedAssetEntry>) {
        try {
            val arr = JSONArray()
            entries.forEach { e ->
                arr.put(
                    JSONObject().apply {
                        put("key", e.key)
                        put("kind", e.kind)
                        put("folder", e.folder)
                        put("baseName", e.baseName)
                        put("pose", e.pose)
                        put("filePath", e.filePath)
                    }
                )
            }
            indexFile(context).writeText(arr.toString())
        } catch (_: Exception) {
        }
    }
}
