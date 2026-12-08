package com.example.data.model

import kotlin.math.abs
import kotlin.math.roundToLong

object NumberToWordsInr {

    private val ones = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )
    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    fun convert(amount: Double): String {
        val safe = abs(amount)
        val rupees = safe.toLong()
        val paise = ((safe - rupees) * 100.0).roundToLong().coerceIn(0, 99)

        val rupeePart = if (rupees == 0L) "Zero" else convertIndianNumber(rupees)
        return if (paise > 0L) {
            "Rupees $rupeePart and ${convertIndianNumber(paise)} Paise Only"
        } else {
            "Rupees $rupeePart Only"
        }
    }

    private fun convertIndianNumber(n: Long): String {
        if (n < 20) return ones[n.toInt()]
        if (n < 100) {
            val rem = (n % 10).toInt()
            return tens[(n / 10).toInt()] + if (rem > 0) " ${ones[rem]}" else ""
        }
        if (n < 1_000) {
            val rem = n % 100
            return "${ones[(n / 100).toInt()]} Hundred" + if (rem > 0) " ${convertIndianNumber(rem)}" else ""
        }
        if (n < 100_000) {
            val rem = n % 1_000
            return "${convertIndianNumber(n / 1_000)} Thousand" + if (rem > 0) " ${convertIndianNumber(rem)}" else ""
        }
        if (n < 10_000_000) {
            val rem = n % 100_000
            return "${convertIndianNumber(n / 100_000)} Lakh" + if (rem > 0) " ${convertIndianNumber(rem)}" else ""
        }
        val rem = n % 10_000_000
        return "${convertIndianNumber(n / 10_000_000)} Crore" + if (rem > 0) " ${convertIndianNumber(rem)}" else ""
    }

    fun stateCodeFor(state: String): String = when (state.lowercase()) {
        "jammu & kashmir" -> "01"
        "himachal pradesh" -> "02"
        "punjab" -> "03"
        "chandigarh" -> "04"
        "uttarakhand" -> "05"
        "haryana" -> "06"
        "delhi" -> "07"
        "rajasthan" -> "08"
        "uttar pradesh" -> "09"
        "bihar" -> "10"
        "sikkim" -> "11"
        "arunachal pradesh" -> "12"
        "nagaland" -> "13"
        "manipur" -> "14"
        "mizoram" -> "15"
        "tripura" -> "16"
        "meghalaya" -> "17"
        "assam" -> "18"
        "west bengal" -> "19"
        "jharkhand" -> "20"
        "odisha" -> "21"
        "chhattisgarh" -> "22"
        "madhya pradesh" -> "23"
        "gujarat" -> "24"
        "maharashtra" -> "27"
        "karnataka" -> "29"
        "goa" -> "30"
        "kerala" -> "32"
        "tamil nadu" -> "33"
        "puducherry" -> "34"
        "telangana" -> "36"
        "andhra pradesh" -> "37"
        else -> "09"
    }
}
