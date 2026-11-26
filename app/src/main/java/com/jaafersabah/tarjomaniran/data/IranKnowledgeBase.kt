package com.jaafersabah.tarjomaniran.data

import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.PhraseCategory
import com.jaafersabah.tarjomaniran.model.PhraseItem
import com.jaafersabah.tarjomaniran.model.TaarofTip
import com.jaafersabah.tarjomaniran.model.TaxiCard

object IranKnowledgeBase {

    private val FA_ONLY_REGEX = Regex("[پچژگکآی]")
    private val FA_STRONG_REGEX = Regex("[پچژگک]")
    private val AR_STRONG_REGEX = Regex("[ةىؤئإأك]")

    fun detectLang(text: String, current: Lang): Lang {
        val sample = text.trim()
        if (sample.isEmpty()) return current
        if (FA_STRONG_REGEX.containsMatchIn(sample) && !AR_STRONG_REGEX.containsMatchIn(sample)) {
            return Lang.FA
        }
        if (AR_STRONG_REGEX.containsMatchIn(sample) && !FA_STRONG_REGEX.containsMatchIn(sample)) {
            return Lang.AR
        }
        // Check common Persian words if ambiguous
        val lower = sample.lowercase()
        val faMarkers = listOf("چند", "کجاست", "می‌خوام", "میخوام", "ممنون", "ببخشید", "تومن", "تومان", "هست", "نیست", "دارید")
        if (faMarkers.any { lower.contains(it) }) return Lang.FA
        return current
    }

    /**
     * Bridges Iraqi colloquial expressions into clear Arabic understood accurately by Google Translate & ML Kit Offline,
     * while preserving sentence structure.
     */
    private val iraqiPhraseReplacements: List<Pair<Regex, String>> = listOf(
        Regex("\\bبلا زحمة عليك\\b") to "من فضلك",
        Regex("\\bبلا زحمة\\b") to "من فضلك",
        Regex("\\bما عليك أمر\\b") to "من فضلك",
        Regex("\\bفدوة الك\\b") to "رجاءً",
        Regex("\\bفدوة\\b") to "رجاءً",
        Regex("\\bبيش هذا\\b") to "بكم سعر هذا",
        Regex("\\bبيش هاي\\b") to "بكم سعر هذه",
        Regex("\\bبيش الساعة\\b") to "كم الساعة",
        Regex("\\bبيش توصلني\\b") to "بكم توصلني",
        Regex("\\bبيش الكيلو\\b") to "بكم سعر الكيلو",
        Regex("\\bبيش الليلة\\b") to "بكم سعر الليلة",
        Regex("\\bبيش\\b") to "بكم سعر",
        Regex("\\bشگد سعر\\b") to "كم سعر",
        Regex("\\bشكد سعر\\b") to "كم سعر",
        Regex("\\bشگد\\b") to "كم",
        Regex("\\bشكد\\b") to "كم",
        Regex("\\bشلونك\\b") to "كيف حالك",
        Regex("\\bشلونكم\\b") to "كيف حالكم",
        Regex("\\bشكو ماكو\\b") to "ما الأخبار",
        Regex("\\bوين صاير\\b") to "أين يقع",
        Regex("\\bوين صايرة\\b") to "أين تقع",
        Regex("\\bوين\\b") to "أين",
        Regex("\\bشوكت\\b") to "متى",
        Regex("\\bيمتة\\b") to "متى",
        Regex("\\bشنو هذا\\b") to "ما هذا",
        Regex("\\bشنو هاي\\b") to "ما هذه",
        Regex("\\bشنو\\b") to "ماذا",
        Regex("\\bمنو\\b") to "من",
        Regex("\\bليش\\b") to "لماذا",
        Regex("\\bاريد اروح\\b") to "أريد الذهاب",
        Regex("\\bأريد أروح\\b") to "أريد الذهاب",
        Regex("\\bرايد\\b") to "أريد",
        Regex("\\bاريد\\b") to "أريد",
        Regex("\\bماكو\\b") to "لا يوجد",
        Regex("\\bما عندي\\b") to "ليس لدي",
        Regex("\\bأكو\\b") to "هل يوجد",
        Regex("\\bاكو\\b") to "هل يوجد",
        Regex("\\bهسه\\b") to "الآن",
        Regex("\\bهسة\\b") to "الآن",
        Regex("\\bباچر\\b") to "غداً",
        Regex("\\bباجر\\b") to "غداً",
        Regex("\\bالبارحة\\b") to "أمس",
        Regex("\\bسيدا\\b") to "مباشرة إلى الأمام",
        Regex("\\bگبل\\b") to "مباشرة إلى الأمام",
        Regex("\\bالگراج\\b") to "محطة الحافلات",
        Regex("\\bالكراج\\b") to "محطة الحافلات",
        Regex("\\bريوگ\\b") to "فطور",
        Regex("\\bريوك\\b") to "فطور",
        Regex("\\bالريوك\\b") to "الفطور",
        Regex("\\bالريوگ\\b") to "الفطور",
        Regex("\\bتمن\\b") to "أرز",
        Regex("\\bماي حار\\b") to "ماء ساخن",
        Regex("\\bالماي الحار\\b") to "الماء الساخن",
        Regex("\\bماي بارد\\b") to "ماء بارد",
        Regex("\\bماي\\b") to "ماء",
        Regex("\\bچاي\\b") to "شاي",
        Regex("\\bجاي\\b") to "شاي",
        Regex("\\bخاشوگة\\b") to "ملعقة",
        Regex("\\bخاشوكة\\b") to "ملعقة",
        Regex("\\bچطل\\b") to "شوكة طعام",
        Regex("\\bسچينة\\b") to "سكين",
        Regex("\\bماعون\\b") to "صحن",
        Regex("\\bگلاص\\b") to "كوب",
        Regex("\\bكلاص\\b") to "كوب",
        Regex("\\bبطانية\\b") to "غطاء سرير",
        Regex("\\bجنطة\\b") to "حقيبة",
        Regex("\\bجنطتي\\b") to "حقيبتي",
        Regex("\\bجوازي\\b") to "جواز سفري",
        Regex("\\bفلوس\\b") to "نقود",
        Regex("\\bخردة\\b") to "فكة نقود صغيرة",
        Regex("\\bتحچي\\b") to "تتحدث",
        Regex("\\bتحجي\\b") to "تتحدث",
        Regex("\\bأحچي\\b") to "أتحدث",
        Regex("\\bاحچي\\b") to "تحدث",
        Regex("\\bعوفه\\b") to "اتركه",
        Regex("\\bخلي\\b") to "دع",
        Regex("\\bشوية شوية\\b") to "ببطء قليلاً",
        Regex("\\bعلى كيفك\\b") to "بهدوء وببطء",
        Regex("\\bنزّل شوية\\b") to "خفّض السعر قليلاً",
        Regex("\\bنزل شوية\\b") to "خفّض السعر قليلاً",
        Regex("\\bواي فاي\\b") to "واي فاي",
    )

