package com.kakeibo.core

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CoreTest {

    @Test
    fun category_allCases_haveLocalizedNames() {
        assertEquals(9, Category.values().size)

        assertEquals(Category.groceries, Category.valueOf("groceries"))
        assertEquals("食料品", Category.groceries.jaName)
        assertEquals("Groceries", Category.groceries.enName)
        assertEquals("食料品", Category.groceries.displayName(java.util.Locale.JAPANESE))
        assertEquals("Groceries", Category.groceries.displayName(java.util.Locale.ENGLISH))

        assertEquals("外食", Category.dining.jaName)
        assertEquals("Dining", Category.dining.enName)
        assertEquals("交通", Category.transport.jaName)
        assertEquals("Transport", Category.transport.enName)
        assertEquals("日用品", Category.household.jaName)
        assertEquals("Household", Category.household.enName)
        assertEquals("子ども", Category.kids.jaName)
        assertEquals("Kids", Category.kids.enName)
        assertEquals("医療", Category.health.jaName)
        assertEquals("Health", Category.health.enName)
        assertEquals("買い物", Category.shopping.jaName)
        assertEquals("Shopping", Category.shopping.enName)
        assertEquals("光熱・通信", Category.utilities.jaName)
        assertEquals("Utilities", Category.utilities.enName)
        assertEquals("その他", Category.other.jaName)
        assertEquals("Other", Category.other.enName)
    }

    @Test
    fun paymentMethod_cases() {
        assertEquals(5, PaymentMethod.values().size)
        assertEquals("cash", PaymentMethod.cash.name)
        assertEquals("credit", PaymentMethod.credit.name)
        assertEquals("icCard", PaymentMethod.icCard.name)
        assertEquals("qrPay", PaymentMethod.qrPay.name)
        assertEquals("other", PaymentMethod.other.name)
    }

    @Test
    fun confidence_cases() {
        assertEquals(3, Confidence.values().size)
        assertEquals("high", Confidence.high.name)
        assertEquals("medium", Confidence.medium.name)
        assertEquals("low", Confidence.low.name)
    }

    @Test
    fun lineItemDraft_isImmutable_andEquality() {
        val item = LineItemDraft("Apple", "Apple", 120, true)
        assertEquals("Apple", item.name)
        assertEquals("Apple", item.nameEn)
        assertEquals(120, item.priceYen)
        assertTrue(item.isReducedRate)

        val copy = LineItemDraft("Apple", "Apple", 120, true)
        assertEquals(item, copy)
        assertEquals(item.hashCode(), copy.hashCode())

        val differentPrice = LineItemDraft("Apple", "Apple", 130, true)
        assertNotEquals(item, differentPrice)

        val negativeDiscount = LineItemDraft("Coupon", null, -50, false)
        assertEquals(-50, negativeDiscount.priceYen)
        assertNull(negativeDiscount.nameEn)
        assertFalse(negativeDiscount.isReducedRate)
    }

    @Test
    fun receiptDraft_isImmutable_andEquality_withConfidence() {
        val items = listOf(
            LineItemDraft("Apple", null, 120, false),
            LineItemDraft("Coupon", null, -50, false)
        )
        val confidence = mapOf(
            ReceiptField.store to Confidence.low,
            ReceiptField.totalYen to Confidence.medium,
            ReceiptField.category to Confidence.high
        )
        val draft = ReceiptDraft(
            store = "Store A",
            storeEn = "Store A En",
            dayKey = "2024-01-15",
            time = "14:30",
            totalYen = 1000,
            tax10Yen = 91,
            tax8Yen = 8,
            payment = PaymentMethod.credit,
            category = Category.groceries,
            invoiceNumber = "INV-001",
            items = items,
            fieldConfidence = confidence
        )

        assertEquals("Store A", draft.store)
        assertEquals("Store A En", draft.storeEn)
        assertEquals("2024-01-15", draft.dayKey)
        assertEquals("14:30", draft.time)
        assertEquals(1000, draft.totalYen)
        assertEquals(91, draft.tax10Yen)
        assertEquals(8, draft.tax8Yen)
        assertEquals(PaymentMethod.credit, draft.payment)
        assertEquals(Category.groceries, draft.category)
        assertEquals("INV-001", draft.invoiceNumber)
        assertEquals(2, draft.items.size)
        assertEquals(confidence, draft.fieldConfidence)
        assertEquals(Confidence.low, draft.fieldConfidence[ReceiptField.store])

        val copy = ReceiptDraft(
            store = "Store A",
            storeEn = "Store A En",
            dayKey = "2024-01-15",
            time = "14:30",
            totalYen = 1000,
            tax10Yen = 91,
            tax8Yen = 8,
            payment = PaymentMethod.credit,
            category = Category.groceries,
            invoiceNumber = "INV-001",
            items = items,
            fieldConfidence = confidence
        )
        assertEquals(draft, copy)
        assertEquals(draft.hashCode(), copy.hashCode())

        // uncertain fields preserved as null
        val empty = ReceiptDraft()
        assertNull(empty.store)
        assertNull(empty.totalYen)
        assertNull(empty.payment)
        assertNull(empty.category)
        assertTrue(empty.items.isEmpty())
        assertTrue(empty.fieldConfidence.isEmpty())
    }

    @Test
    fun yen_format() {
        assertEquals("¥0", Yen.format(0))
        assertEquals("¥1,234", Yen.format(1234))
        assertEquals("¥12,345", Yen.format(12345))
        assertEquals("-¥500", Yen.format(-500))
        assertEquals("-¥1,234", Yen.format(-1234))
        assertEquals("¥100", Yen.format(100))
        assertEquals("-¥10,000", Yen.format(-10000))
    }

    @Test
    fun receiptDraft_json_roundTrip_includingUncertainFields() {
        val items = listOf(
            LineItemDraft("Apple", null, 120, false),
            LineItemDraft("Coupon", null, -50, false)
        )
        val draft = ReceiptDraft(
            store = "Store A",
            storeEn = "Store A En",
            dayKey = "2024-01-15",
            time = "14:30",
            totalYen = 70,
            tax10Yen = 6,
            tax8Yen = 1,
            payment = PaymentMethod.credit,
            category = Category.groceries,
            invoiceNumber = "INV-001",
            items = items,
            fieldConfidence = mapOf(
                ReceiptField.store to Confidence.low,
                ReceiptField.totalYen to Confidence.medium
            )
        )

        val json = Json { }
        val str = json.encodeToString(ReceiptDraft.serializer(), draft)
        val decoded = json.decodeFromString<ReceiptDraft>(str)

        assertEquals(draft, decoded)
        assertEquals("Store A", decoded.store)
        assertEquals("Store A En", decoded.storeEn)
        assertEquals("2024-01-15", decoded.dayKey)
        assertEquals("14:30", decoded.time)
        assertEquals(70, decoded.totalYen)
        assertEquals(PaymentMethod.credit, decoded.payment)
        assertEquals(Category.groceries, decoded.category)
        assertEquals(2, decoded.items.size)
        assertEquals(-50, decoded.items[1].priceYen)
        assertEquals(Confidence.low, decoded.fieldConfidence[ReceiptField.store])
        assertEquals(Confidence.medium, decoded.fieldConfidence[ReceiptField.totalYen])
    }

    @Test
    fun receiptDraft_json_roundTrip_nullableAndUncertainFields() {
        val draft = ReceiptDraft(
            store = null,
            totalYen = null,
            payment = null,
            category = null,
            items = emptyList(),
            fieldConfidence = emptyMap()
        )

        val json = Json { }
        val str = json.encodeToString(ReceiptDraft.serializer(), draft)
        val decoded = json.decodeFromString<ReceiptDraft>(str)

        assertEquals(draft, decoded)
        assertNull(decoded.store)
        assertNull(decoded.totalYen)
        assertNull(decoded.payment)
        assertNull(decoded.category)
        assertTrue(decoded.items.isEmpty())
        assertTrue(decoded.fieldConfidence.isEmpty())
    }
}
