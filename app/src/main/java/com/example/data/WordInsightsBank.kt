package com.example.data

import java.util.Calendar
import java.util.Locale

/**
 * Provides Azerbaijani-specific game content:
 * - Educational word info (origin, synonym, sample sentence)
 * - Synonym / Antonym questions
 * - Public-domain classical poet completions (Nizami, Füzuli, Nəsimi, Vaqif)
 * - Regional & dialect words (Bakı, Şəki, Gəncə, Naxçıvan, Qarabağ)
 * - Seasonal festivals (Novruz, 28 May, Qarabağ Zəfəri, Yeni il)
 * - Weekly Special Letter Challenges (Ə, Ğ, Ş, Ç, Ü, Ö, İ)
 * - Daily 5-letter Wordle pool & evaluator
 * - Collectible Badges
 */
object WordInsightsBank {

    val BADGES: List<BadgeDefinition> = listOf(
        BadgeDefinition("mugham_master", "Muğam Bilicisi", "3-cü bölümü tam tamamla"),
        BadgeDefinition("proverb_master", "Atalar Sözü Ustası", "Ümumilikdə 30 söz tap"),
        BadgeDefinition("hundred_words", "100 Düzgün Cavab", "100 sözü düzgün həll et"),
        BadgeDefinition("seven_day_streak", "7 Günlük Seriya", "Ardıcıl 7 gün oyuna daxil ol"),
        BadgeDefinition("daily_word_winner", "Gündəlik Söz Ustası", "Gündəlik Söz tapmacasını həll et"),
        BadgeDefinition("speed_champion", "Sürət Çempionu", "Zaman rejimində 60 saniyədən tez etap bitir"),
        BadgeDefinition("homeland_traveler", "Vətən Səyyahı", "Azərbaycan xəritəsində 10 bölümü tamamla"),
        BadgeDefinition("people_author", "Xalq Yazarı", "İcma üçün yeni sual təklif et")
    )

    val SPECIAL_LETTERS: List<Char> = listOf('Ə', 'Ğ', 'Ş', 'Ç', 'Ü', 'Ö', 'İ')

