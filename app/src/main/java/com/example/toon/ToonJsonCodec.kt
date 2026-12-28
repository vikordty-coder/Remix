package com.example.toon

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.hypot

object ToonJsonCodec {

    data class NormalizedScript(
        val aspect: AspectRatio?,
        val internalJson: String,
        val isCompactInput: Boolean
    )

    private fun normalizeHeldItem(raw: String): String {
        val k = raw.trim().lowercase()
        return when {
            k.isBlank() || k == "tidak_ada" || k == "none" || k == "null" -> ""
            k in setOf("hp", "ponsel", "telepon", "handphone", "smartphone") -> "hp"
            ToonCatalog.ITEMS.containsKey(k) -> k
            else -> ""
        }
    }

    fun normalizeForParser(rawText: String): NormalizedScript {
        val a = rawText.indexOf('{')
        val b = rawText.lastIndexOf('}')
        require(a >= 0 && b > a) { "Format JSON tidak ditemukan" }
        val cleaned = rawText.substring(a, b + 1)
            .replace(Regex(",\\s*([}\\]])"), "$1")
        val root = JSONObject(cleaned)

        val rasioStr = root.optString("rasio", "").trim()
        val parsedAspect = if (rasioStr.isNotBlank()) AspectRatio.fromId(rasioStr) else null

        val rawScenes = root.optJSONArray("adegan")
        require(rawScenes != null && rawScenes.length() > 0) { "Daftar \"adegan\" kosong" }

        val hasTopTokoh = root.has("tokoh") && (root.optJSONArray("tokoh")?.length() ?: 0) > 0
        var hasSceneTokoh = false
        for (i in 0 until rawScenes.length()) {
            val s = rawScenes.optJSONObject(i) ?: continue
            if (s.has("tokoh") && s.opt("tokoh") is JSONArray) {
                hasSceneTokoh = true
                break
            }
        }
        val compact = (!hasTopTokoh && hasSceneTokoh) || (root.has("rasio") && !hasTopTokoh)
        if (!compact) {
            return NormalizedScript(parsedAspect, cleaned, false)
        }

        // Convert compact JSON strictly to ToonStories internal schema so characters,
        // held items (e.g. HP), props, background, weather, and camera ALL obey JSON.
        val actorKeyToId = linkedMapOf<String, String>()
        val actorIdToType = linkedMapOf<String, String>()
        val actorSpecs = JSONArray()
        val outObjects = JSONArray()
        val outScenes = JSONArray()

        val rootObjs = root.optJSONArray("objek")
        if (rootObjs != null) {
            for (i in 0 until rootObjs.length()) {
                rootObjs.optJSONObject(i)?.let { outObjects.put(it) }
            }
        }

        for (i in 0 until rawScenes.length()) {
            val sc = rawScenes.optJSONObject(i) ?: continue
            val scOut = JSONObject()
            val text = sc.optString("teks", "")
            val dur = sc.optDouble("durasi", 3.0).toFloat().coerceIn(0.8f, 120f)
            val latar = sc.optString("latar", sc.optString("tempat", "sawah"))
            val gerak = sc.optString("gerak_kamera", sc.optString("gerak", "")).lowercase()
            val shot = sc.optString("shot", if (gerak == "fokus_wajah") "close" else "medium")
            val cuaca = sc.optString("cuaca", sc.optString("waktu", "siang"))

            scOut.put("teks", text)
            scOut.put("durasi", dur)
            scOut.put("latar", latar)
            scOut.put("waktu", cuaca)
            if (gerak.isNotBlank() || sc.has("shot")) {
                scOut.put("kamera", JSONObject().put("gerak", gerak).put("shot", shot))
            }

            // Collect optional scene-level props/objects
            val scObj = sc.optJSONArray("objek")
            if (scObj != null) {
                for (oi in 0 until scObj.length()) {
                    scObj.optJSONObject(oi)?.let { outObjects.put(it) }
                }
            }

            val aksiArr = JSONArray()
            val sceneHadirArr = JSONArray()
            val usedIdsInScene = mutableSetOf<String>()
            val scTokoh = sc.optJSONArray("tokoh")
            if (scTokoh != null) {
                for (j in 0 until scTokoh.length()) {
                    val tObj = scTokoh.optJSONObject(j) ?: continue
                    val rawJenis = tObj.optString("jenis", "petani").trim().lowercase()
                    val jenis = if (ToonCatalog.isCharacterValid(rawJenis)) rawJenis else "petani"
                    val explicitId = tObj.optString("id", "").trim().lowercase()
                    val baseX = tObj.optDouble("x", ((j * 2) - 1).toDouble()).toFloat().coerceIn(-4.5f, 4.5f)
                    val baseZ = tObj.optDouble("z", 0.0).toFloat().coerceIn(-4.5f, 4.5f)
                    val rawHeld = if (tObj.has("pegang")) tObj.optString("pegang") else tObj.optString("bawa", "")
                    val heldItem = normalizeHeldItem(rawHeld)
                    val seatDi = tObj.optString("di", tObj.optString("duduk", ""))
                    val vehicle = tObj.optString("benda", tObj.optString("naik", ""))

                    val reusableSameType = actorIdToType.entries.firstOrNull { (existingId, existingJenis) ->
                        existingJenis == jenis && existingId !in usedIdsInScene
                    }?.key
                    val autoAliasId = explicitId == jenis || Regex("^(t|tokoh|char)_?\\d+$").matches(explicitId)

                    val id = if (explicitId.isNotBlank()) {
                        val existingForId = actorKeyToId[explicitId]
                        when {
                            existingForId != null && actorIdToType[existingForId] == jenis -> existingForId
                            reusableSameType != null && autoAliasId -> {
                                actorKeyToId[explicitId] = reusableSameType
                                reusableSameType
                            }
                            else -> {
                                val uniqueId = if (actorIdToType.containsKey(explicitId)) {
                                    var suffix = 2
                                    while (actorIdToType.containsKey("${explicitId}_$jenis$suffix")) suffix++
                                    "${explicitId}_${jenis}_$suffix"
                                } else explicitId
                                val spec = JSONObject()
                                    .put("id", uniqueId)
                                    .put("jenis", jenis)
                                    .put("x", baseX)
                                    .put("z", baseZ)
                                if (heldItem.isNotBlank()) spec.put("pegang", heldItem)
                                if (seatDi.isNotBlank() && ToonCatalog.ALAS.containsKey(seatDi)) spec.put("di", seatDi)
                                if (vehicle.isNotBlank() && ToonCatalog.VEHICLES.containsKey(vehicle)) spec.put("benda", vehicle)
                                actorSpecs.put(spec)
                                actorKeyToId[if (existingForId == null) explicitId else uniqueId] = uniqueId
                                actorIdToType[uniqueId] = jenis
                                uniqueId
                            }
                        }
                    } else {
                        if (reusableSameType != null) {
                            reusableSameType
                        } else {
                            val idxForJenis = actorIdToType.values.count { it == jenis }
                            val key = if (idxForJenis == 0) jenis else "${jenis}#$idxForJenis"
                            val newId = "t${actorIdToType.size + 1}"
                            actorKeyToId[key] = newId
                            actorIdToType[newId] = jenis
                            val spec = JSONObject()
                                .put("id", newId)
                                .put("jenis", jenis)
                                .put("x", baseX)
                                .put("z", baseZ)
                            if (heldItem.isNotBlank()) spec.put("pegang", heldItem)
                            if (seatDi.isNotBlank() && ToonCatalog.ALAS.containsKey(seatDi)) spec.put("di", seatDi)
                            if (vehicle.isNotBlank() && ToonCatalog.VEHICLES.containsKey(vehicle)) spec.put("benda", vehicle)
                            actorSpecs.put(spec)
                            newId
                        }
                    }

                    if (!usedIdsInScene.add(id)) continue
                    sceneHadirArr.put(id)

                    val eks = tObj.optString("ekspresi", "").lowercase()
                    val jalan = tObj.optBoolean("jalan", false)
                    val bicara = tObj.optBoolean("bicara", false)
                    val rawAct = tObj.optString("lakukan", tObj.optString("aksi", "")).lowercase()

                    val actObj = JSONObject().put("siapa", id)
                    val lakukan = when {
                        rawAct.isNotBlank() -> rawAct
                        jalan -> "jalan"
                        bicara -> "bicara"
                        eks == "bicara" -> "bicara"
                        else -> "diam"
                    }
                    actObj.put("lakukan", lakukan)
                    if (eks.isNotBlank()) actObj.put("ekspresi", eks)
                    if (jalan) {
                        val targetX = if (tObj.has("ke_x")) tObj.optDouble("ke_x").toFloat().coerceIn(-4.5f, 4.5f)
                        else if (baseX <= 0f) (baseX + 2.2f).coerceAtMost(4f) else (baseX - 2.2f).coerceAtLeast(-4f)
                        actObj.put("ke", JSONObject().put("x", targetX).put("z", baseZ))
                    } else if (tObj.has("ke_x")) {
                        actObj.put("ke", JSONObject().put("x", tObj.optDouble("ke_x").toFloat().coerceIn(-4.5f, 4.5f)).put("z", baseZ))
                    }
                    if (tObj.has("pegang") || tObj.has("bawa")) {
                        if (heldItem.isNotBlank()) actObj.put("pegang", heldItem)
                        else actObj.put("pegang", JSONObject.NULL)
                    }
                    if (seatDi.isNotBlank()) actObj.put("di", seatDi)
                    if (vehicle.isNotBlank()) actObj.put("benda", vehicle)

                    aksiArr.put(actObj)
                }
            }
            val explicitHadir = sc.optJSONArray("hadir")
            if (explicitHadir != null && explicitHadir.length() > 0) {
                scOut.put("hadir", explicitHadir)
            }
            if (aksiArr.length() > 0) scOut.put("aksi", aksiArr)
            outScenes.put(scOut)
        }

        val outRoot = JSONObject()
            .put("judul", root.optString("judul", "Cerita Toon Sawah"))
            .put("rasio", (parsedAspect ?: AspectRatio.PORTRAIT_9_16).id)
            .put("tokoh", actorSpecs)
            .put("adegan", outScenes)
        if (root.has("rumah")) outRoot.put("rumah", root.optString("rumah"))
        if (root.has("tanaman")) outRoot.put("tanaman", root.optString("tanaman"))
        if (root.has("padi")) outRoot.put("padi", root.optString("padi"))
        if (root.has("waktu")) outRoot.put("waktu", root.optString("waktu"))
        if (outObjects.length() > 0) outRoot.put("objek", outObjects)

        return NormalizedScript(parsedAspect, outRoot.toString(2), true)
    }

