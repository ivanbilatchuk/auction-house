package com.bilatchuk.auctionhouse.data.collection

import com.bilatchuk.auctionhouse.data.local.entity.LOT_STATUS_UNKNOWN
import com.bilatchuk.auctionhouse.data.local.entity.LotDetailsEntity
import com.bilatchuk.auctionhouse.data.local.entity.LotTagEntity
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotEntity
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotFull
import com.bilatchuk.auctionhouse.data.local.joinProvenance
import com.bilatchuk.auctionhouse.data.local.splitProvenance
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LocalMappingTest {

    private val lot = Lot(7, "CN-US-1933-DE", "1933 Double Eagle", "Coins", 5000.0, 9000.0, "USD", "Listed")
    private val details = LotDetails(
        lot = lot,
        condition = "Excellent",
        year = 1933,
        country = "USA",
        provenance = "Smithsonian, Washington",
        description = "Gold coin",
        tags = listOf("gold", "rare", "gold"),
    )

    @Test
    fun lotMapsToEntityAndBack() {
        val entity = lot.toEntity(savedAt = 42)

        assertEquals(42, entity.savedAt)
        assertEquals("Listed", entity.status)
        assertEquals(lot, entity.toDomain())
    }

    @Test
    fun blankStatusIsStoredAsUnknown() {
        assertEquals(LOT_STATUS_UNKNOWN, lot.copy(status = "").toEntity(savedAt = 0).status)
    }

    @Test
    fun detailsEntitySplitsProvenance() {
        val entity = details.toDetailsEntity()

        assertEquals(7, entity.lotId)
        assertEquals("Smithsonian", entity.provenanceSource)
        assertEquals("Washington", entity.provenancePlace)
        assertEquals(1933, entity.productionYear)
    }

    @Test
    fun tagsAreDeduplicated() {
        assertEquals(listOf("gold", "rare"), details.toTagEntities().map { it.name })
        assertTrue(details.toTagEntities().all { it.lotId == 7L })
    }

    @Test
    fun savedLotFullMapsToSavedLot() {
        val full = SavedLotFull(
            lot = lot.toEntity(savedAt = 100),
            details = details.toDetailsEntity(),
            tags = listOf(LotTagEntity(lotId = 7, name = "gold")),
        )

        val saved = full.toDomain()

        assertTrue(saved.hasDetails)
        assertEquals(100, saved.savedAtMillis)
        assertEquals("Smithsonian, Washington", saved.details.provenance)
        assertEquals(listOf("gold"), saved.details.tags)
        assertEquals(lot, saved.details.lot)
    }

    @Test
    fun savedLotWithoutDetailsHasNullFields() {
        val saved = SavedLotFull(lot = lot.toEntity(savedAt = 1), details = null, tags = emptyList()).toDomain()

        assertFalse(saved.hasDetails)
        assertNull(saved.details.condition)
        assertNull(saved.details.provenance)
    }

    @Test
    fun provenanceSplitAndJoinRoundTrip() {
        assertEquals("Private collection" to null, splitProvenance("Private collection"))
        assertEquals(null to "Kyiv", splitProvenance(", Kyiv"))
        assertEquals("A" to "B, C", splitProvenance("A, B, C"))
        assertEquals(null to null, splitProvenance(null))
        assertEquals("A, B", joinProvenance("A", "B"))
        assertEquals("A", joinProvenance("A", null))
        assertNull(joinProvenance(null, null))
    }
}