    private val dictionaryInfos: Map<String, String> = mapOf(
        "VƏTƏN" to "Mənşəyi ərəb mənşəli olub 'doğma yurd' deməkdir. Sinonimi: yurd, diyar.",
        "GÜNƏŞ" to "Türk mənşəli sözdür; 'gün' kökündən yaranıb. Cümlə: 'Səhər Günəş Xəzərin üzərindən doğdu.'",
        "XƏZƏR" to "Qədim Xəzər tayfalarının adından gəlir. Dünyanın ən böyük qapalı su hövzəsidir.",
        "MUĞAM" to "Şərq və Azərbaycan klassik musiqi irsinin zirvəsidir; UNESCO siyahısına daxildir.",
        "ŞƏBƏKƏ" to "Mismarsız və yapışqansız taxta-şüşə sənətidir; Şəki Xan Sarayının incisi sayılır.",
        "SƏMƏNİ" to "Novruzda bolluq və dirçəliş rəmzi kimi göyərdilən buğda cücərtisidir.",
        "BAYRAQ" to "Qədim türk 'batraq' sözündəndir; dövlət rəmzi və istiqlal nişanəsidir.",
        "ZƏFƏR" to "Qələbə, müvəffəqiyyət deməkdir. Sinonimi: qalibiyyət, qələbə.",
        "XALÇA" to "Azərbaycan dekorativ sənətinin şah əsəridir; ilmələrlə naxışlanır.",
        "KAMANÇA" to "Dörd simli zərif yaylı milli musiqi alətidir; səsi muğamın ruhunu daşıyır.",
        "QAVAL" to "Xanəndənin əsas zərb alətidir; Qobustanda 'Qavaldaş' adlı təbiət abidəsi də var.",
        "QƏZƏL" to "Klassik Şərq lirik şeir janrıdır; Füzuli və Nəsimi bu janrın dahisidir.",
        "NƏĞMƏ" to "Musiqi ilə oxunan sözlü əsərdir. Sinonimi: mahnı, təranə.",
        "NAXIŞ" to "Xalça, şəbəkə və memarlıq abidələrini bəzəyən bədii ornament formasıdır.",
        "DASTAN" to "Xalqın qəhrəmanlığını əks etdirən epik əsərdir; 'Kitabi-Dədə Qorqud' ən qədimidir.",
        "PAXLAVA" to "Novruz bayramının şah şirniyyatıdır; Bakı, Şəki və Gəncə növləri məşhurdur.",
        "SAMOVAR" to "Çay dəmləmə ənənəsinin əsas atributudur; Lahıc misgərlərinin şah işidir.",
        "QARABAĞ" to "Azərbaycanın mədəniyyət beşiyi; Şuşa, muğam və Xarıbülbülün vətənidir.",
        "ATƏŞGAH" to "Suraxanıda yerləşən qədim od məbədidir; 'Odlar yurdu' ifadəsi buradan qaynaqlanır.",
        "NOVRUZ" to "Yeni gün mənasını verir; 20–21 martda baharın gəlişi kimi qeyd olunur.",
        "ŞİRVAN" to "Şamaxı mərkəzli tarixi Azərbaycan bölgəsidir; məşhur xalça məktəbinə malikdir.",
        "CEYRAN" to "Şirvan çöllərinin zərif maralkimilərindən biridir; Azərbaycan poeziyasında gözəllik rəmzidir.",
        "BÜLBÜL" to "Gözəl avazlı quşdur; həm də Azərbaycan vokal sənətinin banisi Murtuza Məmmədovun ləqəbidir.",
        "HİKMƏT" to "Dərin ağıl, fəlsəfi məna və öyüd deməkdir. Sinonimi: müdriklik.",
        "SƏDAQƏT" to "Sözünə və dostluğuna vəfalı olmaqdır. Sinonimi: vəfa, etibar.",
        "ƏDALƏT" to "Haqqın və düzlüyün qorunması prinsipidir. Antonimi: zülm, haqsızlıq.",
        "ÇİNAR" to "Gəncə və Qarabağ bağlarının uzunömürlü, uca və kölgəli ağacıdır.",
        "BULAQ" to "Torpağın dərinliyindən süzülüb gələn sərin təbii su mənbəyidir.",
        "QƏŞƏNG" to "Gözəl, zərif görünüşlü deməkdir. Sinonimi: göyçək, gözəl.",
        "DÜŞÜNCƏ" to "Ağılda formalaşan fikir və ideyadır. Sinonimi: fikir, mülahizə.",
        "ŞƏHƏR" to "Böyük yaşayış məntəqəsidir. Cümlə: 'Bakı qədim və müasir şəhərdir.'",
        "KİTAB" to "Bilik xəzinəsidir. Sinonimi: əsər, cild. Cümlə: 'Hər açılan kitab yeni üfüq açır.'",
        "SƏBİR" to "Təmkinli və dözümlü olmaqdır. Atalar sözü: 'Səbir acı olsa da, meyvəsi şirindir.'",
        "ŞƏFƏQ" to "Günəş doğmazdan öncəki zərif qızartıdır. Cümlə: 'Dan yeri şəfəq saçırdı.'",
        "DOSTLUQ" to "Qarşılıqlı hörmət və etibara söykənən münasibətdir. Sinonimi: yoldaşlıq."
    )

    fun getWordInfo(item: QuestionItem): String {
        item.wordInfo?.takeIf { it.isNotBlank() }?.let { return it }
        val normalized = AzLocale.upper(item.answer)
        dictionaryInfos[normalized]?.let { return it }
        return when (item.type) {
            QuestionType.SYNONYM ->
                "'$normalized' yaxın mənalı (sinonim) zənginlik daşıyan sözlərimizdəndir."
            QuestionType.ANTONYM ->
                "'$normalized' məna təzadı (antonim) yaradaraq nitqi daha aydın və təsirli edir."
            QuestionType.POEM_COMPLETE ->
                "Klassik Azərbaycan poeziyasının ictimai mülkiyyət irsindən ('$normalized') bir misra tamamlandı."
            QuestionType.DIALECT ->
                "'$normalized' Azərbaycanın bölgə və dialekt leksikasına aid canlı xalq sözüdür."
            QuestionType.IDIOM ->
                "Xalq hikməti olan bu deyimdə '$normalized' kəlməsi əsas məna yükünü daşıyır."
            QuestionType.POEM ->
                "Bu poetik ifadədə '$normalized' sözü bədii ahəngi tamamlayır."
            QuestionType.CLASSIC ->
                "'$normalized' ana dilimizin zəngin söz xəzinəsində işlənən ədəbi sözdür."
        }
    }