    fun normalizeIraqiForMachineTranslation(text: String): String {
        var out = text.trim()
        for ((pattern, replacement) in iraqiPhraseReplacements) {
            out = pattern.replace(out, replacement)
        }
        return out
    }

    /**
     * Exact vocalized Iraqi-Arabic pronunciation dictionary for high-frequency Persian words.
     */
    private val persianPhoneticLexicon: Map<String, String> = mapOf(
        "سلام" to "سَلام",
        "علیکم" to "عَلَيكُم",
        "خیلی" to "خَيلي",
        "ممنون" to "مَمنون",
        "متشکرم" to "مُتِشَكِّرَم",
        "مرسی" to "مِرسي",
        "لطفاً" to "لُطفاً",
        "لطفا" to "لُطفاً",
        "بله" to "بَلِه",
        "آره" to "آرِه",
        "نه" to "نَه",
        "نخیر" to "نَخَير",
        "ببخشید" to "بِبَخشيد",
        "معذرت" to "مَعذِرَت",
        "خداحافظ" to "خُداحافِظ",
        "خدا" to "خُدا",
        "نگهدار" to "نِگَهدار",
        "فارسی" to "فارسي",
        "عربی" to "عَرَبي",
        "بلد" to "بَلَد",
        "نیستم" to "نيستَم",
        "بلدید" to "بَلَديد",
        "صحبت" to "صُحبَت",
        "کنید" to "كُنيد",
        "آهسته" to "آهِستِه",
        "آهسته‌تر" to "آهِستِه‌تَر",
        "سریع‌تر" to "سَريع‌تَر",
        "می‌خوام" to "ميخام",
        "میخوام" to "ميخام",
        "می‌خواهم" to "ميخاهَم",
        "برم" to "بِرَم",
        "بروم" to "بِرَوَم",
        "ببرید" to "بِبَريد",
        "کجاست" to "كُجاست",
        "کجا" to "كُجا",
        "اینجا" to "إينجا",
        "آنجا" to "آنجا",
        "همین‌جا" to "هَمين‌جا",
        "نگه" to "نِگَه",
        "دارید" to "داريد",
        "چقدر" to "چِقَدر",
        "چنده" to "چَندِه",
        "چند" to "چَند",
        "می‌گیرید" to "ميگيريد",
        "می‌شود" to "ميشَوَد",
        "می‌شه" to "ميشِه",
        "میشه" to "ميشِه",
        "تومن" to "تومَن",
        "تومان" to "تومان",
        "ریال" to "ريال",
        "دلار" to "دُلار",
        "دینار" to "دينار",
        "عراقی" to "عَراقي",
        "حرم" to "حَرَم",
        "هتل" to "هُتِل",
        "فرودگاه" to "فُرودگاه",
        "ایستگاه" to "إيستگاه",
        "مترو" to "مِترو",
        "ترمینال" to "تِرمينال",
        "راست" to "راست",
        "چپ" to "چَپ",
        "سمت" to "سَمتِ",
        "مستقیم" to "مُستَقيم",
        "اتاق" to "أُتاق",
        "رزرو" to "رِزِرو",
        "دارم" to "دارَم",
        "ندارم" to "نَدارَم",
        "شبی" to "شَبي",
        "رمز" to "رَمزِ",
        "وای‌فای" to "واي‌فاي",
        "آب" to "آب",
        "گرم" to "گَرم",
        "سرد" to "سَرد",
        "چای" to "چاي",
        "نان" to "نان",
        "برنج" to "بِرِنج",
        "گوشت" to "گوشت",
        "مرغ" to "مُرغ",
        "تند" to "تُند",
        "نباشه" to "نَباشِه",
        "حساب" to "حِساب",
        "تخفیف" to "تَخفيف",
        "بدید" to "بِديد",
        "گرونه" to "گِرونِه",
        "گران" to "گِران",
        "ارزان" to "أَرزان",
        "خوب" to "خوب",
        "عالی" to "عالي",
        "بفرمایید" to "بِفَرماييد",
        "خواهش" to "خاهِش",
        "می‌کنم" to "ميكُنَم",
        "قابلی" to "قابِلي",
        "نداره" to "نَدارِه",
        "خسته" to "خَستِه",
        "نباشید" to "نَباشيد",
        "دست" to "دَستِ",
        "شما" to "شُما",
        "درد" to "دَرد",
        "نکنه" to "نَكُنِه",
        "یک" to "يِك",
        "دو" to "دُو",
        "سه" to "سِه",
        "چهار" to "چَهار",
        "پنج" to "پَنج",
        "شش" to "شِش",
        "هفت" to "هَفت",
        "هشت" to "هَشت",
        "نه" to "نُه",
        "ده" to "دَه",
        "بیست" to "بيست",
        "سی" to "سي",
        "چهل" to "چِهِل",
        "پنجاه" to "پَنجاه",
        "صد" to "صَد",
        "هزار" to "هِزار",
        "میلیون" to "ميليون",
        "بیمارستان" to "بيمارِستان",
        "داروخانه" to "داروخانِه",
        "دکتر" to "دُكتُر",
        "اورژانس" to "أورجانس",
        "پلیس" to "پُليس",
        "پاسپورتم" to "پاسپورتَم",
        "گم" to "گُم",
        "شده" to "شُدِه",
        "کمکم" to "كُمَكَم",
        "صرافی" to "صَرّافي",
        "نزدیک‌ترین" to "نَزديك‌تَرين",
        "سرویس" to "سِرويس",
        "بهداشتی" to "بِهداشتي",
        "نماز" to "نَماز",
        "ورودی" to "وُرودي",
        "خانم‌ها" to "خانُم‌ها",
        "آقایان" to "آقايان",
        "امانات" to "أَمانات",
    )

