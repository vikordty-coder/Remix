package com.example.toon

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class ToonProjectMeta(
    val id: String,
    val name: String,
    val aspectId: String,
    val scriptJson: String,
    val updatedAt: Long,
    val sceneCount: Int = 1,
    val durationSec: Float = 3f,
    val previewPlaceId: String = "sawah",
    val previewTimeWeather: String = "siang",
    val previewCropId: String = "padi"
)

object ToonProjectManager {
    private const val FILE_NAME = "projects_index.json"

    private fun indexFile(context: Context): File = File(context.filesDir, FILE_NAME)

    fun loadProjects(context: Context): List<ToonProjectMeta> {
        val file = indexFile(context)
        if (!file.exists()) {
            val starter = createStarterProject(context)
            saveProjects(context, listOf(starter))
            return listOf(starter)
        }
        return try {
            val arr = JSONArray(file.readText())
            val list = mutableListOf<ToonProjectMeta>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    ToonProjectMeta(
                        id = o.optString("id", UUID.randomUUID().toString().take(8)),
                        name = o.optString("name", "Proyek Tanpa Judul"),
                        aspectId = o.optString("aspectId", AspectRatio.PORTRAIT_9_16.id),
                        scriptJson = o.optString("scriptJson", ToonStories.BUILT_IN.first().json),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        sceneCount = o.optInt("sceneCount", 1),
                        durationSec = o.optDouble("durationSec", 3.0).toFloat(),
                        previewPlaceId = o.optString("previewPlaceId", "sawah"),
                        previewTimeWeather = o.optString("previewTimeWeather", "siang"),
                        previewCropId = o.optString("previewCropId", "padi")
                    )
                )
            }
            if (list.isEmpty()) {
                val starter = createStarterProject(context)
                saveProjects(context, listOf(starter))
                listOf(starter)
            } else {
                list.sortedByDescending { it.updatedAt }
            }
        } catch (_: Exception) {
            val starter = createStarterProject(context)
            listOf(starter)
        }
    }

    fun saveProjects(context: Context, projects: List<ToonProjectMeta>) {
        try {
            val arr = JSONArray()
            projects.forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("aspectId", p.aspectId)
                        put("scriptJson", p.scriptJson)
                        put("updatedAt", p.updatedAt)
                        put("sceneCount", p.sceneCount)
                        put("durationSec", p.durationSec.toDouble())
                        put("previewPlaceId", p.previewPlaceId)
                        put("previewTimeWeather", p.previewTimeWeather)
                        put("previewCropId", p.previewCropId)
                    }
                )
            }
            indexFile(context).writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    fun buildMetaFromStory(
        id: String,
        name: String,
        aspect: AspectRatio,
        scriptJson: String,
        story: ParsedStory
    ): ToonProjectMeta {
        val firstScene = story.scenes.firstOrNull()
        return ToonProjectMeta(
            id = id,
            name = name.ifBlank { story.title.ifBlank { "Proyek Baru" } },
            aspectId = aspect.id,
            scriptJson = scriptJson,
            updatedAt = System.currentTimeMillis(),
            sceneCount = story.scenes.size.coerceAtLeast(1),
            durationSec = story.totalDuration.coerceAtLeast(1f),
            previewPlaceId = firstScene?.placeId ?: "sawah",
            previewTimeWeather = firstScene?.timeWeather ?: "siang",
            previewCropId = firstScene?.cropType ?: "padi"
        )
    }

    private fun createStarterProject(context: Context): ToonProjectMeta {
        val prefs = context.getSharedPreferences("toon_sawah_prefs", Context.MODE_PRIVATE)
        val savedJson = prefs.getString("last_json", null)
        val json = savedJson ?: ToonStories.BUILT_IN.first().json
        val ratio = AspectRatio.fromId(prefs.getString("ratio", AspectRatio.PORTRAIT_9_16.id) ?: "9:16")
        val story = try {
            ToonStories.parseScript(json)
        } catch (_: Exception) {
            ToonStories.parseScript(ToonStories.BUILT_IN.first().json)
        }
        return buildMetaFromStory(
            id = "proj_utama",
            name = story.title.ifBlank { "Cerita Sawah" },
            aspect = ratio,
            scriptJson = json,
            story = story
        )
    }

    fun newProjectTemplateJson(title: String): String {
        val safeTitle = title.replace("\"", "'").ifBlank { "Proyek Baru" }
        return """
            {
              "judul": "$safeTitle",
              "rasio": "9:16",
              "hook": "${safeTitle.uppercase()}",
              "part": "1",
              "latar": "sawah",
              "waktu": "pagi",
              "tokoh": [
                {"id": "tani", "jenis": "petani", "x": -1.2, "z": 0.2},
                {"id": "ibu", "jenis": "ibu_tani", "x": 1.2, "z": 0.2}
              ],
              "adegan": [
                {
                  "teks": "Pagi cerah di sawah desa yang tenang.",
                  "durasi": 3.5,
                  "latar": "sawah",
                  "waktu": "pagi",
                  "hadir": ["tani", "ibu"],
                  "kamera": {"shot": "lebar", "fokus": "tani,ibu", "gerak": "in", "transisi": "potong"},
                  "aksi": [
                    {"siapa": "tani", "lakukan": "bicara", "ekspresi": "senang"},
                    {"siapa": "ibu", "lakukan": "diam", "ekspresi": "senang"}
                  ]
                },
                {
                  "teks": "Ayo mulai buat cerita animasimu sendiri!",
                  "durasi": 3.5,
                  "latar": "sawah",
                  "waktu": "siang",
                  "hadir": ["tani", "ibu"],
                  "kamera": {"shot": "medium", "fokus": "tani,ibu", "gerak": "kanan", "transisi": "halus"},
                  "aksi": [
                    {"siapa": "tani", "lakukan": "diam", "ekspresi": "senang"},
                    {"siapa": "ibu", "lakukan": "senang", "ekspresi": "ketawa"}
                  ]
                }
              ]
            }
        """.trimIndent()
    }
}