    /**
     * Public-domain classical poets only: Nizami, Füzuli, Nəsimi, Vaqif.
     */
    val PUBLIC_DOMAIN_POEM_COMPLETIONS: List<QuestionItem> = listOf(
        QuestionItem(
            id = 7001,
            type = QuestionType.POEM_COMPLETE,
            question = "Nizami Gəncəvi: 'Qüvvət ...dədir, başqa cür heç kəs üstünlük eyləyə bilməz'",
            answer = "ELMDƏ",
            helperHint = "Nizami Gəncəvi • Bu cavabda 'Ə' hərfi var",
            wordInfo = "Nizami Gəncəvi elmi və biliyi insanı ucaldan ən böyük güc hesab edirdi."
        ),
        QuestionItem(
            id = 7002,
            type = QuestionType.POEM_COMPLETE,
            question = "İmadəddin Nəsimi: 'Məndə sığar iki ..., mən bu cahana sığmazam'",
            answer = "CAHAN",
            helperHint = "İmadəddin Nəsimi • 'C' hərfi ilə başlayır",
            wordInfo = "XIV–XV əsr şairi Nəsiminin 'Sığmazam' qəzəli insan mənəviyyatının böyüklüyünü tərənnüm edir."
        ),
        QuestionItem(
            id = 7003,
            type = QuestionType.POEM_COMPLETE,
            question = "Məhəmməd Füzuli: 'Xəlqə ağzın sirrini hərdəm qılır ... söz'",
            answer = "İZHAR",
            helperHint = "Məhəmməd Füzuli • 'İ' hərfi ilə başlayır",
            wordInfo = "'İzhar' klassik ədəbiyyatda bildirmək, aşkar etmək deməkdir."
        ),
        QuestionItem(
            id = 7004,
            type = QuestionType.POEM_COMPLETE,
            question = "Molla Pənah Vaqif dövrü lirikası: 'Qarabağın gözəl yaylaqları və ...'",
            answer = "ÇƏMƏNİ",
            helperHint = "Molla Pənah Vaqif • 6 hərf",
            wordInfo = "XVIII əsr şairi M.P.Vaqif Qarabağ təbiətini və sadə xalq dilini şeirə gətirmişdir."
        ),
        QuestionItem(
            id = 7005,
            type = QuestionType.POEM_COMPLETE,
            question = "Molla Pənah Vaqif qoşmasından: 'Xublar məclisi və bahar ...'",
            answer = "FƏSLİ",
            helperHint = "M.P.Vaqif • 5 hərf",
            wordInfo = "Vaqifin qoşmaları bahar, gözəllik və canlı danışıq dilinin ahəngi ilə seçilir."
        ),
        QuestionItem(
            id = 7006,
            type = QuestionType.POEM_COMPLETE,
            question = "Nizami Gəncəvi: 'Kamil bir palançı olsa da ... / Yaxşıdır yarımçıq papaqçılıqdan'",
            answer = "İNSAN",
            helperHint = "Nizami Gəncəvi • 'İ' hərfi ilə başlayır",
            wordInfo = "Nizami sənətdə kamilliyi və zəhmətə hörməti hər zaman önə çəkmişdir."
        ),
        QuestionItem(
            id = 7007,
            type = QuestionType.POEM_COMPLETE,
            question = "Məhəmməd Füzuli: 'Gərçi canandan dili-şeyda üçün kam istərəm / Sorsa canan bilməzəm ...'",
            answer = "DƏRMAN",
            helperHint = "Məhəmməd Füzuli divanından • 6 hərf",
            wordInfo = "Füzuli qəzəllərində 'dərd' və 'dərman' anlayışları mənəvi kamillik rəmzləridir."
        ),
        QuestionItem(
            id = 7008,
            type = QuestionType.POEM_COMPLETE,
            question = "Nizami Gəncəvi irsindən: 'Əsl ... qızıldan və daş-qaşdan üstündür'",
            answer = "HİKMƏT",
            helperHint = "Nizami Gəncəvi hikməti • 6 hərf",
            wordInfo = "Nizami poeziyasında hikmət və söz maddi sərvətdən uca tutulur."
        ),
        QuestionItem(
            id = 7009,
            type = QuestionType.POEM_COMPLETE,
            question = "Məhəmməd Füzuli: 'Elmsiz ... əsası yox divar kimidir'",
            answer = "ŞEİRİN",
            helperHint = "Məhəmməd Füzuli sözü • 6 hərf",
            wordInfo = "Füzuli şeirin əsasında dərin bilik və elm dayanmalı olduğunu vurğulamışdır."
        ),
        QuestionItem(
            id = 7010,
            type = QuestionType.POEM_COMPLETE,
            question = "Molla Pənah Vaqif: 'Bənövşə ətri və uca dağlar ...'",
            answer = "KÜLƏYİ",
            helperHint = "M.P.Vaqif • Bu cavabda 'Ü' və 'İ' hərfləri var",
            wordInfo = "Vaqifin lirikası Azərbaycan təbiətinin rəngarəng təsvirləri ilə zəngindir."
        )
    )

