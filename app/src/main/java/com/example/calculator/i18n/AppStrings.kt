package com.example.calculator.i18n

enum class AppLanguage {
    ENGLISH, BENGALI
}

object AppStrings {

    fun get(key: String, language: AppLanguage): String {
        val entry = STRINGS[key] ?: return key
        return if (language == AppLanguage.BENGALI) entry.second else entry.first
    }

    private val STRINGS = mapOf(
        "app_name" to Pair("BlueNova Calculator", "ব্লুনোভা ক্যালকুলেটর"),
        "tab_calculator" to Pair("Calculator", "ক্যালকুলেটর"),
        "tab_scientific" to Pair("Scientific", "বৈজ্ঞানিক"),
        "tab_financial" to Pair("Financial", "আর্থিক"),
        "tab_formula_lab" to Pair("Formula Lab", "ফর্মুলা ল্যাব"),
        "tab_currency" to Pair("Currency", "মুদ্রা রূপান্তর"),
        "tab_history" to Pair("History", "ইতিহাস"),
        "settings" to Pair("Settings", "সেটিংস"),

        // Settings items
        "language" to Pair("Language", "ভাষা"),
        "theme" to Pair("Theme", "থিম"),
        "theme_system" to Pair("System Default", "সিস্টেম ডিফল্ট"),
        "theme_dark" to Pair("Dark Navy", "ডার্ক নেভি"),
        "theme_light" to Pair("Light Blue", "হালকা নীল"),
        "haptic_feedback" to Pair("Haptic Feedback", "স্পর্শ কম্পন (হ্যাপটিক)"),
        "button_sounds" to Pair("Button Sounds", "বোতামের শব্দ"),
        "number_grouping" to Pair("Number Grouping", "সংখ্যার ফরম্যাট"),
        "grouping_south_asian" to Pair("Lakh / Crore (12,34,567)", "লাখ / কোটি (১২,৩৪,৫৬৭)"),
        "grouping_international" to Pair("Million / Billion (1,234,567)", "মিলিয়ন / বিলিয়ন (১,২৩৪,৫৬৭)"),
        "bengali_numerals" to Pair("Bengali Digits (১২৩৪৫)", "বাংলা সংখ্যা পদ্ধতি (১২৩৪৫)"),
        "decimal_precision" to Pair("Decimal Precision", "দশমিক সূক্ষ্মতা"),
        "angle_unit" to Pair("Default Angle Unit", "ডিফল্ট কোণ একক"),
        "degree" to Pair("Degrees (DEG)", "ডিগ্রি (DEG)"),
        "radian" to Pair("Radians (RAD)", "রেডিয়ান (RAD)"),
        "close" to Pair("Close", "বন্ধ করুন"),
        "reset_defaults" to Pair("Reset Defaults", "ডিফল্ট পুনরুদ্ধার"),

        // Main calculator
        "clear_all" to Pair("AC", "AC"),
        "delete" to Pair("DEL", "DEL"),
        "copy" to Pair("Copy", "কপি"),
        "copied_clipboard" to Pair("Copied to clipboard", "ক্লিপবোর্ডে কপি করা হয়েছে"),
        "paste" to Pair("Paste", "পেস্ট"),
        "history_empty" to Pair("No calculations yet", "এখনো কোনো গণনা নেই"),
        "search_history" to Pair("Search history...", "ইতিহাস অনুসন্ধান..."),
        "pinned" to Pair("Pinned", "পিন করা"),
        "all" to Pair("All", "সব"),
        "clear_history" to Pair("Clear History", "ইতিহাস মুছুন"),
        "clear_history_confirm" to Pair("Clear all unpinned calculation history?", "সব আনপিন করা ইতিহাস মুছে ফেলবেন?"),
        "cancel" to Pair("Cancel", "বাতিল"),
        "delete_item" to Pair("Delete", "মুছুন"),
        "export_csv" to Pair("Export CSV", "CSV এক্সপোর্ট"),

        // Scientific
        "angle_deg" to Pair("DEG", "DEG"),
        "angle_rad" to Pair("RAD", "RAD"),
        "memory_stored" to Pair("Memory Stored", "মেমোরিতে সংরক্ষিত"),
        "memory_recalled" to Pair("Memory Recalled", "মেমোরি থেকে আনা হয়েছে"),
        "memory_cleared" to Pair("Memory Cleared", "মেমোরি পরিষ্কার করা হয়েছে"),

        // Financial
        "fin_loan_emi" to Pair("Loan EMI", "ঋণ ইএমআই"),
        "fin_tax_vat" to Pair("VAT / Tax", "ভ্যাট ও কর"),
        "fin_profit_margin" to Pair("Profit & Margin", "লাভ ও মার্জিন"),
        "fin_interest" to Pair("Interest", "সুদ / মুনাফা"),
        "fin_sip_savings" to Pair("Savings (SIP)", "মাসিক সঞ্চয়"),
        "fin_unit_convert" to Pair("Lakh / Crore", "লাখ ও কোটি রূপান্তর"),
        "fin_split_bill" to Pair("Split Bill", "বিল ভাগাভাগি"),

        "principal_amount" to Pair("Principal Amount", "মূলধন বা মূল টাকা"),
        "interest_rate" to Pair("Annual Interest Rate (%)", "বার্ষিক সুদের হার (%)"),
        "tenure_months" to Pair("Tenure (Months)", "মেয়াদ (মাস)"),
        "tenure_years" to Pair("Tenure (Years)", "মেয়াদ (বছর)"),
        "monthly_emi" to Pair("Monthly EMI", "মাসিক কিস্তি (EMI)"),
        "total_interest" to Pair("Total Interest", "মোট সুদ"),
        "total_payment" to Pair("Total Payment", "মোট পরিশোধযোগ্য"),
        "calculate" to Pair("Calculate", "গণনা করুন"),

        // Tax
        "amount" to Pair("Amount", "টাকার পরিমাণ"),
        "tax_rate" to Pair("Tax / VAT Rate (%)", "ট্যাক্স / ভ্যাট হার (%)"),
        "tax_exclusive" to Pair("Tax Exclusive (Add Tax)", "কর বহির্ভূত (ট্যাক্স যোগ)"),
        "tax_inclusive" to Pair("Tax Inclusive (Extract Tax)", "কর অন্তর্ভুক্ত (ট্যাক্স বাদ)"),
        "tax_amount" to Pair("Tax Amount", "ট্যাক্স পরিমাণ"),
        "total_with_tax" to Pair("Total Amount", "সর্বমোট পরিমাণ"),
        "base_amount" to Pair("Net Base Amount", "মূল নেট পরিমাণ"),

        // Profit
        "cost_price" to Pair("Cost Price (CP)", "ক্রয়মূল্য"),
        "selling_price" to Pair("Selling Price (SP)", "বিক্রয়মূল্য"),
        "profit_amount" to Pair("Profit / Loss", "লাভ / ক্ষতি"),
        "profit_margin" to Pair("Profit Margin (%)", "প্রফিট মার্জিন (%)"),
        "markup_percent" to Pair("Markup (%)", "মার্কআপ (%)"),

        // Unit converter
        "amount_input" to Pair("Enter Amount", "পরিমাণ লিখুন"),
        "from_unit" to Pair("From Unit", "মূল একক"),
        "to_unit" to Pair("To Unit", "রূপান্তরিত একক"),
        "converted_value" to Pair("Converted Value", "রূপান্তরিত মান"),

        // Bill split
        "bill_subtotal" to Pair("Bill Subtotal", "মোট বিল"),
        "tip_percent" to Pair("Tip (%)", "টিপ (%)"),
        "num_people" to Pair("Number of People", "মানুষের সংখ্যা"),
        "each_person_pays" to Pair("Each Person Pays", "মাথাপিছু পরিশোধ"),

        // Currency
        "live_currency" to Pair("Live Currency Converter", "লাইভ মুদ্রা রূপান্তর"),
        "indicative_notice" to Pair("Indicative market rates. Bank and cash-exchange rates may vary.", "বাজারের নির্দেশক দর। ব্যাংক ও মানি এক্সচেঞ্জের দর ভিন্ন হতে পারে।"),
        "refresh_rates" to Pair("Refresh Rates", "দর রিফ্রেশ"),
        "search_currency" to Pair("Search currency or country...", "মুদ্রা বা দেশ খুঁজুন..."),
        "last_updated" to Pair("Last updated", "সর্বশেষ আপডেট"),
        "rate_offline" to Pair("Offline (Cached)", "অফলাইন (ক্যাশড দর)"),
        "rate_live" to Pair("Live Online Rate", "লাইভ অনলাইন দর"),

        // Formula Lab
        "formula_input_hint" to Pair("Enter formula (e.g. =SUM(100, 200, 300))", "ফর্মুলা লিখুন (যেমন: =SUM(100, 200, 300))"),
        "evaluate" to Pair("Evaluate", "হিসাব করুন"),
        "syntax_help" to Pair("Formula Reference", "ফর্মুলা নির্দেশিকা"),
        "worksheet_grid" to Pair("Mini Worksheet (A1:C10)", "মিনি ওয়ার্কশিট (A1:C10)"),
        "save_formula" to Pair("Save Formula", "ফর্মুলা সংরক্ষণ"),
        "custom_formulas" to Pair("Custom Formulas", "সংরক্ষিত ফর্মুলা"),

        // Onboarding
        "welcome_title" to Pair("Welcome to BlueNova Calculator", "ব্লুনোভা ক্যালকুলেটরে স্বাগতম"),
        "welcome_desc" to Pair("Your premium, all-in-one mathematical suite featuring high-precision calculations, Excel formula lab, financial tools, and live currency conversions.", "উচ্চ সূক্ষ্মতার গণনা, এক্সেল ফর্মুলা ল্যাব, আর্থিক টুলস এবং লাইভ মুদ্রা রূপান্তর সমৃদ্ধ একটি প্রিমিয়াম ক্যালকুলেটর।"),
        "feature_1" to Pair("Apple-inspired responsive keypad with glassmorphic styling.", "অ্যাপল-অনুপ্রাণিত গ্লাস মরফিজম আধুনিক কিপ্যাড।"),
        "feature_2" to Pair("Advanced Financial tools: Lakh/Crore formatting, Loan EMI, Tax, SIP, and Profit & Loss.", "লাখ/কোটি ফরম্যাট, ঋণ ইএমআই, ভ্যাট, এসআইপি এবং লাভ-ক্ষতি ক্যালকুলেটর।"),
        "feature_3" to Pair("Offline-first reliability with persistent local calculation history.", "ইন্টারনেট ছাড়াই সম্পূর্ণ অফলাইন সক্ষমতা এবং স্থানীয় হিস্ট্রি সেভ।"),
        "get_started" to Pair("Get Started", "শুরু করুন"),
        "skip" to Pair("Skip", "এড়িয়ে যান")
    )
}
