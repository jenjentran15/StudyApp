package com.example.studysession.data.model
data class StudySession(
    val id: String = "",
    val subjectId: String = "",
    val title: String = "",
    val notes: String? = "",
    val durationMinutes: Int = 0,
    val rating: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "subjectId" to subjectId,
            "title" to title,
            ("notes" to notes ?: "") as Pair<String, Any>,
            "durationMinutes" to durationMinutes,
            "rating" to rating,
            "date" to date,
            "createdAt" to createdAt
        )
    }

    companion object {
        fun fromMap(id: String, subjectId: String, map: Map<String, Any>): StudySession {
            return StudySession(
                id = id,
                subjectId = subjectId,
                title = map["title"] as? String ?: "",
                notes = map["notes"] as? String ?: "",
                durationMinutes = (map["durationMinutes"] as? Long)?.toInt() ?: 0,
                rating = (map["rating"] as? Long)?.toInt() ?: 0,
                date = map["date"] as? Long ?: System.currentTimeMillis(),
                createdAt = map["createdAt"] as? Long ?: System.currentTimeMillis()
            )
        }
    }
}