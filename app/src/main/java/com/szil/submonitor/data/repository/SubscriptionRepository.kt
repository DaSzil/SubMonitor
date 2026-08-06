package com.szil.submonitor.data.repository

import com.szil.submonitor.data.local.SubscriptionDao
import com.szil.submonitor.data.local.SubscriptionEntity
import com.szil.submonitor.domain.model.BillingCycle
import com.szil.submonitor.domain.model.Subscription
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SubscriptionRepository(private val dao: SubscriptionDao) {

    fun getAllSubscriptions(): Flow<List<Subscription>> {
        return dao.getAll().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun deleteSubscriptions(subscriptions: List<Subscription>) {
        subscriptions.forEach { dao.delete(it.toEntity()) }
    }

    suspend fun deleteAllSubscriptions() {
        dao.deleteAll()
    }

    suspend fun addSubscription(subscription: Subscription) {
        dao.insert(subscription.toEntity())
    }

    suspend fun updateSubscription(subscription: Subscription) {
        dao.update(subscription.toEntity())
    }

    suspend fun deleteSubscription(subscription: Subscription) {
        dao.delete(subscription.toEntity())
    }
}


private fun SubscriptionEntity.toDomainModel(): Subscription {
    return Subscription(
        id = id,
        name = name,
        cost = cost,
        currency = currency,
        billingCycle = BillingCycle.valueOf(billingCycle),
        nextRenewalDate = nextRenewalDate,
        category = category
    )
}

private fun Subscription.toEntity(): SubscriptionEntity {
    return SubscriptionEntity(
        id = id,
        name = name,
        cost = cost,
        currency= currency,
        billingCycle = billingCycle.name,
        nextRenewalDate = nextRenewalDate,
        category = category
    )
}

