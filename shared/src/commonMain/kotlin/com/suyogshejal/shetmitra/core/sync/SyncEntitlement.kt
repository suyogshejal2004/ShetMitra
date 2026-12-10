package com.suyogshejal.shetmitra.core.sync

import com.suyogshejal.shetmitra.core.common.AppResult

enum class SubscriptionTier {
    FREE,
    PRO,
}

/**
 * Represents a user's cloud-synchronization entitlement.
 * [verifiedByServer] must come from a trusted backend/auth claim rather than
 * an unverified client-side boolean.
 */
data class SyncEntitlement(
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val verifiedByServer: Boolean = false,
    val expiresAtEpochMs: Long? = null,
) {
    fun isExpired(nowEpochMs: Long): Boolean =
        expiresAtEpochMs != null && expiresAtEpochMs <= nowEpochMs
}

/**
 * Backend-verified entitlement check boundary (e.g. Firebase Custom Claims / Cloud Function).
 */
interface SyncEntitlementVerifier {
    suspend fun verifyEntitlement(nowEpochMs: Long): AppResult<SyncEntitlement>
}

/**
 * Enforces ShetkariMitra's Pro-only cloud sync rules:
 * - Free users have full local database functionality.
 * - Pro users with server-verified, non-expired entitlement get cloud sync & family sharing.
 * - Subscription expiry stops cloud sync but NEVER deletes local user data.
 */
object CloudSyncPolicy {
    fun canUseLocalDatabase(): Boolean = true

    fun shouldDeleteLocalDataOnExpiry(): Boolean = false

    fun canSyncToCloud(entitlement: SyncEntitlement, nowEpochMs: Long): Boolean {
        return entitlement.tier == SubscriptionTier.PRO &&
            entitlement.verifiedByServer &&
            !entitlement.isExpired(nowEpochMs)
    }
}

class LocalOnlyEntitlementVerifier : SyncEntitlementVerifier {
    override suspend fun verifyEntitlement(nowEpochMs: Long): AppResult<SyncEntitlement> =
        AppResult.Success(SyncEntitlement(tier = SubscriptionTier.FREE, verifiedByServer = false))
}
