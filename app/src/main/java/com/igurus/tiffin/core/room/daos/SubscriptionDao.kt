package com.igurus.tiffin.core.room.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.igurus.tiffin.core.room.entities.Subscription
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for managing [Subscription] records in Room.
 */
@Dao
interface SubscriptionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: Subscription): Long

    @Update
    suspend fun updateSubscription(subscription: Subscription)

    @Delete
    suspend fun deleteSubscription(subscription: Subscription)

    @Query("SELECT * FROM subscriptions WHERE uid = :uid ORDER BY id DESC LIMIT 1")
    suspend fun getSubscriptionByUser(uid: Long): Subscription?

    @Query("SELECT * FROM subscriptions WHERE uid = :uid ORDER BY id DESC LIMIT 1")
    fun observeSubscriptionByUser(uid: Long): Flow<Subscription?>

    @Query("SELECT * FROM subscriptions WHERE uid = :uid AND is_active = 1 ORDER BY id DESC LIMIT 1")
    suspend fun getActiveSubscription(uid: Long): Subscription?

    @Query("SELECT * FROM subscriptions WHERE uid = :uid AND is_active = 1 ORDER BY id DESC LIMIT 1")
    fun observeActiveSubscription(uid: Long): Flow<Subscription?>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM subscriptions WHERE uid = :uid AND is_active = 1 AND expiry_date IS NOT NULL AND expiry_date > :now)"
    )
    suspend fun hasActiveSubscription(uid: Long, now: Long = System.currentTimeMillis()): Boolean

    @Query(
        "SELECT EXISTS(SELECT 1 FROM subscriptions WHERE uid = :uid AND is_active = 1 AND expiry_date IS NOT NULL AND expiry_date > :now)"
    )
    fun observeHasActiveSubscription(uid: Long, now: Long = System.currentTimeMillis()): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM subscriptions WHERE uid = :uid AND accessed_trial_on IS NOT NULL)")
    suspend fun hasAccessedTrial(uid: Long): Boolean

    @Query(
        """
        UPDATE subscriptions
        SET is_active = :isActive,
            subscribed_on = :subscribedOn,
            renewed_on = :renewedOn,
            expiry_date = :expiryDate
        WHERE uid = :uid
        """
    )
    suspend fun updateSubscriptionStatus(
        uid: Long,
        isActive: Boolean,
        subscribedOn: Long?,
        renewedOn: Long?,
        expiryDate: Long?
    )

    @Query(
        """
        UPDATE subscriptions
        SET is_active = 0,
            expiry_date = :revertedAt
        WHERE uid = :uid AND is_active = 1
        """
    )
    suspend fun revertActiveSubscription(
        uid: Long,
        revertedAt: Long
    )

    @Query("UPDATE subscriptions SET is_active = 0 WHERE uid = :uid")
    suspend fun deactivateSubscriptionsForUser(uid: Long)

    @Query("DELETE FROM subscriptions WHERE uid = :uid")
    suspend fun deleteSubscriptionsForUser(uid: Long)

    @Query("SELECT * FROM subscriptions ORDER BY id DESC")
    fun observeAllSubscriptions(): Flow<List<Subscription>>
}