    /** Export active project in the compact JSON schema where JSON controls everything. */
    fun exportCompactJson(
        story: ParsedStory,
        aspect: AspectRatio,
        sceneStates: Map<Int, SceneEditorState>
    ): String {
        val scenesArr = JSONArray()
        story.scenes.forEachIndexed { idx, sc ->
            val ed = sceneStates[idx]
            val text = ed?.customText?.ifBlank { sc.text } ?: sc.text
            val move = ed?.camMoveOverride?.ifBlank { sc.camera.move } ?: sc.camera.move
            val scObj = JSONObject()
                .put("teks", text)
                .put("durasi", String.format(Locale.US, "%.1f", sc.duration).toDouble())
                .put("latar", sc.placeId)
                .put("waktu", sc.timeWeather)
                .put("gerak_kamera", move.ifBlank { "diam" })

            val tokohArr = JSONArray()
            story.characters.forEach { ch ->
                if (ch.id !in sc.presentIds) return@forEach
                val from = sc.fromPos[ch.id] ?: (ch.x to ch.z)
                val to = sc.toPos[ch.id] ?: from
                val autoWalk = hypot(to.first - from.first, to.second - from.second) > 0.25f
                val isWalking = ed?.charWalkingOverrides?.get(ch.id) ?: autoWalk
                val expr = ed?.exprOverrides?.get(ch.id)?.ifBlank { null } ?: sc.expressions[ch.id] ?: "senang"
                val heldItem = sc.heldItems[ch.id].orEmpty()
                val tJson = JSONObject()
                    .put("id", ch.id)
                    .put("jenis", ch.type)
                    .put("x", String.format(Locale.US, "%.2f", from.first).toDouble())
                    .put("z", String.format(Locale.US, "%.2f", from.second).toDouble())
                    .put("ekspresi", expr)
                    .put("jalan", isWalking)
                if (heldItem.isNotBlank()) tJson.put("pegang", heldItem)
                ed?.charActionOverrides?.get(ch.id)?.takeIf { it.isNotBlank() }?.let { tJson.put("lakukan", it) }
                sc.poses[ch.id]?.onProp?.let { if (it.isNotBlank()) tJson.put("di", it) }
                sc.usingItems[ch.id]?.item?.let { if (it.isNotBlank()) tJson.put("benda", it) }
                tokohArr.put(tJson)
            }
            scObj.put("tokoh", tokohArr)

            if (sc.props.isNotEmpty()) {
                val objArr = JSONArray()
                sc.props.forEach { p ->
                    objArr.put(
                        JSONObject()
                            .put("jenis", p.type)
                            .put("x", String.format(Locale.US, "%.2f", p.x).toDouble())
                            .put("z", String.format(Locale.US, "%.2f", p.z).toDouble())
                    )
                }
                scObj.put("objek", objArr)
            }
            scenesArr.put(scObj)
        }
        return JSONObject()
            .put("judul", story.title)
            .put("rasio", aspect.id)
            .put("adegan", scenesArr)
            .toString(2)
    }