    val SYNONYM_AND_ANTONYM_POOL: List<QuestionItem> = listOf(
        QuestionItem(
            id = 7101,
            type = QuestionType.SYNONYM,
            question = "Sinonimlər: 'Gözəl, göyçək' sözünün yaxın mənalı sinonimi",
            answer = "QƏŞƏNG",
            helperHint = "Bu cavabda 'Ə' və 'Ş' hərfləri var (6 hərf)",
            wordInfo = "'Qəşəng' sözü 'gözəl', 'zərif' və 'göyçək' sözlərinin yaxın mənalı sinonimidir."
        ),
        QuestionItem(
            id = 7102,
            type = QuestionType.SYNONYM,
            question = "Sinonimlər: 'Cəld, iti hərəkətli' sözünün sinonimi",
            answer = "ÇEVİK",
            helperHint = "Bu cavab 'Ç' hərfi ilə başlayır (5 hərf)",
            wordInfo = "'Çevik' cəld, diribaş və sürətli mənasında işlənən əsl türk sözüdür."
        ),
        QuestionItem(
            id = 7103,
            type = QuestionType.SYNONYM,
            question = "Sinonimlər: 'Çox böyük, əzəmətli' sözünün sinonimi",
            answer = "NƏHƏNG",
            helperHint = "Bu cavabda 'Ə' hərfi var (6 hərf)",
            wordInfo = "'Nəhəng' böyük, azman və möhtəşəm sözlərinin sinonimidir."
        ),
        QuestionItem(
            id = 7104,
            type = QuestionType.SYNONYM,
            question = "Sinonimlər: 'Arzu, istək' sözünün sinonimi",
            answer = "DİLƏK",
            helperHint = "Bu cavabda 'Ə' hərfi var (5 hərf)",
            wordInfo = "'Dilək' arzu, niyyət və ümid mənasında işlənən qədim Azərbaycan sözüdür."
        ),
        QuestionItem(
            id = 7105,
            type = QuestionType.SYNONYM,
            question = "Sinonimlər: 'Vətən, doğma ölkə' sözünün sinonimi",
            answer = "DİYAR",
            helperHint = "5 hərf • 'D' ilə başlayır",
            wordInfo = "'Diyar' ölkə, məmləkət və yurd sözlərinin ədəbi sinonimidir."
        ),
        QuestionItem(
            id = 7106,
            type = QuestionType.SYNONYM,
            question = "Sinonimlər: 'Qəhrəman, igid' sözünün sinonimi",
            answer = "BAHADIR",
            helperHint = "7 hərf • Qədim türk qəhrəman adı",
            wordInfo = "'Bahadır' igid, cəngavər və mərd mənasında işlənir."
        ),
        QuestionItem(
            id = 7107,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Gecə' sözünün əks mənalısı (antonimi)",
            answer = "GÜNDÜZ",
            helperHint = "6 hərf • İki 'Ü' hərfi var",
            wordInfo = "'Gecə' və 'gündüz' zaman təzadını ifadə edən əsas antonim cütüdür."
        ),
        QuestionItem(
            id = 7108,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Doğru, həqiqi' sözünün antonimi",
            answer = "YALAN",
            helperHint = "5 hərf • 'Y' ilə başlayır",
            wordInfo = "'Doğru' və 'yalan' Azərbaycan folklorunda ən çox qarşılaşdırılan antonimlərdir."
        ),
        QuestionItem(
            id = 7109,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Kədər, qəm' sözünün əks mənalısı (antonimi)",
            answer = "SEVİNC",
            helperHint = "6 hərf • 'İ' hərfi var",
            wordInfo = "'Sevinc' şadlıq və fərəh bildirib 'kədər' sözünün antonimidir."
        ),
        QuestionItem(
            id = 7110,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Zəngin, varlı' sözünün antonimi",
            answer = "YOXSUL",
            helperHint = "6 hərf • 'Y' ilə başlayır",
            wordInfo = "'Yoxsul' sözü 'yox' kökündən yaranıb, 'varlı' və 'zəngin'in əksidir."
        ),
        QuestionItem(
            id = 7111,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Xəstə' sözünün əks mənalısı (antonimi)",
            answer = "SAĞLAM",
            helperHint = "6 hərf • 'Ğ' hərfi var",
            wordInfo = "'Sağlam' gümrah və salamat mənasını daşıyır."
        ),
        QuestionItem(
            id = 7112,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Hündür, uca' sözünün antonimi",
            answer = "ALÇAQ",
            helperHint = "5 hərf • 'Ç' hərfi var",
            wordInfo = "'Alçaq' boyca və ya hündürlükcə qısa olan deməkdir; ucalığın əksidir."
        ),
        QuestionItem(
            id = 7113,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Ağır' sözünün əks mənalısı (antonimi)",
            answer = "YÜNGÜL",
            helperHint = "6 hərf • İki 'Ü' hərfi var",
            wordInfo = "'Yüngül' çəkisi az olan, həmçinin asan mənasında işlənir."
        ),
        QuestionItem(
            id = 7114,
            type = QuestionType.ANTONYM,
            question = "Antonimlər: 'Sərt, bərk' sözünün antonimi",
            answer = "YUMŞAQ",
            helperHint = "6 hərf • 'Ş' hərfi var",
            wordInfo = "'Yumşaq' toxunuşda zərif və mülayim olan deməkdir."
        )
    )

