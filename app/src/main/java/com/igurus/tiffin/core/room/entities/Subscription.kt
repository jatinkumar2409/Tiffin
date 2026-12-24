package com.igurus.tiffin.core.room.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local database entity storing a user's trial and subscription state.
 * References [User.uid] as a foreign key with cascading delete.
 */
@Entity(
    tableName = "subscriptions",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["uid"],
            childColumns = ["uid"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["uid"])]
)
data class Subscription(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val uid: Long,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = false,
    @ColumnInfo(name = "accessed_trial_on")
    val accessedTrialOn: Long? = null,
    @ColumnInfo(name = "subscribed_on")
    val subscribedOn: Long? = null,
    @ColumnInfo(name = "renewed_on")
    val renewedOn: Long? = null,
    @ColumnInfo(name = "expiry_date")
    val expiryDate: Long? = null
)
