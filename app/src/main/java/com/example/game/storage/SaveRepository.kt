package com.example.game.storage

import android.content.Context
import com.example.game.model.SaveData
import org.json.JSONObject
import java.io.File

class SaveRepository(context: Context) {
    private val saveFile = File(context.filesDir, "baba_yaga_save.json")

    fun load(): SaveData {
        return try {
            if (!saveFile.exists()) return SaveData()
            val json = JSONObject(saveFile.readText())
            val ranksObj = json.optJSONObject("bestRanks")
            val ranks = mutableMapOf<String, String>()
            if (ranksObj != null) {
                val keys = ranksObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    ranks[k] = ranksObj.optString(k, "B")
                }
            }
            SaveData(
                unlockedLevel = json.optInt("unlockedLevel", 0),
                currentLevel = json.optInt("currentLevel", 0),
                goldCoins = json.optInt("goldCoins", 5),
                armorTier = json.optInt("armorTier", 1),
                bonusAmmoTier = json.optInt("bonusAmmoTier", 0),
                intelUnlocked = json.optBoolean("intelUnlocked", false),
                bestRanks = ranks,
                muted = json.optBoolean("muted", false),
                highContrast = json.optBoolean("highContrast", false),
                hudScale = json.optDouble("hudScale", 1.0).toFloat().coerceIn(0.85f, 1.25f)
            )
        } catch (_: Exception) {
            SaveData()
        }
    }

    fun save(data: SaveData) {
        try {
            val ranksObj = JSONObject()
            data.bestRanks.forEach { (k, v) -> ranksObj.put(k, v) }
            val json = JSONObject()
                .put("unlockedLevel", data.unlockedLevel)
                .put("currentLevel", data.currentLevel)
                .put("goldCoins", data.goldCoins)
                .put("armorTier", data.armorTier)
                .put("bonusAmmoTier", data.bonusAmmoTier)
                .put("intelUnlocked", data.intelUnlocked)
                .put("bestRanks", ranksObj)
                .put("muted", data.muted)
                .put("highContrast", data.highContrast)
                .put("hudScale", data.hudScale.toDouble())
            saveFile.writeText(json.toString())
        } catch (_: Exception) {
            // Keep gameplay unaffected on transient storage failures
        }
    }
}
