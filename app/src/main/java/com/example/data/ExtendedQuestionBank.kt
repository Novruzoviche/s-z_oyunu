package com.example.data

/**
 * Provides chapters 6 through 50 with authentic Azerbaijani themes, artifact books,
 * and stage questions strictly adhering to 5 (Asan), 7 (Çətin), 6 (Asan), 5 (Çətin), 7 (Asan).
 */
object ExtendedQuestionBank {

    data class ClueTemplate(
        val type: QuestionType,
        val question: String,
        val answer: String
    )

    private val chapterThemes: List<ChapterMeta> = listOf(
        ChapterMeta(6, "Şəki və Sənətkarlıq", "Şəki xan sarayı, şəbəkə və halva",
            ArtifactBook("Şəki Sənətkarlığı", "Rəngli şəbəkədən kəlağayıya", "Şəki Xan Sarayının pəncərələrində bir dənə də olsun mismar və yapışqan işlədilməmişdir. Şəbəkə ustaları minlərlə kiçik taxta hissəni rəngli şüşələrlə birləşdiriblər.")),
        ChapterMeta(7, "Gəncə Tarixi", "Nizami yurdu və qədim Gəncə",
            ArtifactBook("Gəncə Qapıları", "Qədim şəhərin mədəniyyət xəzinəsi", "XI əsrdə usta İbrahim Osmanoğlunun hazırladığı Gəncə qala qapıları orta əsr Azərbaycan dəmirçilik sənətinin şah əsəridir.")),
        ChapterMeta(8, "Novruz Ənənələri", "Baharın gəlişi və çərşənbələr",
            ArtifactBook("Novruz Dəftəri", "Dörd çərşənbə və bayram rəmzləri", "Su, Od, Yel və Torpaq çərşənbələri təbiətin oyanışını simvolizə edir. Səməni isə bolluq, bərəkət və yeni həyatın rəmzidir.")),
        ChapterMeta(9, "Azərbaycan Mətbəxi", "Plov, dolma və milli şirniyyatlar",
            ArtifactBook("Süfrə Mədəniyyəti", "Odlar yurdunun dadlı irsi", "Azərbaycan mətbəxində onlarla plov növü mövcuddur. Şah plov qazmağı, zəfəran ətri və zərif dadı ilə bayram süfrələrinin tacıdır.")),
        ChapterMeta(10, "Aşıq Sənəti", "Saz havaları və el ozanları",
            ArtifactBook("Ozan Sazı", "Dədə Qorquddan Aşıq Ələsgərə", "Azərbaycan aşıq sənəti 2009-cu ildə UNESCO-nun Qeyri-Maddi Mədəni İrs siyahısına daxil edilmişdir. Saz həm musiqi aləti, həm də söz yaddaşıdır.")),
        ChapterMeta(11, "Xalçaçılıq İrsi", "Quba, Şirvan və Qarabağ xalçaları",
            ArtifactBook("İlmələrin Dili", "Naxışlarda yaşayan tarix", "Azərbaycan xalçalarındakı buta, əjdaha və həndəsi naxışlar əsrlər boyu xalqın dünyagörüşünü və təbiətə sevgisini əks etdirib.")),
        ChapterMeta(12, "Qobustan Qayaları", "Qədim qayaüstü təsvirlər",
            ArtifactBook("Daş Yaddaşı", "Minilliklərin səssiz şahidi", "Qobustanda altı mindən artıq qayaüstü rəsm qorunur. Qavaldaş isə toxunduqda zərif musiqi səsi çıxaran nadir təbiət abidəsidir.")),
        ChapterMeta(13, "Xəzər Sahilləri", "Dəniz, limanlar və küləklər",
            ArtifactBook("Xəzər Nağılı", "Mavi suların sahil salnaməsi", "Xəzər dənizi dünyanın ən böyük qapalı su hövzəsidir. Bakı bulvarı 1909-cu ildən etibarən şəhər sakinlərinin sevimli gəzinti məkanıdır.")),
        ChapterMeta(14, "Naxçıvan Abidələri", "Möminə Xatun və Əlincə qalası",
            ArtifactBook("Əcəmi Memarlığı", "Daşda donmuş Şərq naxışları", "XII əsrdə Əcəmi Naxçıvaninin ucaltdığı Möminə Xatun türbəsi kaşı bəzəkləri və mürəkkəb həndəsi ornamentləri ilə seçilir.")),
        ChapterMeta(15, "Lənkəran və Talış Dağları", "Hirkan meşələri və çay bağları",
            ArtifactBook("Yaşıl Cənub", "Ətirli çay və relikt meşələr", "Lənkəran zonasında bitən dəmirağacı o qədər möhkəmdir ki, suya düşdükdə batır. Bu diyar həm də ətirli Azərbaycan çayı ilə məşhurdur.")),
        ChapterMeta(16, "Şamaxı və Ulduzlar", "Rəsədxana və şeir məclisi",
            ArtifactBook("Pirqulu Səması", "Şamaxıdan kainata baxış", "Şamaxı həm Nəsimi və Sabir kimi böyük şairlərin yurdu, həm də Qafqazın məşhur astrofizika rəsədxanasının yerləşdiyi məkandır.")),
        ChapterMeta(17, "Quba və Xınalıq", "Uca dağ kəndləri və təbiət",
            ArtifactBook("Buludlar Üstündə", "Qədim Xınalıq irsi", "Dəniz səviyyəsindən iki min metrdən yüksəkdə yerləşən Xınalıq kəndi özünəməxsus dili, daş evləri və qonaqpərvərliyi ilə tanınır.")),
        ChapterMeta(18, "İpək Yolu", "Karvansaralar və qədim ticarət",
            ArtifactBook("Karvan Yolları", "Şərqlə Qərbin qovşağı", "Böyük İpək Yolu üzərində yerləşən Azərbaycan şəhərləri ipək, ədviyyat və sənətkarlıq məhsullarının əsas ticarət mərkəzlərindən olmuşdur.")),
        ChapterMeta(19, "Göyçay Nar Bağları", "Nar bayramı və bərəkət",
            ArtifactBook("Nar Rəmzi", "Bərəkət və birlik nişanəsi", "Göyçayda yetişən nar növləri öz şirəsi və rəngi ilə dünyada tanınır. Nar Azərbaycan mədəniyyətində birlik və bolluq rəmzidir.")),
        ChapterMeta(20, "Kəlağayı Sənəti", "İpək baş örtüyü və basqal ustaları",
            ArtifactBook("İpək Kəlağayı", "Basqalın zərif naxışları", "Kəlağayı sənəti incə ipək saplardan toxunur və qəliblərlə təbii boyalarla naxışlanır. Bu ənənə UNESCO irsinə daxildir.")),
        ChapterMeta(21, "Nizami Hikmətləri", "Xəmsə və insanlıq fəlsəfəsi",
            ArtifactBook("Gəncəvi İşığı", "Sözün əbədi qüdrəti", "Nizami Gəncəvi 'Sözün qiyməti qızıldan üstündür' deyərək ədəbiyyatda ədalət, elm və məhəbbəti ən uca dəyər kimi tərənnüm edib.")),
        ChapterMeta(22, "Füzuli Qəzəlləri", "Klassik divan poeziyası",
            ArtifactBook("Qəzəl Dünyası", "Məhəmməd Füzuli irsi", "Məhəmməd Füzulinin 'Söz' qəsidəsi bədii sözün qüdrətinə həsr olunmuş ən parlaq klassik əsərlərdən biridir.")),
        ChapterMeta(23, "Dədə Qorqud Boyları", "Qəhrəmanlıq və müdriklik",
            ArtifactBook("Qorqud Kitabı", "Oğuz elinin dastan yaddaşı", "'Kitabi-Dədə Qorqud' dastanı türk xalqlarının ən qədim yazılı abidələrindən biri olub, vətən sevgisi və igidliyi tərənnüm edir.")),
        ChapterMeta(24, "Azərbaycan Rəqsləri", "Yallı, Uzundərə və Vağzalı",
            ArtifactBook("Rəqs Ahəngi", "İncəlik və qəhrəmanlıq ritmi", "Naxçıvanın qədim Yallı rəqsi insanların əl-ələ verib birliyini nümayiş etdirən ən qədim kollektiv xalq rəqslərindəndir.")),
        ChapterMeta(25, "Elm və Maarif", "Nəsirəddin Tusi və maarifçilər",
            ArtifactBook("Maarif Çırağı", "Bilik və tərəqqi yolu", "XIII əsrdə Nəsirəddin Tusinin qurduğu Marağa rəsədxanası dövrünün ən böyük elmi mərkəzi idi. XIX əsrdə isə maarifçilər yeni məktəblər açdılar.")),
        ChapterMeta(26, "Qarabağ Atları", "Dilboz və Kehər cinsləri",
            ArtifactBook("Qarabağ Köhləni", "Sürət və zərifliyin rəmzi", "Qarabağ atları qızılı-kəhər rəngi, dözümlülüyü və qürurlu duruşu ilə tarix boyu dünya sərgilərində heyranlıq doğurub.")),
        ChapterMeta(27, "Bakı Bulvarı", "Dənizkənarı park və memarlıq",
            ArtifactBook("Sahil Xatirəsi", "Bakının mirvari boyunbağısı", "Bakı bulvarı əsrdən artıqdır ki, Xəzər sahili boyunca uzanaraq şəhərin müasir və tarixi nəfəsini birləşdirir.")),
        ChapterMeta(28, "Şirvanşahlar Dövrü", "Orta əsr dövlətçilik irsi",
            ArtifactBook("Şirvan Tacı", "İçərişəhərin daş salnaməsi", "Şirvanşahlar saray kompleksi Divanxana, türbə və məscidləri ilə XV əsr Azərbaycan memarlığının əvəzsiz incilərindəndir.")),
        ChapterMeta(29, "Qədim Əlyazmalar", "Minatürlər və kitab sənəti",
            ArtifactBook("Əlyazmalar Xəzinəsi", "Qızıl suyuna çəkilmiş səhifələr", "Bakıda yerləşən Əlyazmalar İnstitutunda orta əsrlərə aid tibb, astronomiya və ədəbiyyat üzrə nadir kitablar qorunur.")),
        ChapterMeta(30, "Misgərlik və Lahıc", "Dağ qəsəbəsinin mis ustaları",
            ArtifactBook("Lahıc Ustaları", "Çəkic səslərində yaşayan sənət", "İsmayıllının Lahıc qəsəbəsi əsrlərdir naxışlı mis qablar, səhənglər və samovarlar hazırlayan ustaları ilə məşhurdur.")),
        ChapterMeta(31, "Azərbaycan Kinosu", "Arşın mal alan və klassiklər",
            ArtifactBook("Səhnə və Ekran", "Milli kino tariximiz", "1945-ci ildə çəkilmiş 'Arşın mal alan' filmi dünyanın bir çox ölkəsində nümayiş etdirilərək böyük sevgi qazanmışdır.")),
        ChapterMeta(32, "Bəstəkarlıq Məktəbi", "Qara Qarayev və Fikrət Əmirov",
            ArtifactBook("Simfonik Muğam", "Şərqlə Qərbin musiqi vəhdəti", "Fikrət Əmirov muğamı simfonik orkestr dili ilə birləşdirərək dünya musiqisində yeni 'simfonik muğam' janrını yaratmışdır.")),
        ChapterMeta(33, "Rəssamlıq Sənəti", "Səttar Bəhlulzadə və Tahir Salahov",
            ArtifactBook("Fırça İzi", "Rənglərdə canlanan Azərbaycan", "Səttar Bəhlulzadə Azərbaycan təbiətini poetik və işıqlı boyalarla kətana köçürən böyük mənzərə ustasıdır.")),
        ChapterMeta(34, "Dağlar Diyarı", "Şahdağ, Bazardüzü və Tufandağ",
            ArtifactBook("Uca Zirvələr", "Böyük Qafqazın əzəməti", "Bazardüzü dağı 4466 metr hündürlüyü ilə Azərbaycanın ən yüksək zirvəsidir və alpinistlərin sevimli məkanıdır.")),
        ChapterMeta(35, "Çay Mərasimi", "Armudu stəkan və kəklikotu",
            ArtifactBook("Armudu Stəkan", "Söhbətlərin isti yoldaşı", "Armudu stəkanın quruluşu çayın yuxarı hissədə tez soyumasına, alt hissədə isə isti qalmasına imkan verir.")),
        ChapterMeta(36, "Milli Geyimlər", "Arxalıq, çuxa və araqçın",
            ArtifactBook("Zərif Libaslar", "Ənənəvi geyim mədəniyyəti", "Azərbaycan milli geyimlərində gümüş kəmərlər, qızılı tikmələr və ipək parçalar zövq və sənətkarlığın göstəricisi olmuşdur.")),
        ChapterMeta(37, "Xarıbülbül Rəmzi", "Şuşa çiçəyi və sülh nəğməsi",
            ArtifactBook("Şuşa Çiçəyi", "Cıdır düzünün incisi", "Xarıbülbül gülü görünüşcə bülbülə bənzəyən nadir bitkidir və Şuşanın mədəni rəmzinə çevrilmişdir.")),
        ChapterMeta(38, "İstiqlal və Cümhuriyyət", "Şərqdə ilk demokratik respublika",
            ArtifactBook("İstiqlal Bəyannaməsi", "1918-ci ilin şanlı səhifəsi", "Azərbaycan Xalq Cümhuriyyəti müsəlman Şərqində ilk parlamentli respublika olaraq tarixə qızıl hərflərlə yazılmışdır.")),
        ChapterMeta(39, "Qədim Qalalar", "Chirag qala, Ramana və Mərdəkan",
            ArtifactBook("Dörd Bürc", "Abşeronun daş qoruyucuları", "Abşeron yarımadasındakı dairəvi və dördkünc qalalar orta əsrlərdə müdafiə və xəbərdarlıq məqsədilə inşa olunub.")),
        ChapterMeta(40, "Təbiət Qoruqları", "Qızılağac, Şirvan və Göygöl",
            ArtifactBook("Yaşıl Xəzinə", "Qorunan flora və fauna", "Şirvan Milli Parkı ceyranların ən böyük populyasiyasının qorunduğu təbii məkanlardan biridir.")),
        ChapterMeta(41, "Söz Ustaları", "Müşfiq, Vahabzadə və Müasirlər",
            ArtifactBook("Poetik Nəfəs", "XX əsr Azərbaycan poeziyası", "Mikayıl Müşfiq 'Yenə o bağ olaydı' şeiri ilə Azərbaycan poeziyasında səmimiyyət və musiqi ahənginin simvoluna çevrilib.")),
        ChapterMeta(42, "İdman və Qələbə", "Güləş, şahmat və olimpiya ruhu",
            ArtifactBook("Çempionlar Yurdu", "Bayrağı ucaldan iradə", "Azərbaycan şahmat və güləş məktəbi dünya arenalarında ölkəmizə onlarla qızıl medal qazandırıb.")),
        ChapterMeta(43, "Səma və Kosmos", "Astronomiya və müasir peyklər",
            ArtifactBook("Ulduzlu Üfüq", "Yerdən orbitə yüksəliş", "Azərbaycan kosmik sənayeyə malik ölkələr sırasındadır; peyklərimiz rabitə və müşahidə sahəsində mühüm rol oynayır.")),
        ChapterMeta(44, "Körpülər və Yollar", "Xudafərin və tarixi keçidlər",
            ArtifactBook("Xudafərin Körpüsü", "Araz üzərində daş əzəmət", "XI–XII əsrlərdə inşa edilmiş Xudafərin körpüləri memarlıq möhkəmliyi və tarixi əhəmiyyəti ilə seçilir.")),
        ChapterMeta(45, "Paytaxtın Müasir Üzü", "Alov Qüllələri və Heydər Əliyev Mərkəzi",
            ArtifactBook("Müasir Bakı", "Keçmişlə gələcəyin harmoniyası", "Bakının müasir simvolları olan Alov Qüllələri qədim Odlar Yurdu ənənəsini çağdaş memarlıq dili ilə birləşdirir.")),
        ChapterMeta(46, "Dənizçilik və Neft", "Neft Daşları və Xəzər kapitanları",
            ArtifactBook("Xəzər Şəhəri", "Dəniz üzərində polad dirəklər", "1949-cu ildə salınmış Neft Daşları dünyada açıq dənizdə inşa edilən ilk neft platforması şəhərciyi kimi tarixə düşüb.")),
        ChapterMeta(47, "Dilimizin Zənginliyi", "Söz yaradıcılığı və ahəng qanunu",
            ArtifactBook("Ana Dilim", "Azərbaycan dilinin musiqisi", "Ahəng qanunu Azərbaycan dilinə xüsusi axıcılıq və musiqili ritm bəxş edən əsas fonetik xüsusiyyətdir.")),
        ChapterMeta(48, "Müdrik Məsəllər", "Molla Nəsrəddin və lətifələr",
            ArtifactBook("Xalq Gülüşü", "İncə yumor və dərin məna", "Molla Nəsrəddin lətifələri əsrlər boyu yumor pərdəsi arxasında insanlara həyat dərsi və hikmət ötürmüşdür.")),
        ChapterMeta(49, "Zəfər Salnaməsi", "Birlik, iradə və qələbə ruhu",
            ArtifactBook("Zəfər Yolu", "Tarixi ədalətin təntənəsi", "Birlik və sarsılmaz iradə sayəsində xalqımız tarixi torpaqlarına qovuşdu və yeni quruculuq dövrünə qədəm qoydu.")),
        ChapterMeta(50, "Söz Dünyası Tacı", "Bütün biliklərin yekun xəzinəsi",
            ArtifactBook("Böyük Xəzinə", "50 bölümün qızıl tacı", "Təbriklər! Siz Söz Dünyasının əlli bölümünü fəth edərək Azərbaycanın tarixi, ədəbiyyatı, musiqisi və hikməti ilə dolu bütöv bir kitabxana topladınız."))
    )