    /**
     * Generates a crystal-clear Iraqi-Arabic phonetic pronunciation string for any Persian sentence!
     * Uses exact lexicon lookup first, and falls back to Google Romanization -> Arabic phonetic mapping or Persian script rules.
     */
    fun toArabicPronunciation(
        persianText: String,
        latinRomanization: String = "",
        checkPhrasebook: Boolean = true,
    ): String {
        val trimmed = persianText.trim()
        if (trimmed.isEmpty()) return ""

        // Check if entire phrase matches our phrasebook first (skipped during static initialization)
        if (checkPhrasebook) {
            phrasePronLookup[normalizeKey(trimmed)]?.let { return it }
        }

        val faWords = trimmed.split(Regex("\\s+"))
        val romWords = latinRomanization.trim()
            .takeIf { it.isNotEmpty() }
            ?.split(Regex("\\s+"))
            .orEmpty()

        val result = faWords.mapIndexed { idx, rawWord ->
            val clean = rawWord.trim('؟', '?', '!', '.', '،', ',', '؛', ':', '"', '«', '»', '(', ')')
            val suffixPunct = rawWord.takeLastWhile { it in "؟?!.،,؛:" }
            val lexHit = persianPhoneticLexicon[clean]
            val rendered = when {
                lexHit != null -> lexHit
                idx < romWords.size && romWords[idx].any { it.isLetter() } ->
                    romanWordToIraqiArabic(romWords[idx], clean)
                else -> persianScriptFallbackPhonetic(clean)
            }
            rendered + suffixPunct
        }
        return result.joinToString(" ")
    }

    private fun romanWordToIraqiArabic(romRaw: String, originalFa: String): String {
        // If originalFa already has clear Arabic loanword spelling (حرم، سلام، حساب), keep pharyngeal letters accurate
        val rom = romRaw.lowercase().trim('?', '!', '.', ',')
        if (rom.isEmpty()) return persianScriptFallbackPhonetic(originalFa)

        val sb = StringBuilder()
        var i = 0
        while (i < rom.length) {
            val rem = rom.substring(i)
            when {
                rem.startsWith("kh") -> { sb.append("خ"); i += 2 }
                rem.startsWith("sh") -> { sb.append("ش"); i += 2 }
                rem.startsWith("ch") -> { sb.append("چ"); i += 2 }
                rem.startsWith("zh") -> { sb.append("ژ"); i += 2 }
                rem.startsWith("gh") -> {
                    sb.append(if ('ق' in originalFa) "ق" else "غ")
                    i += 2
                }
                rem.startsWith("oo") || rem.startsWith("ou") -> { sb.append("و"); i += 2 }
                rem.startsWith("ee") -> { sb.append("ي"); i += 2 }
                rem.startsWith("aa") -> { sb.append("ا"); i += 2 }
                else -> {
                    when (val c = rom[i]) {
                        'a', 'ā' -> if (i == 0) sb.append("أَ") else sb.append("َ")
                        'e', 'é' -> if (i == 0) sb.append("إِ") else if (i == rom.lastIndex) sb.append("ِه") else sb.append("ِ")
                        'o', 'ō' -> if (i == 0) sb.append("أُ") else sb.append("ُ")
                        'i', 'ī' -> if (i == 0) sb.append("إي") else sb.append("ي")
                        'u', 'ū' -> if (i == 0) sb.append("أو") else sb.append("و")
                        'b' -> sb.append("ب")
                        'p' -> sb.append("پ")
                        't' -> sb.append(if ('ط' in originalFa) "ط" else "ت")
                        's' -> sb.append(if ('ص' in originalFa) "ص" else "س")
                        'j' -> sb.append("ج")
                        'h' -> sb.append(if ('ح' in originalFa) "ح" else "ه")
                        'd' -> sb.append(if ('ض' in originalFa) "ض" else "د")
                        'r' -> sb.append("ر")
                        'z' -> sb.append(
                            when {
                                'ظ' in originalFa -> "ظ"
                                'ذ' in originalFa -> "ذ"
                                'ض' in originalFa -> "ض"
                                else -> "ز"
                            }
                        )
                        'f' -> sb.append("ف")
                        'q' -> sb.append("ق")
                        'k' -> sb.append("ك")
                        'g' -> sb.append("گ")
                        'l' -> sb.append("ل")
                        'm' -> sb.append("م")
                        'n' -> sb.append("ن")
                        'v', 'w' -> sb.append("و")
                        'y' -> sb.append("ي")
                        '\'', '`' -> if ('ع' in originalFa) sb.append("ع") else sb.append("ء")
                        else -> sb.append(c)
                    }
                    i += 1
                }
            }
        }
        return sb.toString()
    }

