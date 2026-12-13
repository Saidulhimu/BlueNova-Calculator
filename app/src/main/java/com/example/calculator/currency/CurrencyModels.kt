package com.example.calculator.currency

data class CurrencyInfo(
    val code: String,
    val name: String,
    val country: String,
    val symbol: String,
    val flag: String
)

data class ConversionState(
    val baseCurrency: CurrencyInfo,
    val targetCurrency: CurrencyInfo,
    val inputAmount: Double = 1.0,
    val convertedAmount: Double? = null,
    val exchangeRate: Double? = null,
    val lastUpdatedTimestamp: Long? = null,
    val isLive: Boolean = false,
    val isOfflineCached: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

object SupportedCurrencies {
    val ALL = listOf(
        CurrencyInfo("BDT", "Bangladeshi Taka", "Bangladesh", "৳", "🇧🇩"),
        CurrencyInfo("USD", "US Dollar", "United States", "$", "🇺🇸"),
        CurrencyInfo("EUR", "Euro", "European Union", "€", "🇪🇺"),
        CurrencyInfo("GBP", "British Pound", "United Kingdom", "£", "🇬🇧"),
        CurrencyInfo("INR", "Indian Rupee", "India", "₹", "🇮🇳"),
        CurrencyInfo("SAR", "Saudi Riyal", "Saudi Arabia", "﷼", "🇸🇦"),
        CurrencyInfo("AED", "UAE Dirham", "United Arab Emirates", "د.إ", "🇦🇪"),
        CurrencyInfo("PKR", "Pakistani Rupee", "Pakistan", "₨", "🇵🇰"),
        CurrencyInfo("CAD", "Canadian Dollar", "Canada", "CA$", "🇨🇦"),
        CurrencyInfo("AUD", "Australian Dollar", "Australia", "A$", "🇦🇺"),
        CurrencyInfo("JPY", "Japanese Yen", "Japan", "¥", "🇯🇵"),
        CurrencyInfo("CNY", "Chinese Yuan", "China", "¥", "🇨🇳"),
        CurrencyInfo("CHF", "Swiss Franc", "Switzerland", "CHF", "🇨🇭"),
        CurrencyInfo("SGD", "Singapore Dollar", "Singapore", "S$", "🇸🇬"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "Malaysia", "RM", "🇲🇾"),
        CurrencyInfo("TRY", "Turkish Lira", "Turkey", "₺", "🇹🇷"),
        CurrencyInfo("NZD", "New Zealand Dollar", "New Zealand", "NZ$", "🇳🇿"),
        CurrencyInfo("QAR", "Qatari Riyal", "Qatar", "﷼", "🇶🇦"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "Kuwait", "KD", "🇰🇼"),
        CurrencyInfo("BHD", "Bahraini Dinar", "Bahrain", "BD", "🇧🇭"),
        CurrencyInfo("OMR", "Omani Rial", "Oman", "﷼", "🇴🇲"),
        CurrencyInfo("KRW", "South Korean Won", "South Korea", "₩", "🇰🇷"),
        CurrencyInfo("THB", "Thai Baht", "Thailand", "฿", "🇹🇭"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Indonesia", "Rp", "🇮🇩"),
        CurrencyInfo("RUB", "Russian Ruble", "Russia", "₽", "🇷🇺"),
        CurrencyInfo("BRL", "Brazilian Real", "Brazil", "R$", "🇧🇷"),
        CurrencyInfo("ZAR", "South African Rand", "South Africa", "R", "🇿🇦"),
        CurrencyInfo("SEK", "Swedish Krona", "Sweden", "kr", "🇸🇪"),
        CurrencyInfo("NOK", "Norwegian Krone", "Norway", "kr", "🇳🇴"),
        CurrencyInfo("MXN", "Mexican Peso", "Mexico", "Mex$", "🇲🇽")
    )

    fun find(code: String): CurrencyInfo {
        return ALL.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: CurrencyInfo(code.uppercase(), code.uppercase(), "International", code, "🌐")
    }
}
