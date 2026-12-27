package com.northfield.lanedeck.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.lanedeck.BuildConfig
import com.northfield.lanedeck.data.local.CssTestEntity
import com.northfield.lanedeck.data.local.LaneDeckPreferences
import com.northfield.lanedeck.data.local.SwolfLogEntity
import com.northfield.lanedeck.domain.SwimSetDeck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class CloudUserSummary(
    val uid: String,
    val email: String?,
    val displayName: String?,
)

class CloudSyncService(
    context: Context,
    private val preferences: LaneDeckPreferences,
) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    fun isFirebaseConfigured(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    fun currentUser(): CloudUserSummary? {
        if (!isFirebaseConfigured()) return null
        return runCatching {
            tenantAuth().currentUser?.let { user ->
                CloudUserSummary(
                    uid = user.uid,
                    email = user.email,
                    displayName = user.displayName,
                )
            }
        }.getOrNull()
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<CloudUserSummary> {
        val webClientIdRes = if (isFirebaseConfigured()) {
            appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
        } else {
            0
        }
        return when {
            !isFirebaseConfigured() -> Result.failure(
                IllegalStateException("Cloud sync is unavailable in offline preview builds without Firebase config."),
            )
            webClientIdRes == 0 -> Result.failure(
                IllegalStateException("Google Sign-In OAuth client ID is not configured yet for this app."),
            )
            else -> runCatching {
                val serverClientId = appContext.getString(webClientIdRes)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(serverClientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val credentialManager = CredentialManager.create(activityContext)
                val result = try {
                    credentialManager.getCredential(activityContext, request)
                } catch (e: NoCredentialException) {
                    throw IllegalStateException("No Google account credentials available on this device.", e)
                }
                val googleIdToken = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleIdToken.idToken, null)
                val authResult = tenantAuth().signInWithCredential(firebaseCred).await()
                val user = authResult.user
                    ?: error("Firebase Auth returned null user after credential sign-in.")
                CloudUserSummary(
                    uid = user.uid,
                    email = user.email,
                    displayName = user.displayName,
                )
            }
        }
    }

    suspend fun signOut() {
        if (!isFirebaseConfigured()) return
        runCatching { tenantAuth().signOut() }
    }

    suspend fun backupToCloud(
        decks: List<SwimSetDeck>,
        cssTests: List<CssTestEntity>,
        swolfLogs: List<SwolfLogEntity>,
    ): Result<Long> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Firebase is not initialized in this environment."),
            )
        }
        val user = tenantAuth().currentUser
            ?: return@withContext Result.failure(IllegalStateException("Sign in first to sync Pro cloud backup."))

        runCatching {
            val db = namedFirestore()
            val now = System.currentTimeMillis()
            val userRoot = db.collection("users").document(user.uid)
            uploadDecks(userRoot, decks, now)
            uploadCssHistory(userRoot, cssTests)
            uploadSwolfLogs(userRoot, swolfLogs)
            userRoot.collection("backups").document("latest")
                .set(
                    mapOf(
                        "deckCount" to decks.size,
                        "cssCount" to cssTests.size,
                        "swolfCount" to swolfLogs.size,
                        "syncedAt" to now,
                    ),
                    SetOptions.merge(),
                ).await()
            preferences.recordCloudSync(user.uid, now)
            now
        }
    }

    private suspend fun uploadDecks(
        userRoot: com.google.firebase.firestore.DocumentReference,
        decks: List<SwimSetDeck>,
        now: Long,
    ) {
        decks.take(50).forEach { deck ->
            userRoot.collection("records").document("swim_decks")
                .collection("items").document(deck.id)
                .set(
                    mapOf(
                        "id" to deck.id,
                        "title" to deck.title,
                        "course" to deck.course.name,
                        "presetType" to deck.presetType.name,
                        "payloadJson" to json.encodeToString(deck),
                        "updatedAt" to now,
                    ),
                    SetOptions.merge(),
                ).await()
        }
    }

    private suspend fun uploadCssHistory(
        userRoot: com.google.firebase.firestore.DocumentReference,
        cssTests: List<CssTestEntity>,
    ) {
        cssTests.take(100).forEach { css ->
            userRoot.collection("records").document("css_history")
                .collection("items").document(css.id)
                .set(
                    mapOf(
                        "id" to css.id,
                        "stroke" to css.stroke,
                        "course" to css.course,
                        "cssMps" to css.cssMetersPerSecond,
                        "pace100" to css.paceSecondsPer100,
                        "recordedAt" to css.recordedAtEpochMs,
                    ),
                    SetOptions.merge(),
                ).await()
        }
    }

    private suspend fun uploadSwolfLogs(
        userRoot: com.google.firebase.firestore.DocumentReference,
        swolfLogs: List<SwolfLogEntity>,
    ) {
        swolfLogs.take(100).forEach { swolf ->
            userRoot.collection("records").document("swolf_sessions")
                .collection("items").document(swolf.id)
                .set(
                    mapOf(
                        "id" to swolf.id,
                        "stroke" to swolf.stroke,
                        "course" to swolf.course,
                        "swolfScore" to swolf.swolfScore,
                        "strokes" to swolf.strokesPerLength,
                        "seconds" to swolf.secondsPerLength,
                        "recordedAt" to swolf.recordedAtEpochMs,
                    ),
                    SetOptions.merge(),
                ).await()
        }
    }

    private fun tenantAuth(): FirebaseAuth =
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }

    private fun namedFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
}