    private fun persianScriptFallbackPhonetic(faWord: String): String {
        return faWord
            .replace("خوا", "خا")
            .replace("می‌", "مي")
            .replace("نمی‌", "نِمي")
            .replace('ی', 'ي')
            .replace('ک', 'ك')
            .replace("\u200C", "‌")
    }

    /**
     * Built-in Iranian Ta'arof (التعارف والمجاملات الإيرانية) Live Detector!
     * Detects polite expressions in either source or translated Persian text and explains the REAL meaning in Iraqi Arabic.
     */
    val TAAROF_LIST: List<TaarofTip> = listOf(
        TaarofTip(
            phraseFa = "قابلی نداره",
            literalMeaning = "ليس له قيمة / بلا مقابل",
            realIraqiMeaning = "انتبه! معناها بالعراقي «ما يغلى عليك / واصل»، وهي مجاملة إيرانية (تعارف) من سائق التكسي أو البائع ولا تعني أبداً أنها مجاناً! لازم تشكره وتدفع المبلغ.",
            mustPayWarning = true,
            suggestedReplyFa = "خواهش می‌کنم، لطف دارید، بفرمایید چقدر می‌شه؟",
            suggestedReplyPron = "خاهِش ميكُنَم، لُطف داريد، بِفَرماييد چِقَدر ميشِه؟",
            suggestedReplyMeaning = "تسلم كلك ذوق، تفضل شگد يصير الحساب؟",
        ),
        TaarofTip(
            phraseFa = "مهمان ما باشید",
            literalMeaning = "كن ضيفنا",
            realIraqiMeaning = "مجاملة «تفضل حسابك علينا / ضيفنا» — إذا قالها بائع أو سائق تكسي فهي مجاملة لطيفة ويجب الإصرار على الدفع بلطف.",
            mustPayWarning = true,
            suggestedReplyFa = "خیلی ممنون، صاحب اختیارید، بفرمایید",
            suggestedReplyPron = "خَيلي مَمنون، صاحِب إِختياريد، بِفَرماييد",
            suggestedReplyMeaning = "مشكور جداً، كلك كرم، تفضل الحساب",
        ),
        TaarofTip(
            phraseFa = "دست شما درد نکنه",
            literalMeaning = "لا آلمت يدك",
            realIraqiMeaning = "تساوي تماماً بالعراقي «عاشت إيدك / ما قصرت» وتُقال للشكر على أي خدمة أو طعام أو مساعدة.",
            mustPayWarning = false,
            suggestedReplyFa = "خواهش می‌کنم، نوش جان / سلامت باشید",
            suggestedReplyPron = "خاهِش ميكُنَم، سَلامَت باشيد",
            suggestedReplyMeaning = "تدلّل / الله يسلمك",
        ),
        TaarofTip(
            phraseFa = "دستت درد نکنه",
            literalMeaning = "لا آلمت يدك (ودّية)",
            realIraqiMeaning = "معناها بالعراقي «عاشت إيدك» بصيغة ودّية يومية.",
            mustPayWarning = false,
            suggestedReplyFa = "قربونت، سلامت باشی",
            suggestedReplyPron = "قُربونِت، سَلامَت باشي",
            suggestedReplyMeaning = "فدوة إلك، الله يسلمك",
        ),
        TaarofTip(
            phraseFa = "خسته نباشید",
            literalMeaning = "لا تكن متعباً",
            realIraqiMeaning = "أشهر تحية في إيران! معناها بالعراقي «الله يساعدك / قوّاك الله» وتقال للسائق، الشرطي، البائع، وموظف الفندق عند بدء الكلام أو الشكر.",
            mustPayWarning = false,
            suggestedReplyFa = "سلامت باشید، خیلی ممنون",
            suggestedReplyPron = "سَلامَت باشيد، خَيلي مَمنون",
            suggestedReplyMeaning = "الله يسلمك، شكراً جزيلاً",
        ),
        TaarofTip(
            phraseFa = "قربان شما",
            literalMeaning = "فداءٌ لك",
            realIraqiMeaning = "تساوي تماماً بالعراقي «فدوة إلك / خادمك» وتُقال للاحترام والودّ عند الشكر أو التوديع.",
            mustPayWarning = false,
            suggestedReplyFa = "لطف دارید، زنده باشید",
            suggestedReplyPron = "لُطف داريد، زِندِه باشيد",
            suggestedReplyMeaning = "كلك لطف، تطول بعمرك",
        ),
        TaarofTip(
            phraseFa = "بفرمایید",
            literalMeaning = "تفضّل",
            realIraqiMeaning = "الكلمة الجوكر في إيران! تعني «تفضّل ادخل / تفضّل اقعد / تفضّل خذ / تفضّل احچي» حسب الموقف.",
            mustPayWarning = false,
            suggestedReplyFa = "خیلی ممنون، ببخشید",
            suggestedReplyPron = "خَيلي مَمنون، بِبَخشيد",
            suggestedReplyMeaning = "شكراً جزيلاً، تسلم",
        ),
        TaarofTip(
            phraseFa = "نوش جان",
            literalMeaning = "هنيئاً لروحك",
            realIraqiMeaning = "تساوي بالعراقي «ألف عافية / بالعافية» وتقال عند تقديم الأكل أو الشاي.",
            mustPayWarning = false,
            suggestedReplyFa = "ممنون، دست شما درد نکنه",
            suggestedReplyPron = "مَمنون، دَستِ شُما دَرد نَكُنِه",
            suggestedReplyMeaning = "شكراً، عاشت إيدك",
        ),
        TaarofTip(
            phraseFa = "التماس دعا",
            literalMeaning = "نسألكم الدعاء",
            realIraqiMeaning = "تقال بكثرة للزوار في مشهد وقم عند الذهاب للحرم ومعناها «نسألكم الدعاء / ادعولنا عند الإمام».",
            mustPayWarning = false,
            suggestedReplyFa = "محتاجیم به دعا، زیارت قبول",
            suggestedReplyPron = "مُحتاجيم بِه دُعا، زيارَت قَبول",
            suggestedReplyMeaning = "إحنا المحتاجين لدعائكم، تقبل الله الزيارة",
        ),
        TaarofTip(
            phraseFa = "زیارت قبول",
            literalMeaning = "زيارة مقبولة",
            realIraqiMeaning = "تقال للزائر بعد الخروج من الحرم ومعناها «تقبّل الله زيارتكم».",
            mustPayWarning = false,
            suggestedReplyFa = "قبول حق باشه، حاجت روا باشید",
            suggestedReplyPron = "قَبولِ حَق باشِه، حاجَت رَوا باشيد",
            suggestedReplyMeaning = "يتقبل الحق منا ومنكم، مقضية حوائجكم",
        ),
        TaarofTip(
            phraseFa = "روی چشم",
            literalMeaning = "على عيني",
            realIraqiMeaning = "مثل العراقي تماماً «على عيني / تدلّل» للموافقة بكل سرور.",
            mustPayWarning = false,
            suggestedReplyFa = "چشمتون بی‌بلا، ممنون",
            suggestedReplyPron = "چِشمِتون بي‌بَلا، مَمنون",
            suggestedReplyMeaning = "تسلم عيونك، مشكور",
        ),
        TaarofTip(
            phraseFa = "شرمنده",
            literalMeaning = "خجلان منك",
            realIraqiMeaning = "تستخدم للاعتذار اللطيف بمعنى «اعذرنا عالقصور / خجلانين منك».",
            mustPayWarning = false,
            suggestedReplyFa = "دشمنتون شرمنده، خواهش می‌کنم",
            suggestedReplyPron = "دُشمَنِتون شَرمَندِه، خاهِش ميكُنَم",
            suggestedReplyMeaning = "عدوك الخجلان (رد إيراني شهير جداً ومحبوب)، ولا يهمك!",
        ),
    )

