package com.minikkasif.app.data

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Backup {

    fun export(state: AppState): String {
        val root = JSONObject()
        root.put("app", "ekransiz-cocuk")
        root.put("version", StateCodec.VERSION)
        root.put(
            "exportedAt",
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())
        )
        root.put("data", JSONObject(StateCodec.encode(state, includePin = false)))
        return root.toString(2)
    }

    fun import(raw: String): AppState? = StateCodec.decode(raw)
}
