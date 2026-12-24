package com.igurus.tiffin.repos

import com.igurus.tiffin.core.room.entities.Subscription
import com.igurus.tiffin.core.room.daos.SubscriptionDao
import java.util.Calendar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Data source contract for managing user subscriptions in local Room storage.
 */
interface SubscriptionRepository {
    suspend fun saveSubscription(subscription: Subscription): Result<Subscription>
    suspend fun upgradeForNextMonth(uid: Long): Result<Subscription>
    suspend fun revertSubscription(uid: Long): Result<Unit>
    suspend fun hasActiveSubscription(uid: Long): Boolean
    fun observeHasActiveSubscription(uid: Long): Flow<Boolean>
    suspend fun getSubscriptionByUser(uid: Long): Subscription?
    fun observeSubscriptionByUser(uid: Long): Flow<Subscription?>
}

/**
 * Room-backed [SubscriptionRepository] supporting storing, monthly renewal/upgrade,
 * early cancellation/revert, and active-status verification.
 */
class LocalSubscriptionRepository(
    private val subscriptionDao: SubscriptionDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val nowProvider: () -> Long = System::currentTimeMillis
) : SubscriptionRepository {

    override suspend fun saveSubscription(subscription: Subscription): Result<Subscription> =
        withContext(ioDispatcher) {
            try {
                val generatedId = subscriptionDao.insertSubscription(subscription)
                Result.success(subscription.copy(id = generatedId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun upgradeForNextMonth(uid: Long): Result<Subscription> =
        withContext(ioDispatcher) {
            try {
                val now = nowProvider()
                val existing = subscriptionDao.getSubscriptionByUser(uid)
                val baseMillis = if (existing?.isActive == true && (existing.expiryDate ?: 0L) > now) {
                    existing.expiryDate!!
                } else {
                    now
                }
                val nextExpiry = addOneMonth(baseMillis)

                val upgraded = if (existing != null) {
                    existing.copy(
                        isActive = true,
                        subscribedOn = existing.subscribedOn ?: now,
                        renewedOn = now,
                        expiryDate = nextExpiry
                    ).also { subscriptionDao.updateSubscription(it) }
                } else {
                    val created = Subscription(
                        uid = uid,
                        isActive = true,
                        accessedTrialOn = null,
                        subscribedOn = now,
                        renewedOn = now,
                        expiryDate = nextExpiry
                    )
                    val id = subscriptionDao.insertSubscription(created)
                    created.copy(id = id)
                }

                Result.success(upgraded)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun revertSubscription(uid: Long): Result<Unit> =
        withContext(ioDispatcher) {
            try {
                val existing = subscriptionDao.getSubscriptionByUser(uid)
                    ?: return@withContext Result.failure(
                        NoSuchElementException("No subscription found for user $uid.")
                    )

                if (!existing.isActive) {
                    return@withContext Result.success(Unit)
                }

                subscriptionDao.revertActiveSubscription(
                    uid = uid,
                    revertedAt = nowProvider()
                )
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun hasActiveSubscription(uid: Long): Boolean = withContext(ioDispatcher) {
        val subscription = subscriptionDao.getActiveSubscription(uid)
        isSubscriptionActive(subscription, nowProvider())
    }

    override fun observeHasActiveSubscription(uid: Long): Flow<Boolean> =
        subscriptionDao.observeActiveSubscription(uid).map { subscription ->
            isSubscriptionActive(subscription, nowProvider())
        }

    private fun isSubscriptionActive(subscription: Subscription?, now: Long): Boolean {
        if (subscription == null || !subscription.isActive) return false
        val expiry = subscription.expiryDate ?: return false
        return expiry > now
    }

    override suspend fun getSubscriptionByUser(uid: Long): Subscription? =
        withContext(ioDispatcher) {
            subscriptionDao.getSubscriptionByUser(uid)
        }

    override fun observeSubscriptionByUser(uid: Long): Flow<Subscription?> =
        subscriptionDao.observeSubscriptionByUser(uid)

    private fun addOneMonth(startMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = startMillis
            add(Calendar.MONTH, 1)
        }.timeInMillis
    }
}
