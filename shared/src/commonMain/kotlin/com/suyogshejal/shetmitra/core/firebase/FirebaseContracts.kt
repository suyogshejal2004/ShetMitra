package com.suyogshejal.shetmitra.core.firebase

import com.suyogshejal.shetmitra.core.common.AppError
import com.suyogshejal.shetmitra.core.common.AppResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * Platform-independent authentication state for Firebase readiness.
 */
sealed interface AuthState {
    data object Unauthenticated : AuthState
    data class Authenticated(
        val uid: String,
        val displayLabel: String? = null,
    ) : AuthState
}

/**
 * Platform-independent auth gateway so Android/iOS Firebase SDKs stay
 * isolated behind platform implementations.
 */
interface FirebaseAuthGateway {
    fun observeAuthState(): Flow<AuthState>
    fun currentUserId(): String?
    suspend fun signOut(): AppResult<Unit>
}

/**
 * Platform-independent remote document gateway for future Firestore integration.
 */
interface RemoteDocumentGateway {
    suspend fun getDocumentJson(collectionPath: String, documentId: String): AppResult<String?>
    suspend fun upsertDocumentJson(collectionPath: String, documentId: String, json: String): AppResult<Unit>
    suspend fun deleteDocument(collectionPath: String, documentId: String): AppResult<Unit>
    fun observeCollectionJson(collectionPath: String): Flow<List<String>>
}

class NoOpFirebaseAuthGateway : FirebaseAuthGateway {
    private val state = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    override fun observeAuthState(): Flow<AuthState> = state.asStateFlow()
    override fun currentUserId(): String? = null
    override suspend fun signOut(): AppResult<Unit> = AppResult.Success(Unit)
}

class NoOpRemoteDocumentGateway : RemoteDocumentGateway {
    override suspend fun getDocumentJson(collectionPath: String, documentId: String): AppResult<String?> =
        AppResult.Error(AppError.Unauthorized)

    override suspend fun upsertDocumentJson(collectionPath: String, documentId: String, json: String): AppResult<Unit> =
        AppResult.Error(AppError.Unauthorized)

    override suspend fun deleteDocument(collectionPath: String, documentId: String): AppResult<Unit> =
        AppResult.Error(AppError.Unauthorized)

    override fun observeCollectionJson(collectionPath: String): Flow<List<String>> = flowOf(emptyList())
}
