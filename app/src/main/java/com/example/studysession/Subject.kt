package com.example.studysession.data.model

data class Subject(
    val id: String = "",
    val name: String = "",
    val color: String = "#6200EE",
    val description: String = "",
    val semester: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "name" to name,
            "color" to color,
            "description" to description,
            "semester" to semester,
            "createdAt" to createdAt
        )
    }

    companion object {
        fun fromMap(id: String, map: Map<String, Any>): Subject {
            return Subject(
                id = id,
                name = map["name"] as? String ?: "",
                color = map["color"] as? String ?: "#6200EE",
                description = map["description"] as? String ?: "",
                semester = map["semester"] as? String ?: "",
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis()
            )
        }
    }
}