    val DIALECT_AND_REGIONAL_POOL: List<QuestionItem> = listOf(
        QuestionItem(
            id = 7201,
            type = QuestionType.DIALECT,
            question = "Şəki və şimal-qərb bölgəsi: məşhur qozlu və zəfəranlı şirniyyat",
            answer = "HALVA",
            helperHint = "Şəki bölgəsi • 5 hərf",
            wordInfo = "Şəki halvası düyü unu riştəsindən, fındıq-qoz içindən və ədviyyatlı şərbətdən hazırlanır."
        ),
        QuestionItem(
            id = 7202,
            type = QuestionType.DIALECT,
            question = "Bakı və Abşeron kəndlərində əsasən toy və bayramda bişirilən qozlu kökə",
            answer = "QOĞAL",
            helperHint = "Bakı mətbəxi • Bu cavabda 'Ğ' hərfi var",
            wordInfo = "Şorqoğal və şirin qoğal Bakı-Abşeron mətbəxinin ən qədim bayram xörəklərindəndir."
        ),
        QuestionItem(
            id = 7203,
            type = QuestionType.DIALECT,
            question = "Qarabağ ağzında 'gözəl, əla, çox yaxşı' mənasında işlənən qədim xalq sözü",
            answer = "QƏŞƏY",
            helperHint = "Qarabağ ağzı • Bu cavabda 'Ə' və 'Ş' hərfləri var",
            wordInfo = "Qarabağ və qərb dialektlərində 'qəşəy' sözü ədəbi dildəki 'qəşəng'in canlı qarşılığıdır."
        ),
        QuestionItem(
            id = 7204,
            type = QuestionType.DIALECT,
            question = "Naxçıvan mətbəxinə xas quru ərik və düyü ilə hazırlanan şorba növü",
            answer = "ƏRİŞTƏ",
            helperHint = "Naxçıvan bölgəsi • 'Ə' və 'Ş' hərfləri var (6 hərf)",
            wordInfo = "Naxçıvan mətbəxində evdə kəsilən əriştədən qış aylarında ətirli əriştə aşı bişirilir."
        ),
        QuestionItem(
            id = 7205,
            type = QuestionType.DIALECT,
            question = "Gəncə bölgəsində məşhur olan nazik lavaş içi ət və göyərti yeməyi",
            answer = "QUTAB",
            helperHint = "Gəncə və bütün bölgələr • 5 hərf",
            wordInfo = "Gəncə qutabı, Şamaxı qutabı və Bakı qutabı ocaq üstündə sacda bişirilir."
        ),
        QuestionItem(
            id = 7206,
            type = QuestionType.DIALECT,
            question = "Şəki ağzında dağ ətəklərindən axan 'soyuq, xoş sərinlik verən' su və hava: ...",
            answer = "SƏRİN",
            helperHint = "Şəki və dağ kəndləri • 5 hərf",
            wordInfo = "Şəkinin dağ ətəklərində axan bulaqlar yay aylarında belə sərin qalır."
        ),
        QuestionItem(
            id = 7207,
            type = QuestionType.DIALECT,
            question = "Bakı və Abşeronda 'köhnə, tarixi qala içi' — 'İçəri...' məhəllə adı",
            answer = "ŞƏHƏR",
            helperHint = "Bakı bölgəsi • İki 'Ə' hərfi var (5 hərf)",
            wordInfo = "Bakılılar İçərişəhəri tarixən 'Qala' da adlandırmışlar."
        ),
        QuestionItem(
            id = 7208,
            type = QuestionType.DIALECT,
            question = "Qarabağ atçılığında şux yeriyən məşhur at cinsi",
            answer = "DİLBOZ",
            helperHint = "Qarabağ bölgəsi • 6 hərf",
            wordInfo = "Dilboz və Qarabağ atları Azərbaycan atçılıq mədəniyyətinin qürur mənbəyidir."
        ),
        QuestionItem(
            id = 7209,
            type = QuestionType.DIALECT,
            question = "Naxçıvan diyarının qoz və əncir kimi meyvələrlə tanınan qədim rayonlarından biri",
            answer = "ORDUBAD",
            helperHint = "Naxçıvan • 7 hərf",
            wordInfo = "Ordubad limonu, əriyi və şərq memarlıq abidələri ilə məşhurdur."
        ),
        QuestionItem(
            id = 7210,
            type = QuestionType.DIALECT,
            question = "Lənkəran mətbəxində qoz-soğan içliyi ilə təndirdə bişirilən məşhur toyuq yeməyi",
            answer = "LƏVƏNGİ",
            helperHint = "Lənkəran bölgəsi • 7 hərf",
            wordInfo = "Ləvəngi cənub bölgəmizin balıq və toyuq süfrələrinin əvəzolunmaz təamıdır."
        )
    )