    private val taarofAliases: List<Pair<List<String>, TaarofTip>> = listOf(
        listOf("قابلی نداره", "قابل نداره", "قابلی ندارد", "قابل شما رو نداره") to TAAROF_LIST[0],
        listOf("مهمان ما باشید", "مهمون ما باش", "مهمان من باشید") to TAAROF_LIST[1],
        listOf("دست شما درد نکنه", "دستتون درد نکنه") to TAAROF_LIST[2],
        listOf("دستت درد نکنه") to TAAROF_LIST[3],
        listOf("خسته نباشید", "خسته نباشی") to TAAROF_LIST[4],
        listOf("قربان شما", "قربونت", "قربانت") to TAAROF_LIST[5],
        listOf("بفرمایید", "بفرما") to TAAROF_LIST[6],
        listOf("نوش جان", "نوش جون") to TAAROF_LIST[7],
        listOf("التماس دعا") to TAAROF_LIST[8],
        listOf("زیارت قبول") to TAAROF_LIST[9],
        listOf("روی چشم", "به روی چشم", "چشم") to TAAROF_LIST[10],
        listOf("شرمنده", "شرمنده‌ام") to TAAROF_LIST[11],
    )

    fun detectTaarof(vararg texts: String): TaarofTip? {
        val combined = texts.joinToString(" ") { it.replace("\u200C", " ").lowercase() }
        for ((triggers, tip) in taarofAliases) {
            if (triggers.any { t ->
                    val normalizedTrigger = t.replace("\u200C", " ")
                    if (normalizedTrigger == "چشم") {
                        Regex("(^|\\s)چشم($|\\s|[.!؟،])").containsMatchIn(combined)
                    } else {
                        combined.contains(normalizedTrigger)
                    }
                }
            ) {
                return tip
            }
        }
        return null
    }

