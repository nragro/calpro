package com.bengalbytes.calpro.currency

import com.bengalbytes.calpro.database.CurrencyRateDao
import com.bengalbytes.calpro.database.CurrencyRateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.MathContext
import java.time.LocalDate

data class CurrencyInfo(val code: String, val name: String, val symbol: String, val flag: String = "🌐")

object CurrencyData {
    val supportedCurrencies = listOf(
        CurrencyInfo("USD", "US Dollar", "$", "🇺🇸"),
        CurrencyInfo("EUR", "Euro", "€", "🇪🇺"),
        CurrencyInfo("GBP", "British Pound", "£", "🇬🇧"),
        CurrencyInfo("JPY", "Japanese Yen", "¥", "🇯🇵"),
        CurrencyInfo("CAD", "Canadian Dollar", "CA$", "🇨🇦"),
        CurrencyInfo("AUD", "Australian Dollar", "A$", "🇦🇺"),
        CurrencyInfo("CHF", "Swiss Franc", "CHF", "🇨🇭"),
        CurrencyInfo("CNY", "Chinese Yuan", "CN¥", "🇨🇳"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK$", "🇭🇰"),
        CurrencyInfo("SGD", "Singapore Dollar", "S$", "🇸🇬"),
        CurrencyInfo("INR", "Indian Rupee", "₹", "🇮🇳"),
        CurrencyInfo("BDT", "Bangladeshi Taka", "৳", "🇧🇩"),
        CurrencyInfo("PKR", "Pakistani Rupee", "Rs", "🇵🇰"),
        CurrencyInfo("LKR", "Sri Lankan Rupee", "Rs", "🇱🇰"),
        CurrencyInfo("BRL", "Brazilian Real", "R$", "🇧🇷"),
        CurrencyInfo("MXN", "Mexican Peso", "MX$", "🇲🇽"),
        CurrencyInfo("ZAR", "South African Rand", "R", "🇿🇦"),
        CurrencyInfo("AED", "UAE Dirham", "AED", "🇦🇪"),
        CurrencyInfo("SAR", "Saudi Riyal", "SAR", "🇸🇦"),
        CurrencyInfo("QAR", "Qatari Riyal", "QAR", "🇶🇦"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "KWD", "🇰🇼"),
        CurrencyInfo("BHD", "Bahraini Dinar", "BHD", "🇧🇭"),
        CurrencyInfo("OMR", "Omani Rial", "OMR", "🇴🇲"),
        CurrencyInfo("KRW", "South Korean Won", "₩", "🇰🇷"),
        CurrencyInfo("THB", "Thai Baht", "฿", "🇹🇭"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM", "🇲🇾"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp", "🇮🇩"),
        CurrencyInfo("PHP", "Philippine Peso", "₱", "🇵🇭"),
        CurrencyInfo("VND", "Vietnamese Dong", "₫", "🇻🇳"),
        CurrencyInfo("PLN", "Polish Zloty", "zł", "🇵🇱"),
        CurrencyInfo("SEK", "Swedish Krona", "kr", "🇸🇪"),
        CurrencyInfo("NOK", "Norwegian Krone", "kr", "🇳🇴"),
        CurrencyInfo("DKK", "Danish Krone", "kr", "🇩🇰"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ$", "🇳🇿"),
        CurrencyInfo("EGP", "Egyptian Pound", "EGP", "🇪🇬"),
        CurrencyInfo("TRY", "Turkish Lira", "₺", "🇹🇷"),
        CurrencyInfo("RUB", "Russian Ruble", "₽", "🇷🇺"),
        CurrencyInfo("HUF", "Hungarian Forint", "Ft", "🇭🇺"),
        CurrencyInfo("CZK", "Czech Koruna", "Kč", "🇨🇿"),
        CurrencyInfo("ILS", "Israeli Shekel", "₪", "🇮🇱"),
        CurrencyInfo("CLP", "Chilean Peso", "CLP$", "🇨🇱"),
        CurrencyInfo("COP", "Colombian Peso", "COL$", "🇨🇴"),
        CurrencyInfo("ARS", "Argentine Peso", "ARS$", "🇦🇷"),
        CurrencyInfo("PEN", "Peruvian Sol", "S/", "🇵🇪"),
        CurrencyInfo("NGN", "Nigerian Naira", "₦", "🇳🇬"),
        CurrencyInfo("KES", "Kenyan Shilling", "KSh", "🇰🇪"),
        CurrencyInfo("GHS", "Ghanaian Cedi", "GH₵", "🇬🇭"),
        CurrencyInfo("MAD", "Moroccan Dirham", "MAD", "🇲🇦")
    )

    val defaultRatesUSD = mapOf(
        "USD" to "1.0",
        "EUR" to "0.92",
        "GBP" to "0.78",
        "JPY" to "155.20",
        "CAD" to "1.38",
        "AUD" to "1.52",
        "CHF" to "0.89",
        "CNY" to "7.24",
        "HKD" to "7.82",
        "SGD" to "1.34",
        "INR" to "84.40",
        "BDT" to "120.50",
        "PKR" to "278.00",
        "LKR" to "292.00",
        "BRL" to "5.70",
        "MXN" to "20.10",
        "ZAR" to "18.20",
        "AED" to "3.67",
        "SAR" to "3.75",
        "QAR" to "3.64",
        "KWD" to "0.31",
        "BHD" to "0.38",
        "OMR" to "0.38",
        "KRW" to "1390.0",
        "THB" to "34.50",
        "MYR" to "4.45",
        "IDR" to "15800.0",
        "PHP" to "58.50",
        "VND" to "25400.0",
        "PLN" to "4.05",
        "SEK" to "10.80",
        "NOK" to "11.00",
        "DKK" to "6.90",
        "NZD" to "1.68",
        "EGP" to "49.20",
        "TRY" to "34.40",
        "RUB" to "100.0",
        "HUF" to "380.0",
        "CZK" to "23.50",
        "ILS" to "3.72",
        "CLP" to "970.0",
        "COP" to "4400.0",
        "ARS" to "1000.0",
        "PEN" to "3.78",
        "NGN" to "1680.0",
        "KES" to "129.0",
        "GHS" to "16.20",
        "MAD" to "10.10"
    )
}

class CurrencyRepository(private val dao: CurrencyRateDao) {

    val allRates: Flow<List<CurrencyRateEntity>> = dao.getAllRates()

    suspend fun seedDefaultsIfNeeded() = withContext(Dispatchers.IO) {
        val existingUSD = dao.getRate("USD")
        if (existingUSD == null) {
            val today = LocalDate.now().toString()
            val entities = CurrencyData.defaultRatesUSD.map { (code, rate) ->
                CurrencyRateEntity(
                    code = code,
                    rate = rate,
                    baseCurrency = "USD",
                    rateDate = today,
                    lastUpdatedTime = System.currentTimeMillis()
                )
            }
            dao.insertAll(entities)
        }
    }

    suspend fun convert(
        amount: BigDecimal,
        fromCurrency: String,
        toCurrency: String,
        cardFeePercent: BigDecimal = BigDecimal.ZERO,
        markupPercent: BigDecimal = BigDecimal.ZERO
    ): BigDecimal = withContext(Dispatchers.IO) {
        seedDefaultsIfNeeded()
        val fromEntity = dao.getRate(fromCurrency) ?: CurrencyRateEntity(fromCurrency, CurrencyData.defaultRatesUSD[fromCurrency] ?: "1.0", "USD", LocalDate.now().toString())
        val toEntity = dao.getRate(toCurrency) ?: CurrencyRateEntity(toCurrency, CurrencyData.defaultRatesUSD[toCurrency] ?: "1.0", "USD", LocalDate.now().toString())

        val fromRate = BigDecimal(fromEntity.rate)
        val toRate = BigDecimal(toEntity.rate)

        val mc = MathContext.DECIMAL128
        val usdAmount = if (fromRate == BigDecimal.ZERO) amount else amount.divide(fromRate, mc)
        var targetAmount = usdAmount * toRate

        if (cardFeePercent > BigDecimal.ZERO) {
            val feeMultiplier = BigDecimal.ONE + (cardFeePercent.divide(BigDecimal("100"), mc))
            targetAmount = targetAmount * feeMultiplier
        }
        if (markupPercent > BigDecimal.ZERO) {
            val markupMultiplier = BigDecimal.ONE + (markupPercent.divide(BigDecimal("100"), mc))
            targetAmount = targetAmount * markupMultiplier
        }

        targetAmount
    }

    suspend fun setManualRate(code: String, rate: BigDecimal) = withContext(Dispatchers.IO) {
        val entity = CurrencyRateEntity(
            code = code,
            rate = rate.toPlainString(),
            baseCurrency = "USD",
            rateDate = LocalDate.now().toString() + " (Manual)",
            lastUpdatedTime = System.currentTimeMillis()
        )
        dao.insert(entity)
    }
}
