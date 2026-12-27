package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.model.AnimalId
import com.example.model.ArtworkState
import com.example.model.BrushStroke
import com.example.model.SoundMode
import com.example.model.StrokePoint
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class PersistedSettings(
    val isMuted: Boolean = false,
    val soundMode: SoundMode = SoundMode.BOTH
)

data class PersistedAppData(
    val artworks: Map<AnimalId, ArtworkState> = emptyMap(),
    val settings: PersistedSettings = PersistedSettings()
)

class ColoringRepository(context: Context) {

    private val appContext = context.applicationContext
    private val storageFile = File(appContext.filesDir, "colori_animaux_state.json")

    fun loadAll(): PersistedAppData {
        if (!storageFile.exists()) return PersistedAppData()
        return runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            val root = JSONObject(raw)

            val settingsObj = root.optJSONObject("settings")
            val isMuted = settingsObj?.optBoolean("isMuted", false) ?: false
            val soundModeName = settingsObj?.optString("soundMode", SoundMode.BOTH.name)
                ?: SoundMode.BOTH.name
            val soundMode = runCatching { SoundMode.valueOf(soundModeName) }
                .getOrDefault(SoundMode.BOTH)

            val artworksObj = root.optJSONObject("artworks") ?: JSONObject()
            val artworks = mutableMapOf<AnimalId, ArtworkState>()

            AnimalId.entries.forEach { animalId ->
                val obj = artworksObj.optJSONObject(animalId.id) ?: return@forEach
                val zoneColors = mutableMapOf<String, Int>()
                val zonesObj = obj.optJSONObject("zoneColors")
                if (zonesObj != null) {
                    val keys = zonesObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        zoneColors[key] = zonesObj.getInt(key)
                    }
                }

                val strokes = mutableListOf<BrushStroke>()
                val strokesArr = obj.optJSONArray("strokes")
                if (strokesArr != null) {
                    for (i in 0 until strokesArr.length()) {
                        val sObj = strokesArr.optJSONObject(i) ?: continue
                        val ptsArr = sObj.optJSONArray("points") ?: continue
                        val pts = ArrayList<StrokePoint>(ptsArr.length())
                        for (j in 0 until ptsArr.length()) {
                            val ptArr = ptsArr.optJSONArray(j) ?: continue
                            if (ptArr.length() >= 2) {
                                pts.add(
                                    StrokePoint(
                                        x = ptArr.getDouble(0).toFloat(),
                                        y = ptArr.getDouble(1).toFloat()
                                    )
                                )
                            }
                        }
                        if (pts.isNotEmpty()) {
                            strokes.add(
                                BrushStroke(
                                    points = pts,
                                    colorArgb = sObj.getInt("colorArgb"),
                                    radius = sObj.getDouble("radius").toFloat(),
                                    isRainbow = sObj.optBoolean("isRainbow", false),
                                    isEraser = sObj.optBoolean("isEraser", false)
                                )
                            )
                        }
                    }
                }

                artworks[animalId] = ArtworkState(
                    animalId = animalId,
                    zoneColors = zoneColors,
                    strokes = strokes,
                    updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
                    celebrated = obj.optBoolean("celebrated", false)
                )
            }

            PersistedAppData(
                artworks = artworks,
                settings = PersistedSettings(isMuted = isMuted, soundMode = soundMode)
            )
        }.getOrDefault(PersistedAppData())
    }

    fun saveAll(data: PersistedAppData) {
        runCatching {
            val root = JSONObject()
            root.put(
                "settings",
                JSONObject().apply {
                    put("isMuted", data.settings.isMuted)
                    put("soundMode", data.settings.soundMode.name)
                }
            )

            val artworksObj = JSONObject()
            data.artworks.forEach { (animalId, state) ->
                val zonesObj = JSONObject()
                state.zoneColors.forEach { (zoneId, argb) ->
                    zonesObj.put(zoneId, argb)
                }

                val strokesArr = JSONArray()
                state.strokes.forEach { stroke ->
                    val ptsArr = JSONArray()
                    stroke.points.forEach { pt ->
                        val pair = JSONArray()
                        pair.put(pt.x.toDouble())
                        pair.put(pt.y.toDouble())
                        ptsArr.put(pair)
                    }
                    strokesArr.put(
                        JSONObject().apply {
                            put("colorArgb", stroke.colorArgb)
                            put("radius", stroke.radius.toDouble())
                            put("isRainbow", stroke.isRainbow)
                            put("isEraser", stroke.isEraser)
                            put("points", ptsArr)
                        }
                    )
                }

                artworksObj.put(
                    animalId.id,
                    JSONObject().apply {
                        put("zoneColors", zonesObj)
                        put("strokes", strokesArr)
                        put("updatedAtMillis", state.updatedAtMillis)
                        put("celebrated", state.celebrated)
                    }
                )
            }
            root.put("artworks", artworksObj)

            val tmpFile = File(appContext.filesDir, "colori_animaux_state.tmp")
            tmpFile.writeText(root.toString(), Charsets.UTF_8)
            if (!tmpFile.renameTo(storageFile)) {
                storageFile.writeText(root.toString(), Charsets.UTF_8)
                tmpFile.delete()
            }
        }
    }

    fun createShareIntent(
        animalId: AnimalId,
        artwork: ArtworkState,
        chooserTitle: String,
        shareText: String
    ): Intent? {
        return runCatching {
            val definition = AnimalCatalog.get(animalId)
            val bitmap = AnimalCatalog.renderArtworkBitmap(definition, artwork, sizePx = 1080)
            val shareDir = File(appContext.cacheDir, "shared_artworks").apply { mkdirs() }
            val imageFile = File(shareDir, "colorianimaux_${animalId.id}.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            val uri: Uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                imageFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(sendIntent, chooserTitle)
        }.getOrNull()
    }
}