    val PHRASE_CATEGORIES: List<PhraseCategory> = listOf(
        PhraseCategory(
            id = "basics",
            title = "أساسيات يومية",
            emoji = "👋",
            items = listOf(
                PhraseItem("السلام عليكم / الله يساعدك", "سلام، خسته نباشید", "سَلام، خَستِه نَباشيد", "أجمل تحية تبدأ بيها ويه أي إيراني"),
                PhraseItem("شكراً جزيلاً، عاشت إيدك", "خیلی ممنون، دست شما درد نکنه", "خَيلي مَمنون، دَستِ شُما دَرد نَكُنِه"),
                PhraseItem("بلا زحمة / من فضلك", "لطفاً / بی‌زحمت", "لُطفاً / بي‌زَحمَت"),
                PhraseItem("عفواً، المعذرة", "ببخشید", "بِبَخشيد", "للنداء على شخص أو الاستئذان"),
                PhraseItem("نعم / إي", "بله", "بَلِه"),
                PhraseItem("لا", "نه، ممنون", "نَه، مَمنون"),
                PhraseItem("ما أعرف فارسي، أنا عراقي", "من اهل عراقم، فارسی زیاد بلد نیستم", "مَن أَهلِ عَراقَم، فارسي زِياد بَلَد نيستَم"),
                PhraseItem("تحچي عربي؟", "عربی بلدید؟", "عَرَبي بَلَديد؟"),
                PhraseItem("على كيفك احچي شوية شوية", "لطفاً یه کم آهسته‌تر صحبت کنید", "لُطفاً يِه كَم آهِستِه‌تَر صُحبَت كُنيد"),
                PhraseItem("ممكن تكتبها إلي بالموبايل؟", "میشه اینجا برام بنویسید؟", "ميشِه إينجا بَرام بِنِويسيد؟"),
                PhraseItem("مع السلامة / في أمان الله", "خداحافظ، روز خوش", "خُداحافِظ، روز خُوش"),
            ),
        ),
        PhraseCategory(
            id = "taxi",
            title = "تكسي ومواصلات",
            emoji = "🚕",
            items = listOf(
                PhraseItem("أريد أروح لهذا العنوان بلا زحمة", "بی‌زحمت می‌خوام برم به این آدرس", "بي‌زَحمَت ميخام بِرَم بِه إين آدرِس"),
                PhraseItem("بيش توصلني للحرم؟", "دربست تا حرم چقدر می‌گیرید؟", "دَربَست تا حَرَم چِقَدر ميگيريد؟", "كلمة «دربست» تعني تكسي خاص إلك وحدك"),
                PhraseItem("بالتومان لو بالريال؟", "به تومن میگید یا ریال؟", "بِه تومَن ميگيد يا ريال؟"),
                PhraseItem("اوگف هنا بلا زحمة", "لطفاً همین‌جا نگه دارید", "لُطفاً هَمين‌جا نِگَه داريد"),
                PhraseItem("اطلع گبل (سيدا)", "مستقیم برید", "مُستَقيم بِريد"),
                PhraseItem("لوف عاليمين / عاليسار", "بپیچید سمت راست / سمت چپ", "بِپيچيد سَمتِ راست / سَمتِ چَپ"),
                PhraseItem("انتظرني عشر دقايق وارجعني", "ده دقیقه صبر کنید برمی‌گردم", "دَه دَقيقِه صَبر كُنيد بَرمي‌گَردَم"),
                PhraseItem("أريد أروح للمطار", "می‌خوام برم فرودگاه", "ميخام بِرَم فُرودگاه"),
                PhraseItem("وين محطة القطار / المترو؟", "ایستگاه قطار / مترو کجاست؟", "إيستگاهِ قَطار / مِترو كُجاست؟"),
                PhraseItem("ممكن تطلبلنا اسناب (Snapp)؟", "میشه برامون اسنپ بگیرید؟", "ميشِه بَرامون إِسنَپ بِگيريد؟", "تطبيق اسناب أرخص بهواية من التكسي العادي"),
            ),
        ),
        PhraseCategory(
            id = "hotel",
            title = "فندق وسكن",
            emoji = "🏨",
            items = listOf(
                PhraseItem("عندي حجز باسمي", "به اسم من رزرو داریم", "بِه إِسمِ مَن رِزِرو داريم"),
                PhraseItem("أريد غرفة نظيفة لشخصين", "یه اتاق تمیز دو تخته می‌خوام", "يِه أُتاقِ تَميز دُو تَختِه ميخام"),
                PhraseItem("بيش الليلة مع الريوگ؟", "شبی چنده با صبحانه؟", "شَبي چَندِه با صُبحانِه؟"),
                PhraseItem("ممكن أشوف الغرفة أول؟", "میشه اول اتاق رو ببینم؟", "ميشِه أَوَّل أُتاق رو بِبينَم؟"),
                PhraseItem("شنو رمز الواي فاي؟", "رمز وای‌فای چنده؟", "رَمزِ واي‌فاي چَندِه؟"),
                PhraseItem("الريوگ من بيش لبيش؟", "صبحانه از ساعت چند تا چنده؟", "صُبحانِه أَز ساعَتِ چَند تا چَندِه؟"),
                PhraseItem("الماي الحار / السبلت ما يشتغل", "آب گرم / کولر کار نمی‌کنه", "آبِ گَرم / كولِر كار نِمي‌كُنِه"),
                PhraseItem("نحتاج بطانية ومخدة إضافية", "یه پتو و بالش اضافه می‌خوایم", "يِه پَتو وَ بالِش إِضافِه ميخايم"),
                PhraseItem("ممكن بطاقة عنوان الفندق؟", "کارت آدرس هتل رو می‌دید لطفاً؟", "كارتِ آدرِسِ هُتِل رو ميديد لُطفاً؟", "خذ كارت الفندق دائماً للتكسي!"),
                PhraseItem("باچر الصبح نسلّم الغرفة", "فردا صبح اتاق رو تحویل می‌دیم", "فَردا صُبح أُتاق رو تَحويل ميديم"),
            ),
        ),
        PhraseCategory(
            id = "market",
            title = "سوق ومطعم",
            emoji = "🍽️",
            items = listOf(
                PhraseItem("بيش هذا؟", "ببخشید، این چنده؟", "بِبَخشيد، إين چَندِه؟"),
                PhraseItem("غالي شوية، سويلنا تخفيض", "یه کم گرونه، به ما تخفیف بدید", "يِه كَم گِرونِه، بِه ما تَخفيف بِديد"),
                PhraseItem("نهايته بيش؟ آخر سعر؟", "آخرش چند حساب می‌کنید؟", "آخَرِش چَند حِساب ميكُنيد؟"),
                PhraseItem("أريد چلو كباب كوبيده مع تمن", "چلو کباب کوبیده می‌خوام", "چِلو كَباب كوبيدِه ميخام", "چلو = تمن أبيض بالزعفران"),
                PhraseItem("بدون فلفل حار رجاءً", "لطفاً تند نباشه", "لُطفاً تُند نَباشِه"),
                PhraseItem("جيبلي ماي بارد وچاي", "آب خنک و چای بیارید لطفاً", "آبِ خُنَك وَ چاي بِياريد لُطفاً"),
                PhraseItem("الحساب بلا زحمة", "بی‌زحمت صورت‌حساب رو بیارید", "بي‌زَحمَت صورَت‌حِساب رو بِياريد"),
                PhraseItem("تقبلون كارت إيراني لو نقد؟", "کارت بانکی قبول می‌کنید یا نقدی؟", "كارتِ بانكي قَبول ميكُنيد يا نَقدي؟"),
                PhraseItem("أريد زعفران أصلي درجة أولى", "زعفران سرگل اصل درجه یک می‌خوام", "زَعفَرانِ سَرگُل أَصل دَرَجِه يِك ميخام"),
                PhraseItem("عاشت إيدك الأكل كلش طيب", "دستتون درد نکنه، غذا خیلی خوشمزه بود", "دَستِتون دَرد نَكُنِه، غَذا خَيلي خُوشمَزِه بود"),
            ),
        ),
        PhraseCategory(
            id = "money",
            title = "صرافة وتومان",
            emoji = "💵",
            items = listOf(
                PhraseItem("وين أقرب صرافة؟", "نزدیک‌ترین صرافی کجاست؟", "نَزديك‌تَرين صَرّافي كُجاست؟"),
                PhraseItem("بيش تصرف الـ 100 دولار اليوم؟", "صد دلار امروز چند برمی‌دارید؟", "صَد دُلار إِمروز چَند بَرمي‌داريد؟"),
                PhraseItem("تصرفون دينار عراقي؟", "دینار عراقی هم تبدیل می‌کنید؟", "دينارِ عَراقي هَم تَبديل ميكُنيد؟"),
                PhraseItem("أريد أسوي كارت مصرفي إيراني للسائح", "می‌خوام توریست کارت بانکی بگیرم", "ميخام توريست كارتِ بانكي بِگيرَم"),
                PhraseItem("يعني كم صفر أحط بجهاز الدفع؟", "روی دستگاه کارت‌خوان چند تا صفر بزنم؟", "رويِ دَستگاهِ كارت‌خان چَند تا صِفر بِزَنَم؟", "جهاز الدفع POS دائماً بالريال = التومان × 10 (زيد صفر واحد!)"),
                PhraseItem("مية ألف تومان (مليون ريال)", "صد هزار تومن (یک میلیون ریال)", "صَد هِزار تومَن"),
                PhraseItem("خمسمية ألف تومان", "پانصد هزار تومن", "پانصَد هِزار تومَن"),
                PhraseItem("مليون تومان (عشرة مليون ريال)", "یک میلیون تومن", "يِك ميليون تومَن", "بالشارع أحياناً يختصروها ويگولون «یک همت» أو «یه تومن»!"),
            ),
        ),
        PhraseCategory(
            id = "ziyarat",
            title = "زيارة ومراقد",
            emoji = "🕌",
            items = listOf(
                PhraseItem("وين باب دخول الحرم؟", "ورودی حرم از کدوم طرفه؟", "وُروديِ حَرَم أَز كُدوم طَرَفِه؟"),
                PhraseItem("وين تفتيش ودخول النساء؟", "ورودی خانم‌ها کجاست؟", "وُروديِ خانُم‌ها كُجاست؟"),
                PhraseItem("وين أمانات الموبايلات والجنط؟", "تحویل امانات و گوشی کجاست؟", "تَحويلِ أَمانات وَ گوشي كُجاست؟"),
                PhraseItem("وين صحن الغدير / صحن الجمهورية؟", "صحن غدیر / صحن جمهوری کجاست؟", "صَحنِ غَدير / صَحنِ جُمهوري كُجاست؟"),
                PhraseItem("وين مضيف الإمام الرضا (ع)؟", "مهمانسرای حضرت کجاست؟", "مِهمانسَرايِ حَضرَت كُجاست؟"),
                PhraseItem("وين الوضوء والصحيات؟", "وضوخانه و سرویس بهداشتی کجاست؟", "وُضوخانِه وَ سِرويسِ بِهداشتي كُجاست؟"),
                PhraseItem("تقبل الله الزيارة، نسألكم الدعاء", "زیارت قبول، التماس دعا", "زيارَت قَبول، إِلتِماسِ دُعا"),
            ),
        ),
        PhraseCategory(
            id = "taarof_cat",
            title = "مجاملات إيرانية",
            emoji = "✨",
            items = TAAROF_LIST.map {
                PhraseItem(
                    ar = "${it.realIraqiMeaning.substringBefore('—').substringBefore('.')} (${it.literalMeaning})",
                    fa = it.phraseFa,
                    pronAr = toArabicPronunciation(it.phraseFa, checkPhrasebook = false),
                    note = "الرد الإيراني المناسب: ${it.suggestedReplyFa} (${it.suggestedReplyPron})",
                )
            },
        ),
        PhraseCategory(
            id = "emergency",
            title = "صيدلية وطوارئ",
            emoji = "🚑",
            items = listOf(
                PhraseItem("ساعدني رجاءً، أمر طارئ", "لطفاً کمکم کنید، اورژانسیه", "لُطفاً كُمَكَم كُنيد، أورجانسيِه"),
                PhraseItem("وين أقرب صيدلية / مستشفى؟", "نزدیک‌ترین داروخانه / بیمارستان کجاست؟", "نَزديك‌تَرين داروخانِه / بيمارِستان كُجاست؟"),
                PhraseItem("أريد دواء للصداع / للمعدة / للنشلة", "قرص سردرد / معده / سرماخوردگی می‌خوام", "قُرصِ سَردَرد / مِعدِه / سَرماخُوردِگي ميخام"),
                PhraseItem("عندي ضغط وسكر", "فشار خون و دیابت دارم", "فِشارِ خون وَ دِيابِت دارَم"),
                PhraseItem("عندي حساسية من البنسلين", "به پنی‌سیلین حساسیت دارم", "بِه پِني‌سيلين حَسّاسيَّت دارَم"),
                PhraseItem("ضيّعت جواز سفري / محفظتي", "پاسپورتم / کیف پولم گم شده", "پاسپورتَم / كيفِ پولَم گُم شُدِه"),
                PhraseItem("ممكن أتصل من موبايلك؟ انگطع خطي", "میشه با گوشیتون یه تماس بگیرم؟ خطم قطع شده", "ميشِه با گوشيتون يِه تَماس بِگيرَم؟"),
                PhraseItem("أريد شريحة إيرانسيل / همراه أول بالنت", "سیم‌کارت ایرانسل یا همراه اول با بسته اینترنت می‌خوام", "سيم‌كارتِ إيرانْسِل يا هَمراهِ أَوَّل با بَستِه إينتِرنِت ميخام"),
            ),
        ),
    )