    fun getSeasonalEvents(calendar: Calendar = Calendar.getInstance()): List<SeasonalEvent> {
        val month = calendar.get(Calendar.MONTH) + 1 // 1..12
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val novruzActive = month == 3 && day in 15..27
        val may28Active = month == 5 && day in 24..31
        val zeferActive = month == 11 && day in 1..14
        val yeniIlActive = (month == 12 && day >= 15) || (month == 1 && day <= 10)

        return listOf(
            SeasonalEvent(
                id = "season_novruz",
                title = "Novruz Bayramı",
                subtitle = "Baharın gəlişi, çərşənbələr və bayram süfrəsi",
                dateWindowLabel = "20–21 Mart",
                rewardCoins = 120,
                isActiveNow = novruzActive,
                stage = StageData(
                    stageId = 1,
                    letterCount = 7,
                    difficulty = StageDifficulty.EASY,
                    isMixedLength = true,
                    questions = listOf(
                        QuestionItem(8001, QuestionType.CLASSIC, "Novruz süfrəsini bəzəyən yaşıl buğda cücərtisi", "SƏMƏNİ", "6 hərf • 'Ə' hərfi var"),
                        QuestionItem(8002, QuestionType.CLASSIC, "Çərşənbə axşamı üstündən tullanılan bayram odu", "TONQAL", "6 hərf • 'T' ilə başlayır"),
                        QuestionItem(8003, QuestionType.CLASSIC, "Qoz və şərbətlə bişirilən romb şəkilli şirniyyat", "PAXLAVA", "7 hərf • 'P' ilə başlayır"),
                        QuestionItem(8004, QuestionType.CLASSIC, "Qapılara atılıb pay gözlənilən milli baş örtüyü — kişi papağı", "PAPAQ", "5 hərf • İki 'P' var"),
                        QuestionItem(8005, QuestionType.CLASSIC, "Baharın başlandığını bildirən qədim xalq bayramı", "NOVRUZ", "6 hərf • 'N' ilə başlayır"),
                        QuestionItem(8006, QuestionType.IDIOM, "Bayram arzusu: 'Yeni il sizə ruzi və ... gətirsin!'", "BƏRƏKƏT", "7 hərf • Üç 'Ə' var"),
                        QuestionItem(8007, QuestionType.CLASSIC, "Şəkərbura və paxlava içliyində işlənən ləzzətli çərəz", "BADAM", "5 hərf • 'B' ilə başlayır")
                    ).map {
                        it.copy(wordInfo = getWordInfo(it))
                    }
                )
            ),
            SeasonalEvent(
                id = "season_may28",
                title = "28 May — Müstəqillik Günü",
                subtitle = "Şərqdə ilk demokratik respublika irsi",
                dateWindowLabel = "28 May",
                rewardCoins = 120,
                isActiveNow = may28Active,
                stage = StageData(
                    stageId = 1,
                    letterCount = 7,
                    difficulty = StageDifficulty.EASY,
                    isMixedLength = true,
                    questions = listOf(
                        QuestionItem(8101, QuestionType.CLASSIC, "Üçrəngli, ay-ulduzlu dövlət rəmzimiz", "BAYRAQ", "6 hərf • 'B' ilə başlayır"),
                        QuestionItem(8102, QuestionType.CLASSIC, "Hər bir xalqın suverenlik və müstəqillik haqqı", "AZADLIQ", "7 hərf • 'Z' hərfi var"),
                        QuestionItem(8103, QuestionType.CLASSIC, "Xalqın suveren idarəetmə və qanun qurumu", "DÖVLƏT", "6 hərf • 'Ö' hərfi var"),
                        QuestionItem(8104, QuestionType.CLASSIC, "Xalqın seçdiyi nümayəndələrin ali qanunverici məclisi", "MƏCLİS", "6 hərf • 'Ə' hərfi var"),
                        QuestionItem(8105, QuestionType.CLASSIC, "Doğulub boya-başa çatdığımız müqəddəs yurd", "VƏTƏN", "5 hərf • 'V' ilə başlayır"),
                        QuestionItem(8106, QuestionType.CLASSIC, "1918-ci il İstiqlal Bəyannaməsinin qəbul olunduğu tarixi yaddaş", "TARİXİM", "7 hərf • 'İ' hərfi var"),
                        QuestionItem(8107, QuestionType.CLASSIC, "Ortaq tarixi və dili bölüşən böyük toplum", "MİLLƏT", "6 hərf • İki 'L' var")
                    ).map { it.copy(wordInfo = getWordInfo(it)) }
                )
            ),
            SeasonalEvent(
                id = "season_zefer",
                title = "8 Noyabr — Qarabağ Zəfəri",
                subtitle = "Şuşa, Xarıbülbül və qəhrəmanlıq salnaməsi",
                dateWindowLabel = "8 Noyabr",
                rewardCoins = 140,
                isActiveNow = zeferActive,
                stage = StageData(
                    stageId = 1,
                    letterCount = 7,
                    difficulty = StageDifficulty.HARD,
                    isMixedLength = true,
                    questions = listOf(
                        QuestionItem(8201, QuestionType.CLASSIC, "Tarixi qalibiyyət və qələbə mənasını verən bayram sözü", "ZƏFƏR", "5 hərf • 'Z' ilə başlayır"),
                        QuestionItem(8202, QuestionType.CLASSIC, "Azərbaycanın dilbər guşəsi, Şuşa və Ağdam diyarı", "QARABAĞ", "7 hərf • 'Ğ' hərfi ilə bitir"),
                        QuestionItem(8203, QuestionType.CLASSIC, "Vətəni qoruyan igid və qəhrəman döyüşçü", "ƏSGƏR", "5 hərf • İki 'Ə' var"),
                        QuestionItem(8204, QuestionType.CLASSIC, "Qələbə yolunda qorxu bilmədən irəli atılmaq hissi", "CƏSARƏT", "7 hərf • 'C' ilə başlayır"),
                        QuestionItem(8205, QuestionType.CLASSIC, "Xalqımızın bir yumruq kimi birləşməsi", "BİRLİK", "6 hərf • İki 'İ' var"),
                        QuestionItem(8206, QuestionType.CLASSIC, "Ədalətin bərpası, tarixi əzəmət", "ƏDALƏT", "6 hərf • İki 'Ə' var"),
                        QuestionItem(8207, QuestionType.CLASSIC, "Qalibiyyətdən sonra qorunan sərhəd və doğma diyar", "TORPAQ", "6 hərf • 'Q' ilə bitir")
                    ).map { it.copy(wordInfo = getWordInfo(it)) }
                )
            ),
            SeasonalEvent(
                id = "season_yeni_il",
                title = "Yeni İl və Həmrəylik Günü",
                subtitle = "31 Dekabr Dünya Azərbaycanlılarının Həmrəyliyi",
                dateWindowLabel = "31 Dekabr – 1 Yanvar",
                rewardCoins = 120,
                isActiveNow = yeniIlActive,
                stage = StageData(
                    stageId = 1,
                    letterCount = 7,
                    difficulty = StageDifficulty.EASY,
                    isMixedLength = true,
                    questions = listOf(
                        QuestionItem(8301, QuestionType.CLASSIC, "Qışda dağları və bağları bürüyən ağ təbiət örtüyü (5 hərf: ...LI)", "QARLI", "5 hərf • 'Q' ilə başlayır"),
                        QuestionItem(8302, QuestionType.CLASSIC, "Yeni il axşamı əzizlərimizə verdiyimiz xoş sürpriz", "HƏDİYYƏ", "7 hərf • 'H' ilə başlayır"),
                        QuestionItem(8303, QuestionType.CLASSIC, "Yeni il şənliyinin əbədiyaşıl bəzək ağacı", "ŞAMLIQ", "6 hərf • 'Ş' ilə başlayır"),
                        QuestionItem(8304, QuestionType.CLASSIC, "Gecə yarısı səmanı işıqlandıran parlaq cisimlər", "ULDUZ", "5 hərf • 'Z' ilə bitir"),
                        QuestionItem(8305, QuestionType.CLASSIC, "Qarşıdan gələn xoşbəxt illər və üfüqlər", "GƏLƏCƏK", "7 hərf • Üç 'Ə' var"),
                        QuestionItem(8306, QuestionType.CLASSIC, "Bayram süfrəsində bir araya gələn doğmalar", "AİLƏMİZ", "7 hərf • 'A' ilə başlayır"),
                        QuestionItem(8307, QuestionType.CLASSIC, "Qışda isti çay dəmləməyin rəmzi olan cihaz", "SAMOVAR", "7 hərf • 'S' ilə başlayır")
                    ).map { it.copy(wordInfo = getWordInfo(it)) }
                )
            )
        )
    }