    /**
     * Mutates the live script JSON so the chosen character (or none) holds an item (e.g. "hp").
     * Guarantees JSON stays the single source of truth for character props.
     */
    fun updateHeldItemInJson(
        scriptJson: String,
        targetCharId: String?,
        itemKey: String,
        sceneIndex: Int? = null
    ): String {
        val norm = normalizeForParser(scriptJson)
        val root = JSONObject(norm.internalJson)
        val tokohArr = root.optJSONArray("tokoh") ?: JSONArray()
        for (i in 0 until tokohArr.length()) {
            val t = tokohArr.optJSONObject(i) ?: continue
            val id = t.optString("id").lowercase()
            if (targetCharId != null && id == targetCharId.lowercase()) {
                t.put("pegang", itemKey)
            } else if (t.optString("pegang").equals(itemKey, ignoreCase = true)) {
                t.remove("pegang")
            }
        }
        val scenes = root.optJSONArray("adegan")
        if (scenes != null) {
            for (i in 0 until scenes.length()) {
                if (sceneIndex != null && i != sceneIndex) continue
                val sc = scenes.optJSONObject(i) ?: continue
                val aksi = sc.optJSONArray("aksi") ?: JSONArray().also { sc.put("aksi", it) }
                // Remove itemKey from other characters in this scene
                var foundTarget = false
                for (j in 0 until aksi.length()) {
                    val a = aksi.optJSONObject(j) ?: continue
                    val who = a.optString("siapa").lowercase()
                    if (targetCharId != null && who == targetCharId.lowercase()) {
                        a.put("pegang", itemKey)
                        foundTarget = true
                    } else if (a.has("pegang") && a.optString("pegang").equals(itemKey, ignoreCase = true)) {
                        a.put("pegang", JSONObject.NULL)
                    }
                }
                if (targetCharId != null && !foundTarget) {
                    aksi.put(
                        JSONObject()
                            .put("siapa", targetCharId.lowercase())
                            .put("lakukan", "diam")
                            .put("pegang", itemKey)
                    )
                }
            }
        }
        return root.toString(2)
    }

