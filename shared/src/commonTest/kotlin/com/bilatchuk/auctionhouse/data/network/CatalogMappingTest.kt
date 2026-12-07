package com.bilatchuk.auctionhouse.data.network

import com.bilatchuk.auctionhouse.data.network.dto.ItemDetailDto
import com.bilatchuk.auctionhouse.data.network.dto.ItemDetailsDto
import com.bilatchuk.auctionhouse.data.network.dto.ItemDto
import com.bilatchuk.auctionhouse.data.network.dto.ItemTagDto
import com.bilatchuk.auctionhouse.data.network.dto.PagedResultDto
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CatalogMappingTest {

    private val itemDto = ItemDto(
        id = 3,
        sku = "STP-GB-1840-PB",
        title = "Penny Black, 1840",
        categoryName = "Stamps",
        estimateLow = 300.0,
        estimateHigh = 600.0,
        currency = "USD",
        status = "Listed",
    )

    @Test
    fun itemDtoMapsToLot() {
        assertEquals(
            Lot(3, "STP-GB-1840-PB", "Penny Black, 1840", "Stamps", 300.0, 600.0, "USD", "Listed"),
            itemDto.toDomain(),
        )
    }

    @Test
    fun pagedResultKeepsPageAndTotal() {
        val page = PagedResultDto(items = listOf(itemDto, itemDto.copy(id = 4)), totalCount = 12, page = 2, pageSize = 2).toDomain()

        assertEquals(listOf(3L, 4L), page.lots.map { it.id })
        assertEquals(2, page.page)
        assertEquals(12, page.totalCount)
    }

    @Test
    fun itemDetailsMapsDetailAndTags() {
        val dto = ItemDetailsDto(
            id = 3, sku = "SKU", title = "Penny Black", categoryName = "Stamps",
            estimateLow = 300.0, estimateHigh = 600.0, currency = "USD", status = "Listed",
            detail = ItemDetailDto(
                condition = "Excellent",
                productionYear = 1840,
                countryOfOrigin = "United Kingdom",
                provenance = "Royal collection, London",
                description = "First adhesive postage stamp",
            ),
            tags = listOf(ItemTagDto("rare"), ItemTagDto(" "), ItemTagDto("")),
        )

        val details = dto.toDomain()

        assertEquals(3, details.lot.id)
        assertEquals("Stamps", details.lot.category)
        assertEquals("Excellent", details.condition)
        assertEquals(1840, details.year)
        assertEquals("United Kingdom", details.country)
        assertEquals("Royal collection, London", details.provenance)
        assertEquals("First adhesive postage stamp", details.description)
        assertEquals(listOf("rare"), details.tags, "blank tags are dropped")
    }

    @Test
    fun missingOrBlankDetailBecomesNulls() {
        val noDetail = ItemDetailsDto(id = 1).toDomain()
        assertNull(noDetail.condition)
        assertNull(noDetail.year)
        assertNull(noDetail.description)
        assertEquals(emptyList(), noDetail.tags)

        val blankCondition = ItemDetailsDto(id = 1, detail = ItemDetailDto(condition = "")).toDomain()
        assertNull(blankCondition.condition)
    }

    @Test
    fun jsonFromApiDecodesAndMaps() {
        val json = """
            {"items":[{"id":5,"sku":"PKM-JU-010-1ED","title":"Mewtwo Holo","slug":"mewtwo","categoryId":2,
              "categoryName":"Trading cards","estimateLow":250.00,"estimateHigh":400.00,"currency":"USD",
              "status":"InAuction","createdAt":"2026-10-23T20:46:07.123"}],
             "totalCount":1,"page":1,"pageSize":20}
        """.trimIndent()

        val page = NetworkJson.decodeFromString<PagedResultDto<ItemDto>>(json).toDomain()

        assertEquals(Lot(5, "PKM-JU-010-1ED", "Mewtwo Holo", "Trading cards", 250.0, 400.0, "USD", "InAuction"), page.lots.single())
    }
}