    fun getCurrentIsoWeekKey(calendar: Calendar = Calendar.getInstance()): String {
        val cal = (calendar.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun getTodayDateKey(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun getWeeklyLetterChallenge(calendar: Calendar = Calendar.getInstance()): WeeklyLetterChallenge {
        val cal = (calendar.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }
        val weekNum = cal.get(Calendar.WEEK_OF_YEAR)
        val weekKey = getCurrentIsoWeekKey(cal)
        val targetLetter = SPECIAL_LETTERS[weekNum % SPECIAL_LETTERS.size]

        // Collect all valid 5..7 letter questions containing targetLetter
        val combinedPool = buildList {
            addAll(SYNONYM_AND_ANTONYM_POOL)
            addAll(PUBLIC_DOMAIN_POEM_COMPLETIONS)
            addAll(DIALECT_AND_REGIONAL_POOL)
            for (ch in 6..15) {
                for (st in 1..5) {
                    addAll(ExtendedQuestionBank.buildRawTemplatesAsItems(ch, st))
                }
            }
        }
        val seenAnswers = HashSet<String>()
        val filtered = ArrayList<QuestionItem>()
        for (q in combinedPool) {
            val ans = AzLocale.upper(q.answer)
            if (ans.length in 5..7 && ans.contains(targetLetter) && seenAnswers.add(ans)) {
                filtered.add(
                    q.copy(
                        id = 9000 + filtered.size,
                        helperHint = "Həftəlik Şərt: Bu cavabda '$targetLetter' hərfi var (${ans.length} hərf)",
                        wordInfo = getWordInfo(q)
                    )
                )
            }
            if (filtered.size >= 7) break
        }

        return WeeklyLetterChallenge(
            weekKey = weekKey,
            targetLetter = targetLetter,
            title = "Həftənin Hərfi: '$targetLetter' Çağırışı",
            description = "Bu həftə yalnız '$targetLetter' hərfi daşıyan xüsusi sözlər!",
            rewardCoins = 110,
            stage = StageData(
                stageId = 1,
                letterCount = filtered.maxOfOrNull { it.answer.length } ?: 6,
                difficulty = StageDifficulty.HARD,
                questions = filtered,
                isMixedLength = true
            )
        )
    }

    /**
     * Deterministic 5-letter daily Azerbaijani words (same word globally per calendar date).
     */
    val DAILY_WORD_POOL: List<String> = listOf(
        "VƏTƏN", "GÜNƏŞ", "XƏZƏR", "MUĞAM", "ŞƏHƏR", "ÇİÇƏK", "BULAQ", "BAHAR",
        "QƏLƏM", "KİTAB", "GÖZƏL", "ZƏFƏR", "XALÇA", "NAXIŞ", "QAVAL", "MİSRA",
        "QƏZƏL", "QOŞMA", "NƏĞMƏ", "SƏBİR", "MİRAS", "SƏHƏR", "AXŞAM", "YAĞIŞ",
        "KÜLƏK", "ÇİNAR", "DƏNİZ", "ULDUZ", "BULUD", "ÇƏMƏN", "HƏYAT", "DÜNYA",
        "ŞƏFƏQ", "MARAL", "ŞAHİN", "TURAC", "ƏNƏNƏ", "TƏBİB", "ZAMAN", "MƏKAN",
        "KAMAN", "ÇÖRƏK", "QONAQ", "BİLİK", "İBRƏT", "ÇEVİK", "DİLƏK", "DİYAR"
    ).map { AzLocale.upper(it) }.filter { AzLocale.isValidAnswer(it, 5) }.distinct()

    fun getDailyWordForDate(dateKey: String = getTodayDateKey()): String {
        val hash = dateKey.fold(17) { acc, ch -> acc * 31 + ch.code }.let {
            if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it)
        }
        return DAILY_WORD_POOL[hash % DAILY_WORD_POOL.size]
    }

    /**
     * Standard Wordle evaluation accurately handling duplicate letters.
     */
    fun evaluateWordleGuess(guessRaw: String, targetRaw: String): List<WordleTileState> {
        val guess = AzLocale.upper(guessRaw)
        val target = AzLocale.upper(targetRaw)
        val len = target.length
        val result = MutableList(len) { WordleTileState.ABSENT }
        val remainingCounts = HashMap<Char, Int>()

        for (i in 0 until len) {
            val gCh = guess.getOrNull(i)
            val tCh = target[i]
            if (gCh == tCh) {
                result[i] = WordleTileState.CORRECT
            } else {
                remainingCounts[tCh] = (remainingCounts[tCh] ?: 0) + 1
            }
        }

        for (i in 0 until len) {
            if (result[i] == WordleTileState.CORRECT) continue
            val gCh = guess.getOrNull(i) ?: continue
            val count = remainingCounts[gCh] ?: 0
            if (count > 0) {
                result[i] = WordleTileState.PRESENT
                remainingCounts[gCh] = count - 1
            }
        }
        return result
    }
}