    val QUICK_CHIPS: List<String> = listOf(
        "بيش هذا بلا زحمة؟",
        "بيش توصلني للحرم؟",
        "وقف هنا بلا زحمة",
        "بالتومان لو بالريال؟",
        "وين أقرب صرافة؟",
        "الحساب بلا زحمة",
        "شنو رمز الواي فاي؟",
        "على كيفك احچي شوية شوية",
    )

    val DEFAULT_TAXI_CARDS: List<TaxiCard> = listOf(
        TaxiCard(
            id = "my_hotel",
            city = "فندقي",
            titleAr = "فندقي / مكان سكني الحالي",
            addressFa = "لطفاً من را به این هتل / آدرس ببرید (اضغط تعديل لكتابة اسم فندقك)",
            pronAr = "لُطفاً مَن را بِه إين هُتِل بِبَريد",
            phoneOrRoom = "",
            isCustomHotel = true,
        ),
        TaxiCard(
            id = "mashhad_haram",
            city = "مشهد",
            titleAr = "حرم الإمام الرضا (ع) — باب الجواد",
            addressFa = "مشهد، حرم مطهر امام رضا (ع)، ورودی باب‌الجواد",
            pronAr = "مَشهَد، حَرَمِ إِمام رِضا، وُروديِ بابُ الجَواد",
        ),
        TaxiCard(
            id = "mashhad_bazaar",
            city = "مشهد",
            titleAr = "بازار رضا (سوق الهدايا والزعفران)",
            addressFa = "مشهد، میدان بیت‌المقدس (فلکه آب)، بازار رضا",
            pronAr = "فَلَكِه آب، بازارِ رِضا",
        ),
        TaxiCard(
            id = "mashhad_torghabeh",
            city = "مشهد",
            titleAr = "منتزه ومطاعم طرقبه وشانديز",
            addressFa = "مشهد، منطقه گردشگری طرقبه / شاندیز",
            pronAr = "مَنطَقِه طُرغَبِه / شانديز",
        ),
        TaxiCard(
            id = "mashhad_airport",
            city = "مشهد",
            titleAr = "مطار مشهد الدولي (الرحلات الخارجية)",
            addressFa = "فرودگاه بین‌المللی شهید هاشمی‌نژاد مشهد — پروازهای خارجی",
            pronAr = "فُرودگاهِ بَينُلمِلَلي مَشهَد — پَروازهايِ خارِجي",
        ),
        TaxiCard(
            id = "qom_haram",
            city = "قم",
            titleAr = "حرم السيدة فاطمة المعصومة (ع)",
            addressFa = "قم، حرم مطهر حضرت فاطمه معصومه (س)",
            pronAr = "قُم، حَرَمِ حَضرَتِ مَعصومِه",
        ),
        TaxiCard(
            id = "qom_jamkaran",
            city = "قم",
            titleAr = "مسجد جمكران المقدس",
            addressFa = "قم، مسجد مقدس جمکران",
            pronAr = "مَسجِدِ مُقَدَّسِ جَمكَران",
        ),
        TaxiCard(
            id = "tehran_ika",
            city = "طهران",
            titleAr = "مطار الإمام الخميني الدولي (طهران)",
            addressFa = "تهران، فرودگاه بین‌المللی امام خمینی — ترمینال ۱",
            pronAr = "فُرودگاهِ إِمام خُمَيني — تِرمينال يِك",
        ),
        TaxiCard(
            id = "tehran_bazaar",
            city = "طهران",
            titleAr = "بازار طهران الكبير (بازار بزرگ)",
            addressFa = "تهران، خیابان پانزده خرداد، بازار بزرگ تهران",
            pronAr = "خيابانِ پانزدَه خُرداد، بازارِ بُزُرگِ تِهران",
        ),
        TaxiCard(
            id = "borders_iraq",
            city = "الحدود",
            titleAr = "منفذ شلامجة / مهران الحدودي للعراق",
            addressFa = "پایانه مرزی شلمچه / مهران (مرز عراق)",
            pronAr = "پايانِه مَرزيِ شَلَمچِه / مِهران",
        ),
    )