    /** Updates the active scene background ("latar") directly inside the live JSON. */
    fun updateSceneBackgroundInJson(scriptJson: String, sceneIndex: Int, placeId: String): String {
        val norm = normalizeForParser(scriptJson)
        val root = JSONObject(norm.internalJson)
        val scenes = root.optJSONArray("adegan") ?: return norm.internalJson
        if (sceneIndex in 0 until scenes.length()) {
            scenes.optJSONObject(sceneIndex)?.put("latar", placeId)
        }
        return root.toString(2)
    }

    /** Sets or clears a specific character's held item ("pegang") directly inside the live JSON. */
    fun setCharacterHeldItemInJson(
        scriptJson: String,
        charId: String,
        itemKey: String?,
        sceneIndex: Int? = null
    ): String {
        val norm = normalizeForParser(scriptJson)
        val root = JSONObject(norm.internalJson)
        val cleanItem = itemKey?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
        val tokohArr = root.optJSONArray("tokoh") ?: JSONArray()
        for (i in 0 until tokohArr.length()) {
            val t = tokohArr.optJSONObject(i) ?: continue
            if (t.optString("id").equals(charId, ignoreCase = true)) {
                if (cleanItem != null) t.put("pegang", cleanItem) else t.remove("pegang")
            }
        }
        val scenes = root.optJSONArray("adegan")
        if (scenes != null) {
            for (i in 0 until scenes.length()) {
                if (sceneIndex != null && i != sceneIndex) continue
                val sc = scenes.optJSONObject(i) ?: continue
                val aksi = sc.optJSONArray("aksi") ?: JSONArray().also { sc.put("aksi", it) }
                var foundTarget = false
                for (j in 0 until aksi.length()) {
                    val a = aksi.optJSONObject(j) ?: continue
                    if (a.optString("siapa").equals(charId, ignoreCase = true)) {
                        if (cleanItem != null) a.put("pegang", cleanItem) else a.put("pegang", JSONObject.NULL)
                        foundTarget = true
                    }
                }
                if (!foundTarget && cleanItem != null) {
                    aksi.put(
                        JSONObject()
                            .put("siapa", charId.lowercase())
                            .put("lakukan", "diam")
                            .put("pegang", cleanItem)
                    )
                }
            }
        }
        return root.toString(2)
    }
}
