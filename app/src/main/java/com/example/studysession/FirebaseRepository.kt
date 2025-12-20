package com.example.studysession.data.repository

import com.example.studysession.data.model.StudySession
import com.example.studysession.data.model.Subject
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
class FirebaseRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val subjectsCollection = firestore.collection("subjects")
    fun getAllSubjects(): Flow<List<Subject>> = callbackFlow {
        val listener = subjectsCollection
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val subjects = snapshot?.documents?.map { doc ->
                    Subject.fromMap(doc.id, doc.data ?: emptyMap())
                } ?: emptyList()

                trySend(subjects)
            }

        awaitClose { listener.remove() }
    }
    fun getSubjectById(subjectId: String): Flow<Subject?> = callbackFlow {
        val listener = subjectsCollection.document(subjectId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val subject = snapshot?.let {
                    if (it.exists()) {
                        Subject.fromMap(it.id, it.data ?: emptyMap())
                    } else null
                }

                trySend(subject)
            }

        awaitClose { listener.remove() }
    }
    suspend fun insertSubject(subject: Subject): String {
        val docRef = subjectsCollection.document()
        docRef.set(subject.toMap()).await()
        return docRef.id
    }
    suspend fun updateSubject(subject: Subject) {
        subjectsCollection.document(subject.id)
            .set(subject.toMap())
            .await()
    }
    suspend fun deleteSubject(subject: Subject) {
        // First delete all study sessions
        val sessions = subjectsCollection.document(subject.id)
            .collection("studySessions")
            .get()
            .await()
        sessions.documents.forEach { doc ->
            doc.reference.delete().await()
        }
        subjectsCollection.document(subject.id).delete().await()
    }
    fun getSessionsBySubject(subjectId: String): Flow<List<StudySession>> = callbackFlow {
        val listener = subjectsCollection.document(subjectId)
            .collection("studySessions")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val sessions = snapshot?.documents?.map { doc ->
                    StudySession.fromMap(doc.id, subjectId, doc.data ?: emptyMap())
                } ?: emptyList()

                trySend(sessions)
            }

        awaitClose { listener.remove() }
    }
    fun getAllStudySessions(): Flow<List<StudySession>> = callbackFlow {
        // Use collectionGroup to query all studySessions subcollections at once
        val listener = firestore.collectionGroup("studySessions")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // If collection group fails, send empty list
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val sessions = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        // Extract subjectId from the document path
                        val subjectId = doc.reference.parent.parent?.id ?: ""
                        StudySession.fromMap(doc.id, subjectId, doc.data ?: emptyMap())
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(sessions)
            }

        awaitClose { listener.remove() }
    }
    fun getTotalStudyTimeForSubject(subjectId: String): Flow<Int> = callbackFlow {
        val listener = subjectsCollection.document(subjectId)
            .collection("studySessions")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(0)
                    return@addSnapshotListener
                }

                val totalMinutes = snapshot?.documents?.sumOf { doc ->
                    (doc.data?.get("durationMinutes") as? Long)?.toInt() ?: 0
                } ?: 0

                trySend(totalMinutes)
            }

        awaitClose { listener.remove() }
    }
    fun getTotalStudyTimeSince(startDate: Long): Flow<Int> = callbackFlow {
        // Use collection group query
        val listener = firestore.collectionGroup("studySessions")
            .whereGreaterThanOrEqualTo("date", startDate)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(0)
                    return@addSnapshotListener
                }

                val totalMinutes = snapshot?.documents?.sumOf { doc ->
                    (doc.data?.get("durationMinutes") as? Long)?.toInt() ?: 0
                } ?: 0

                trySend(totalMinutes)
            }

        awaitClose { listener.remove() }
    }
    suspend fun insertSession(session: StudySession): String {
        val docRef = subjectsCollection
            .document(session.subjectId)
            .collection("studySessions")
            .document()

        docRef.set(session.toMap()).await()
        return docRef.id
    }
    suspend fun updateSession(session: StudySession) {
        subjectsCollection
            .document(session.subjectId)
            .collection("studySessions")
            .document(session.id)
            .set(session.toMap())
            .await()
    }
    suspend fun deleteSession(session: StudySession) {
        subjectsCollection
            .document(session.subjectId)
            .collection("studySessions")
            .document(session.id)
            .delete()
            .await()
    }
    fun getSessionById(subjectId: String, sessionId: String): Flow<StudySession?> = callbackFlow {
        val listener = subjectsCollection
            .document(subjectId)
            .collection("studySessions")
            .document(sessionId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val session = snapshot?.let {
                    if (it.exists()) {
                        StudySession.fromMap(it.id, subjectId, it.data ?: emptyMap())
                    } else null
                }

                trySend(session)
            }

        awaitClose { listener.remove() }
    }

    // Additional methods for compatibility with screens
    fun getSubjects(): Flow<List<Subject>> = getAllSubjects()
    suspend fun addSubject(subject: Subject): String = insertSubject(subject)
    suspend fun addStudySession(session: StudySession): String = insertSession(session)
}