package io.github.jan.einkaufszettel.root.data.local.db.adapters

import app.cash.sqldelight.ColumnAdapter
import kotlinx.serialization.json.Json

data object ListToStringAdapter: ColumnAdapter<List<String>, String> {

    override fun decode(databaseValue: String): List<String> {
        if (databaseValue.isBlank()) return emptyList()
        if (databaseValue.startsWith("[")) {
            return runCatching { Json.decodeFromString<List<String>>(databaseValue) }
                .getOrElse { databaseValue.split(",") }
        }
        return databaseValue.split(",")
    }

    override fun encode(value: List<String>): String {
        return Json.encodeToString(value)
    }

}