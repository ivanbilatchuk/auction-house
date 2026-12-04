package com.bilatchuk.auctionhouse.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

const val LOT_STATUS_UNKNOWN = "Unknown"

@Entity(tableName = "saved_lots")
data class SavedLotEntity(
    @PrimaryKey val id: Long,
    val sku: String,
    val title: String,
    // v3: renamed from `category` by AutoMigration(2 -> 3) + RenameColumn spec.
    @ColumnInfo(name = "category_name") val category: String?,
    @ColumnInfo(name = "estimate_low") val estimateLow: Double,
    @ColumnInfo(name = "estimate_high") val estimateHigh: Double,
    val currency: String,
    @ColumnInfo(name = "saved_at") val savedAt: Long,
    // v2: added by AutoMigration(1 -> 2); rows saved in v1 get the default.
    @ColumnInfo(defaultValue = LOT_STATUS_UNKNOWN) val status: String = LOT_STATUS_UNKNOWN,
)

@Entity(
    tableName = "lot_details",
    foreignKeys = [
        ForeignKey(
            entity = SavedLotEntity::class,
            parentColumns = ["id"],
            childColumns = ["lot_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class LotDetailsEntity(
    @PrimaryKey @ColumnInfo(name = "lot_id") val lotId: Long,
    val condition: String?,
    @ColumnInfo(name = "production_year") val productionYear: Int?,
    val country: String?,
    // v4: `provenance` split in two by the manual MIGRATION_3_4.
    @ColumnInfo(name = "provenance_source") val provenanceSource: String?,
    @ColumnInfo(name = "provenance_place") val provenancePlace: String?,
    val description: String?,
)

@Entity(
    tableName = "lot_tags",
    foreignKeys = [
        ForeignKey(
            entity = SavedLotEntity::class,
            parentColumns = ["id"],
            childColumns = ["lot_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["lot_id", "name"], unique = true)],
)
data class LotTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "lot_id") val lotId: Long,
    val name: String,
)