    private fun normalizeKey(s: String): String =
        s.replace(Regex("[ً-ْـ؟?!.,،؛:]"), "")
            .replace(Regex("[أإآ]"), "ا")
            .replace(Regex("[ىی]"), "ي")
            .replace('ة', 'ه')
            .replace('ک', 'ك')
            .replace("\u200C", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .lowercase()

    private val exactArToPhrase: Map<String, PhraseItem> by lazy {
        buildMap {
            for (cat in PHRASE_CATEGORIES) {
                for (item in cat.items) put(normalizeKey(item.ar), item)
            }
        }
    }

    private val exactFaToPhrase: Map<String, PhraseItem> by lazy {
        buildMap {
            for (cat in PHRASE_CATEGORIES) {
                for (item in cat.items) put(normalizeKey(item.fa), item)
            }
        }
    }

    private val phrasePronLookup: Map<String, String> by lazy {
        buildMap {
            for (cat in PHRASE_CATEGORIES) {
                for (item in cat.items) put(normalizeKey(item.fa), item.pronAr)
            }
        }
    }

    fun lookupExactPhrase(text: String, from: Lang): PhraseItem? {
        val key = normalizeKey(text)
        return if (from == Lang.AR) exactArToPhrase[key] else exactFaToPhrase[key]
    }
}
