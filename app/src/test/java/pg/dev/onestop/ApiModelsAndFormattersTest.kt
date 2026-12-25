package pg.dev.onestop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pg.dev.onestop.core.network.ApiClient
import pg.dev.onestop.core.network.GroceryRequirementDto
import pg.dev.onestop.core.network.InvestmentDto
import pg.dev.onestop.core.network.TourExpenseDto
import pg.dev.onestop.core.ui.components.Formatters

class ApiModelsAndFormattersTest {

    @Test
    fun parsesMultiPayerTourExpenseJson() {
        val raw = """
            {
              "id": "exp-1",
              "tourId": "tour-1",
              "item": "Resort Stay",
              "totalAmount": 9000,
              "category": "Accommodation",
              "expenseDate": "2026-12-20",
              "payers": [
                { "id": "p1", "participantId": "u1", "participantName": "Kiran", "paidAmount": 6000 },
                { "id": "p2", "participantId": "u2", "participantName": "Meera", "paidAmount": 3000 }
              ]
            }
        """.trimIndent()

        val parsed = ApiClient.json.decodeFromString<TourExpenseDto>(raw)
        assertEquals("Resort Stay", parsed.item)
        assertEquals(9000.0, parsed.totalAmount, 0.001)
        assertEquals(2, parsed.payers.size)
        assertEquals(9000.0, parsed.payers.sumOf { it.paidAmount }, 0.001)
    }

    @Test
    fun parsesGroceryRequirementAttributionJson() {
        val raw = """
            {
              "id": "g-1",
              "itemName": "Basmati Rice",
              "category": "Grains",
              "quantity": 5,
              "unit": "kg",
              "month": "2026-12",
              "status": "DONE",
              "addedByUserId": "u1",
              "addedByName": "Kiran",
              "addedAt": "2026-12-25T10:00:00.000Z",
              "doneByUserId": "u2",
              "doneByName": "Meera",
              "doneAt": "2026-12-25T12:30:00.000Z"
            }
        """.trimIndent()

        val parsed = ApiClient.json.decodeFromString<GroceryRequirementDto>(raw)
        assertEquals("DONE", parsed.status)
        assertEquals("Kiran", parsed.addedByName)
        assertEquals("Meera", parsed.doneByName)
    }

    @Test
    fun parsesFullInvestmentJson() {
        val raw = """
            {
              "id": "inv-1",
              "name": "Nifty 50 Index",
              "investmentType": "MUTUAL_FUND",
              "institution": "Zerodha Coin",
              "accountOrFolioNo": "FOLIO-99",
              "investedAmount": 240000,
              "currentValue": 295000,
              "expectedReturnRate": 12.5,
              "startDate": "2024-01-01",
              "maturityDate": "2034-01-01",
              "isSip": true,
              "sipAmount": 10000,
              "sipFrequency": "MONTHLY"
            }
        """.trimIndent()

        val parsed = ApiClient.json.decodeFromString<InvestmentDto>(raw)
        assertTrue(parsed.isSip)
        assertEquals("MUTUAL_FUND", parsed.investmentType)
        assertEquals(295000.0, parsed.currentValue ?: 0.0, 0.001)
    }

    @Test
    fun shiftsYearMonthAndFormatsCurrency() {
        assertEquals("2027-01", Formatters.shiftYearMonth("2026-12", 1))
        assertEquals("2025-12", Formatters.shiftYearMonth("2026-01", -1))
        assertTrue(Formatters.formatMoney(15000.0, "INR").startsWith("₹"))
    }
}