    private val fiveLetterPool: List<ClueTemplate> = listOf(
        ClueTemplate(QuestionType.CLASSIC, "İnsanın doğulub boya-başa çatdığı müqəddəs ölkə", "VƏTƏN"),
        ClueTemplate(QuestionType.CLASSIC, "Gündüzlər səmanı işıqlandıran isti səma cismi", "GÜNƏŞ"),
        ClueTemplate(QuestionType.CLASSIC, "Baharda açan ətirli rəngbərəng bitki", "ÇİÇƏK"),
        ClueTemplate(QuestionType.CLASSIC, "Qaynar suyun havaya qalxan ağ tüstüsü", "BUXAR"),
        ClueTemplate(QuestionType.CLASSIC, "Böyük yaşayış məntəqəsi, çoxmərtəbəli binalar yeri", "ŞƏHƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Kağız üzərində yazı yazmaq üçün alət", "QƏLƏM"),
        ClueTemplate(QuestionType.CLASSIC, "Bilik və hekayələrin toplandığı vərəqli əsər", "KİTAB"),
        ClueTemplate(QuestionType.CLASSIC, "Zövq oxşayan, xoş təsir bağışlayan görünüş", "GÖZƏL"),
        ClueTemplate(QuestionType.CLASSIC, "Dağdan süzülüb gələn sərin təbii su mənbəyi", "BULAQ"),
        ClueTemplate(QuestionType.CLASSIC, "Zirvəsi uca relyefli əraziyə xas olan", "DAĞLI"),
        ClueTemplate(QuestionType.CLASSIC, "Günün ilk işıqlı vaxtı, sübh çağı", "SƏHƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Günəş batandan sonrakı gün vaxtı", "AXŞAM"),
        ClueTemplate(QuestionType.CLASSIC, "Quşların uçmasına kömək edən üzvü", "QANAD"),
        ClueTemplate(QuestionType.CLASSIC, "Buludlardan torpağa yağan damlalar", "YAĞIŞ"),
        ClueTemplate(QuestionType.CLASSIC, "Havanın yer səthi boyu əsməsi", "KÜLƏK"),
        ClueTemplate(QuestionType.CLASSIC, "Gəncə və Qarabağ bağlarının uca ağacı", "ÇİNAR"),
        ClueTemplate(QuestionType.CLASSIC, "Möhkəm gövdəli, qozalı meşə ağacı", "PALID"),
        ClueTemplate(QuestionType.CLASSIC, "Duzlu və geniş su hövzəsi", "DƏNİZ"),
        ClueTemplate(QuestionType.CLASSIC, "Bakının sahilində yerləşən böyük göl-dəniz", "XƏZƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Fotokamera və ya fırça ilə çəkilmiş görüntü", "ŞƏKİL"),
        ClueTemplate(QuestionType.CLASSIC, "Təbiətin oyandığı yaşıl il fəsli", "BAHAR"),
        ClueTemplate(QuestionType.CLASSIC, "Yarpaqların saraldığı məhsul fəsli", "PAYIZ"),
        ClueTemplate(QuestionType.CLASSIC, "Qışda ağ örpəyə bürünmüş dağ mənzərəsi", "QARLI"),
        ClueTemplate(QuestionType.CLASSIC, "Gecə səmasında parlayan uzaq işıq nöqtəsi", "ULDUZ"),
        ClueTemplate(QuestionType.CLASSIC, "Səmada üzən ağ və ya boz su buxarı kütləsi", "BULUD"),
        ClueTemplate(QuestionType.CLASSIC, "Yaşıl otlu və çiçəkli düzənlik", "ÇƏMƏN"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: '... acı olsa da, meyvəsi şirindir'", "SƏBİR"),
        ClueTemplate(QuestionType.CLASSIC, "Qəlblərdə yaşayan ümid və etiqad hissi", "İNANC"),
        ClueTemplate(QuestionType.CLASSIC, "İnsanın yaşadığı zaman və ömür yolu", "HƏYAT"),
        ClueTemplate(QuestionType.CLASSIC, "Üzərində yaşadığımız yer kürəsi", "DÜNYA"),
        ClueTemplate(QuestionType.CLASSIC, "Əcdadlardan bizə qalan mənəvi və maddi sərvət", "MİRAS"),
        ClueTemplate(QuestionType.CLASSIC, "Döyüşdə və ya yarışda əldə olunan böyük qələbə", "ZƏFƏR"),
        ClueTemplate(QuestionType.CLASSIC, "İlmə-ilmə toxunan naxışlı döşəmə örtüyü", "XALÇA"),
        ClueTemplate(QuestionType.CLASSIC, "Xalça və şəbəkə üzərində işlənən bəzək forması", "NAXIŞ"),
        ClueTemplate(QuestionType.CLASSIC, "Parlaq və hamar toxunmuş qədim ipək parça", "ATLAS"),
        ClueTemplate(QuestionType.CLASSIC, "Şeir yazan istedadlı qadın sənətkar", "ŞAİRƏ"),
        ClueTemplate(QuestionType.POEM, "Bədii şeirin hər bir ayrı sətri", "MİSRA"),
        ClueTemplate(QuestionType.POEM, "Füzuli yaradıcılığının əsas lirik şeir janrı", "QƏZƏL"),
        ClueTemplate(QuestionType.CLASSIC, "Klassik şairlərin şeirlər toplusu", "DİVAN"),
        ClueTemplate(QuestionType.POEM, "Aşıq poeziyasında dördlüklərdən ibarət janr", "QOŞMA"),
        ClueTemplate(QuestionType.CLASSIC, "UNESCO irsinə daxil edilmiş milli musiqi sənətimiz", "MUĞAM"),
        ClueTemplate(QuestionType.CLASSIC, "Xanəndələrin əlində tutduğu dəri zərb aləti", "QAVAL"),
        ClueTemplate(QuestionType.CLASSIC, "Çobanların çaldığı zərif nəfəs aləti", "TÜTƏK"),
        ClueTemplate(QuestionType.CLASSIC, "Şənliklərdə ucadan səslənən nəfəs aləti", "ZURNA"),
        ClueTemplate(QuestionType.POEM, "Musiqi ilə oxunan ahəngdar mahnı", "NƏĞMƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Rəsm, musiqi və memarlığı əhatə edən yaradıcılıq", "SƏNƏT"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Evin bərəkəti qapıdan gələn ...dadır'", "QONAQ"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Halal zəhmətlə qazanılan ... şirin olar'", "ÇÖRƏK"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Ağıl yaşda deyil, ...dədir' — elm və ...", "BİLİK"),
        ClueTemplate(QuestionType.IDIOM, "Hikmət: 'Keçmiş hadisələrdən düzgün ... almaq lazımdır'", "İBRƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Sübh çağı üfüqdə görünən zərif qızartı", "ŞƏFƏQ"),
        ClueTemplate(QuestionType.CLASSIC, "Dərin sakitlik və səssizlik halı", "SÜKUN"),
        ClueTemplate(QuestionType.IDIOM, "Deyim: 'İnsanın ən uca dəyəri onun şərəf və ...udur'", "NAMUS"),
        ClueTemplate(QuestionType.CLASSIC, "Qarabağ atlarının məşhur qızılı-qonur rəngi", "KƏHƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Su mənbəyi az olan geniş qumlu ərazi", "SƏHRA"),
        ClueTemplate(QuestionType.CLASSIC, "Hər hansı bölgəyə xas uzunmüddətli hava rejimi", "İQLİM"),
        ClueTemplate(QuestionType.CLASSIC, "Meşələrdə yaşayan zərif buynuzlu heyvan", "MARAL"),
        ClueTemplate(QuestionType.CLASSIC, "Uca göylərdə süzən iti gözlü yırtıcı quş", "ŞAHİN"),
        ClueTemplate(QuestionType.CLASSIC, "Dağlıq bölgələrdə yaşayan xallı çöl quşu", "TURAC"),
        ClueTemplate(QuestionType.CLASSIC, "Nəsildən-nəslə ötürülən milli adət və ...", "ƏNƏNƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Xəstələri sağaldan qədim həkim adı", "TƏBİB"),
        ClueTemplate(QuestionType.CLASSIC, "Bəstəkarın yaratdığı musiqi əsəri", "BƏSTƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Yaradılışda sirlər və incəliklər, məsələn şərq ...", "ƏSRAR"),
        ClueTemplate(QuestionType.CLASSIC, "Hökmdarların rəsmi yazılı müraciəti", "XİTAB"),
        ClueTemplate(QuestionType.CLASSIC, "Keçmişdən gələcəyə axan ölçü vahidi", "ZAMAN"),
        ClueTemplate(QuestionType.CLASSIC, "Hadisələrin baş verdiyi yer və mühit", "MƏKAN"),
        ClueTemplate(QuestionType.CLASSIC, "Tikilidə ağırlığı saxlayan daş və ya mərmər dayaq", "SÜTUN"),
        ClueTemplate(QuestionType.CLASSIC, "Döyüşçüləri qoruyan möhkəm dəmir geyim", "ZİREH"),
        ClueTemplate(QuestionType.CLASSIC, "Keçmişdə qalxan mənasında işlənən müdafiə aləti", "SİPƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Muğam sənətində dörd simli alət — qısa adı ...", "KAMAN")
    )

    private val sixLetterPool: List<ClueTemplate> = listOf(
        ClueTemplate(QuestionType.CLASSIC, "Dövlətimizin müstəqillik rəmzi olan üçrəngli simvol", "BAYRAQ"),
        ClueTemplate(QuestionType.CLASSIC, "Üzərində yaşadığımız doğma Vətən ...", "TORPAQ"),
        ClueTemplate(QuestionType.CLASSIC, "Qədim məscidlərin yanında ucalan hündür qüllə", "MİNARƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Şərq memarlığında yarımkürə formalı günbəz örtüyü", "GÜNBƏZ"),
        ClueTemplate(QuestionType.CLASSIC, "Şəkidə məşhur olan rəngli şüşəli taxta pəncərə sənəti", "ŞƏBƏKƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Şamaxı mərkəzli qədim tarixi Azərbaycan vilayəti", "ŞİRVAN"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'İradəli xalqın yolu həmişə ...yə aparar'", "QƏLƏBƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Tufandağı və qədim tarixi ilə tanınan şəhər", "QƏBƏLƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Uca qayalarda yuva quran güclü quş", "QARTAL"),
        ClueTemplate(QuestionType.CLASSIC, "Şirvan çöllərinin zərif və sürətli heyvanı", "CEYRAN"),
        ClueTemplate(QuestionType.CLASSIC, "Novruz süfrəsini bəzəyən yaşıl buğda cücərtisi", "SƏMƏNİ"),
        ClueTemplate(QuestionType.CLASSIC, "Çərşənbə axşamlarında qalanan bayram odu", "TONQAL"),
        ClueTemplate(QuestionType.CLASSIC, "Yazın və yeni günün rəmzi olan qədim bayram", "NOVRUZ"),
        ClueTemplate(QuestionType.CLASSIC, "Xalq qəhrəmanlığından bəhs edən böyük epik əsər", "DASTAN"),
        ClueTemplate(QuestionType.CLASSIC, "Muğam dəstgahı daxilində oxunan ritmik nəğmə", "TƏSNİF"),
        ClueTemplate(QuestionType.CLASSIC, "Şair və xanəndələrin toplaşdığı ədəbi yığıncaq", "MƏCLİS"),
        ClueTemplate(QuestionType.CLASSIC, "Gözəl səsi ilə məşhur olan yaz quşu", "BÜLBÜL"),
        ClueTemplate(QuestionType.CLASSIC, "Orta məktəbdə təhsil alan uşaq", "ŞAGİRD"),
        ClueTemplate(QuestionType.CLASSIC, "Ali məktəbdə oxuyan gənc", "TƏLƏBƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Dərsləri və qeydləri yazmaq üçün vərəqli ləvazimat", "DƏFTƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Hekayə və romanlar yaradan ədib", "YAZIÇI"),
        ClueTemplate(QuestionType.CLASSIC, "Elm və tərbiyə öyrənilən təhsil ocağı", "MƏKTƏB"),
        ClueTemplate(QuestionType.CLASSIC, "Boya və fırça ilə tablo çəkən sənətkar", "RƏSSAM"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Hər kəsin ...i öz çalışqanlığından asılıdır'", "QİSMƏT"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Böyüklərin hər sözündə dərin ... var'", "HİKMƏT"),
        ClueTemplate(QuestionType.IDIOM, "Deyim: 'Mərdlik və ... insanın ən uca keyfiyyətidir'", "QEYRƏT"),
        ClueTemplate(QuestionType.POEM, "Qaranlıq gecənin bitməsi: '... çəkilər, səhər açılar'", "ZÜLMƏT"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: '... kəsməyəni ağıllı söz kəsər'", "QILINC"),
        ClueTemplate(QuestionType.CLASSIC, "Döyüşçünü ox və zərbədən qoruyan silah", "QALXAN"),
        ClueTemplate(QuestionType.CLASSIC, "Milli geyimlərdə belə taxılan qədim iti silah", "XƏNCƏR"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: '...siz heç bir uğur əldə edilməz'", "ZƏHMƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Qarşılıqlı anlayış və mehriban münasibət göstəricisi", "HÖRMƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Ortaq dilə, tarixə və mədəniyyətə malik xalq", "MİLLƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Qanunları və sərhədləri olan suveren qurum", "DÖVLƏT"),
        ClueTemplate(QuestionType.CLASSIC, "İbadət edilən günbəzli və minarəli bina", "MƏSCİD"),
        ClueTemplate(QuestionType.CLASSIC, "Azərbaycanın yerləşdiyi uca dağlar regionu", "QAFQAZ"),
        ClueTemplate(QuestionType.CLASSIC, "Kəndlərdə meyvə və tərəvəz yetişdirilən bağ sahəsi", "BOSTAN"),
        ClueTemplate(QuestionType.CLASSIC, "Xəzərdə gəmi idarə edən dənizçi", "GƏMİÇİ"),
        ClueTemplate(QuestionType.CLASSIC, "Ağacların yaşıl tacı olan incə hissələri", "YARPAQ"),
        ClueTemplate(QuestionType.CLASSIC, "Şimala aid olan, məsələn ... küləklər", "ŞİMALİ"),
        ClueTemplate(QuestionType.CLASSIC, "İncəsənət, ədəbiyyat və təhsillə bağlı olan", "MƏDƏNİ"),
        ClueTemplate(QuestionType.CLASSIC, "Meyvə və çiçək şirəsindən hazırlanan sərin içki", "ŞƏRBƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Yazda açan ətirli ağ-sarı çiçək", "NƏRGİZ"),
        ClueTemplate(QuestionType.CLASSIC, "Yaşıl rəngli qiymətli daş (Göygölün rəngi kimi)", "ZÜMRÜD"),
        ClueTemplate(QuestionType.CLASSIC, "Dəniz dibində yaranan qırmızı qiymətli daş", "MƏRCAN"),
        ClueTemplate(QuestionType.POEM, "Poeziya nümunəsi: 'İnanıram sənə, mənim əziz ...'", "XALQIM"),
        ClueTemplate(QuestionType.CLASSIC, "Hər kəsə haqqını verən əsas mənəvi prinsip", "ƏDALƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Səmimi ürəkdən gələn rəftar; içi-dışı bir", "SƏMİMİ"),
        ClueTemplate(QuestionType.CLASSIC, "Dənizdə üzən və ya sahildə dayanan gəmi ünvanı", "SAHİLƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Gümüş rəngli və ya parıltılı görünüş", "GÜMÜŞÜ")
    )

    private val sevenLetterPool: List<ClueTemplate> = listOf(
        ClueTemplate(QuestionType.CLASSIC, "Suraxanıdakı əbədi alov məbədi", "ATƏŞGAH"),
        ClueTemplate(QuestionType.CLASSIC, "Ölkəmizin tarixini qoruyan qədim müdafiə tikililəri", "QALALAR"),
        ClueTemplate(QuestionType.CLASSIC, "Ağızdan-ağıza keçən maraqlı keçmiş hekayəsi", "RƏVAYƏT"),
        ClueTemplate(QuestionType.IDIOM, "Böyüklərin verdiyi ibrətli öyüd və tövsiyə", "NƏSİHƏT"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Keçmişini unutmayan xalqın parlaq ...i var'", "GƏLƏCƏK"),
        ClueTemplate(QuestionType.CLASSIC, "Yeni yerləri görmək üçün edilən maraqlı səfər", "SƏYAHƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Közlə qaynadılan ənənəvi çay cihazı", "SAMOVAR"),
        ClueTemplate(QuestionType.CLASSIC, "Qoz və şərbətlə hazırlanan Novruz şirniyyatı", "PAXLAVA"),
        ClueTemplate(QuestionType.CLASSIC, "Gəmilərdə çalışan cəsur Xəzər əməkçisi", "DƏNİZÇİ"),
        ClueTemplate(QuestionType.CLASSIC, "Vətən uğrunda mərdlik göstərən qəhrəmanlar", "İGİDLƏR"),
        ClueTemplate(QuestionType.POEM, "Şeir misrası: 'Qəlbdə çiçək açan işıqlı ...'", "ARZULAR"),
        ClueTemplate(QuestionType.CLASSIC, "Muğam dəstgahlarını ustalıqla oxuyan sənətkar", "XANƏNDƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Dörd simli zərif Azərbaycan musiqi aləti", "KAMANÇA"),
        ClueTemplate(QuestionType.CLASSIC, "Xalq çalğı alətlərində ifa edən musiqiçi", "SAZƏNDƏ"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Həqiqi ... qızıldan qiymətlidir'", "DOSTLUQ"),
        ClueTemplate(QuestionType.CLASSIC, "Vəfalı olmaq, sözünə və əməlinə sadiq qalmaq", "SƏDAQƏT"),
        ClueTemplate(QuestionType.POEM, "Sabaha işıq saçan xoşbəxt gözləntilər", "ÜMİDLƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Qalib gələnə təqdim olunan dəyərli hədiyyə", "MÜKAFAT"),
        ClueTemplate(QuestionType.POEM, "Musiqinin və şeirin insanda oyatdığı zərif duyğular", "HİSSLƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Şuşa, Ağdam və Laçını birləşdirən dilbər diyar", "QARABAĞ"),
        ClueTemplate(QuestionType.CLASSIC, "Qubadan Lənkərana uzanan yaşıl ağaclıqlar", "MEŞƏLƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Qobustandakı qədim rəsmləri saxlayan sərt daşlar", "QAYALAR"),
        ClueTemplate(QuestionType.POEM, "Səməd Vurğun və Müşfiqin yaratdığı nəzm əsərləri", "ŞEİRLƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Ana dilimizin zəngin lüğətini təşkil edən kəlmələr", "SÖZLƏRİ"),
        ClueTemplate(QuestionType.CLASSIC, "Yazıçıların qələmindən çıxan qiymətli kitablar", "ƏSƏRLƏR"),
        ClueTemplate(QuestionType.POEM, "Himnimizdə və şeirlərdə əziz tutulan doğma yurd", "VƏTƏNİM"),
        ClueTemplate(QuestionType.POEM, "Nizami misralarının dərin fəlsəfi məzmunu", "MƏNALAR"),
        ClueTemplate(QuestionType.CLASSIC, "Keçmiş ədəbiyyatda qısa ibrətamiz nəsr əsəri", "HEKAYƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Söz sənətini yaradan yazıçı və şairlər", "ƏDİBLƏR"),
        ClueTemplate(QuestionType.POEM, "Səməd Vurğunun misrası: 'El bilir ki, sən mənimsən, doğma ...'", "DİYARIM"),
        ClueTemplate(QuestionType.CLASSIC, "Gənclərə bilik və tərbiyə öyrədən müqəddəs peşə", "MÜƏLLİM"),
        ClueTemplate(QuestionType.CLASSIC, "Yarışda birinci yerə çıxan idmançı", "ÇEMPİON"),
        ClueTemplate(QuestionType.CLASSIC, "Səmada uçan sürətli nəqliyyat vasitəsi", "TƏYYARƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Biliyi yoxlamaq üçün keçirilən sınaq", "İMTAHAN"),
        ClueTemplate(QuestionType.CLASSIC, "İctimaiyyətə və cəmiyyətə aid olan", "İCTİMAİ"),
        ClueTemplate(QuestionType.CLASSIC, "Yazda meşələrdə açan ətirli bənövşəyi gül", "BƏNÖVŞƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Çiçəkdən-çiçəyə qonan əlvan qanadlı böcək", "KƏPƏNƏK"),
        ClueTemplate(QuestionType.CLASSIC, "İlmə-ilmə sənət yaradan bacarıqlı sənətkar", "XALÇAÇI"),
        ClueTemplate(QuestionType.CLASSIC, "Bakının və Atəşgahın yerləşdiyi yarımada", "ABŞERON"),
        ClueTemplate(QuestionType.CLASSIC, "Nizami yurdu olan qədim şəhərin sakini", "GƏNCƏLİ"),
        ClueTemplate(QuestionType.CLASSIC, "Süfrələrimizdə halallıq və bolluq rəmzi", "BƏRƏKƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Qorxu bilmədən irəli atılmaq xüsusiyyəti", "CƏSARƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Hər bir xalqın ən müqəddəs haqqı və müstəqilliyi", "AZADLIQ"),
        ClueTemplate(QuestionType.IDIOM, "Atalar sözü: 'Doğruluq və ... hər zaman qalib gəlir'", "HƏQİQƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Cəsurluq, kişilik və səxavət xüsusiyyəti", "MƏRDLİK"),
        ClueTemplate(QuestionType.CLASSIC, "Eyni ailənin mehriban oğul övladı (məsələn, böyük ...)", "QARDAŞI"),
        ClueTemplate(QuestionType.CLASSIC, "Eyni ocağın mehriban qız övladları", "BACILAR"),
        ClueTemplate(QuestionType.CLASSIC, "Ən yaxın doğmalarımız: ata, ana və biz", "AİLƏMİZ"),
        ClueTemplate(QuestionType.CLASSIC, "İnsanlara qarşı göstərilən incə rəftar və mədəniyyət", "NƏZAKƏT"),
        ClueTemplate(QuestionType.CLASSIC, "Dərslərini yaxşı oxuyan savadlı şagird", "BİLİKLİ"),
        ClueTemplate(QuestionType.CLASSIC, "Ağılda doğulan dərin fikir və ideya", "DÜŞÜNCƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Minilliklər boyu toplanmış keçmiş yaddaşımız", "TARİXİM"),
        ClueTemplate(QuestionType.CLASSIC, "Uca dağların ən yüksək nöqtəsində", "ZİRVƏDƏ"),
        ClueTemplate(QuestionType.POEM, "Poeziya səsi: 'Qartal kimi qanad açdım uca ...'", "DAĞLARA"),
        ClueTemplate(QuestionType.CLASSIC, "Xəzərin qumlu sahilində dincələrkən", "SAHİLDƏ"),
        ClueTemplate(QuestionType.CLASSIC, "Uzaq limanlara üzən böyük dəniz nəqliyyatı", "GƏMİLƏR"),
        ClueTemplate(QuestionType.CLASSIC, "Küləkli havada Xəzərin mavi suları kimi", "DALĞALI"),
        ClueTemplate(QuestionType.CLASSIC, "Hər yanı yaşıl otlarla örtülü olan", "ÇƏMƏNLİ")
    )

    fun getAllExtendedMetas(): List<ChapterMeta> = chapterThemes

    fun buildRawTemplatesAsItems(chapterId: Int, stageId: Int): List<QuestionItem> {
        val letterCount = when (stageId) {
            1 -> 5
            2 -> 7
            3 -> 6
            4 -> 5
            else -> 7
        }
        val pool = when (letterCount) {
            5 -> fiveLetterPool
            6 -> sixLetterPool
            else -> sevenLetterPool
        }
        val count = 7
        val seed = (chapterId * 13 + stageId * 7) % pool.size
        val step = if (chapterId % 2 == 0) 3 else 5
        val picked = LinkedHashSet<ClueTemplate>(count)
        var cursor = seed
        var safety = 0
        while (picked.size < count && safety < pool.size * 3) {
            val candidate = pool[cursor % pool.size]
            if (AzLocale.isValidAnswer(candidate.answer, letterCount)) {
                picked.add(candidate)
            }
            cursor += step
            safety++
        }
        return picked.mapIndexed { idx, template ->
            QuestionItem(
                id = idx + 1,
                type = template.type,
                question = template.question,
                answer = AzLocale.upper(template.answer)
            )
        }
    }

    fun buildStage(chapterId: Int, stageId: Int): StageData {
        // Every even chapter's Stage 5 mixes 5..7 letter lengths + Azerbaijani specialties & helperHints
        if (stageId == 5 && chapterId % 2 == 0) {
            return buildMixedSpecialtyStage(chapterId, stageId)
        }

        val (letterCount, difficulty) = when (stageId) {
            1 -> 5 to StageDifficulty.EASY
            2 -> 7 to StageDifficulty.HARD
            3 -> 6 to StageDifficulty.EASY
            4 -> 5 to StageDifficulty.HARD
            else -> 7 to StageDifficulty.EASY
        }

        val baseItems = buildRawTemplatesAsItems(chapterId, stageId)
        // Rotate 1 specialty question (Synonym/Antonym/PoemComplete/Dialect) matching letterCount
        val specialtyMatch = (WordInsightsBank.SYNONYM_AND_ANTONYM_POOL +
            WordInsightsBank.PUBLIC_DOMAIN_POEM_COMPLETIONS +
            WordInsightsBank.DIALECT_AND_REGIONAL_POOL)
            .filter { AzLocale.isValidAnswer(it.answer, letterCount) }
        val existingAnswers = baseItems.map { AzLocale.upper(it.answer) }.toMutableSet()
        val chosenSpec = specialtyMatch.indices
            .map { specialtyMatch[(chapterId * 3 + stageId + it) % specialtyMatch.size] }
            .firstOrNull { AzLocale.upper(it.answer) !in existingAnswers }

        val merged = if (chosenSpec != null && baseItems.isNotEmpty()) {
            baseItems.dropLast(1) + chosenSpec.copy(id = baseItems.size)
        } else {
            baseItems
        }

        val enriched = merged.mapIndexed { idx, item ->
            val ans = AzLocale.upper(item.answer)
            val hint = item.helperHint ?: if (difficulty == StageDifficulty.HARD && idx % 2 == 0) {
                buildHelperCondition(ans)
            } else null
            item.copy(
                answer = ans,
                helperHint = hint,
                wordInfo = WordInsightsBank.getWordInfo(item)
            )
        }

        return StageData(
            stageId = stageId,
            letterCount = letterCount,
            difficulty = difficulty,
            questions = enriched,
            isMixedLength = false
        )
    }

    private fun buildMixedSpecialtyStage(chapterId: Int, stageId: Int): StageData {
        val specialtyPool = (WordInsightsBank.SYNONYM_AND_ANTONYM_POOL +
            WordInsightsBank.PUBLIC_DOMAIN_POEM_COMPLETIONS +
            WordInsightsBank.DIALECT_AND_REGIONAL_POOL)
            .filter { AzLocale.isValidAnswer(it.answer, it.answer.length) && it.answer.length in 5..7 }

        val picked = ArrayList<QuestionItem>(7)
        val seen = HashSet<String>()
        val start = (chapterId * 5) % specialtyPool.size
        for (i in specialtyPool.indices) {
            val candidate = specialtyPool[(start + i) % specialtyPool.size]
            val ans = AzLocale.upper(candidate.answer)
            if (seen.add(ans)) {
                picked.add(
                    candidate.copy(
                        id = picked.size + 1,
                        answer = ans,
                        helperHint = candidate.helperHint ?: buildHelperCondition(ans),
                        wordInfo = WordInsightsBank.getWordInfo(candidate)
                    )
                )
            }
            if (picked.size >= 5) break
        }
        // Top up to 7 with 5/6/7-letter classics for length diversity
        val extraPool = (fiveLetterPool + sixLetterPool + sevenLetterPool)
        val exStart = (chapterId * 11) % extraPool.size
        for (i in extraPool.indices) {
            if (picked.size >= 7) break
            val tpl = extraPool[(exStart + i * 3) % extraPool.size]
            val ans = AzLocale.upper(tpl.answer)
            if (ans.length in 5..7 && AzLocale.isValidAnswer(ans, ans.length) && seen.add(ans)) {
                val item = QuestionItem(
                    id = picked.size + 1,
                    type = tpl.type,
                    question = tpl.question,
                    answer = ans
                )
                picked.add(
                    item.copy(
                        helperHint = buildHelperCondition(ans),
                        wordInfo = WordInsightsBank.getWordInfo(item)
                    )
                )
            }
        }

        return StageData(
            stageId = stageId,
            letterCount = picked.maxOfOrNull { it.answer.length } ?: 7,
            difficulty = StageDifficulty.EASY,
            questions = picked,
            isMixedLength = true
        )
    }

    private fun buildHelperCondition(answer: String): String {
        val special = answer.firstOrNull { it in WordInsightsBank.SPECIAL_LETTERS }
        return if (special != null) {
            "${answer.length} hərf • Bu cavabda '$special' hərfi var"
        } else {
            "${answer.length} hərf • Söz '${answer.first()}' hərfi ilə başlayır"
        }
    }
}
