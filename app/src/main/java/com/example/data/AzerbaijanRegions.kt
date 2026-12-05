package com.example.data

data class AzerbaijanMapRegion(
    val id: String,
    val name: String,
    val subtitle: String,
    val chapterRange: IntRange,
    val normX: Float,
    val normY: Float,
    val radiusFactor: Float
)

object AzerbaijanRegions {

    val ALL_REGIONS: List<AzerbaijanMapRegion> = listOf(
        AzerbaijanMapRegion(
            id = "naxcivan",
            name = "Naxçıvan",
            subtitle = "Əcəmi memarlığı və Əlincə",
            chapterRange = 11..15,
            normX = 0.21f,
            normY = 0.77f,
            radiusFactor = 0.085f
        ),
        AzerbaijanMapRegion(
            id = "qarabag",
            name = "Qarabağ & Şuşa",
            subtitle = "Muğam, Xarıbülbül, Zəfər",
            chapterRange = 41..50,
            normX = 0.34f,
            normY = 0.62f,
            radiusFactor = 0.10f
        ),
        AzerbaijanMapRegion(
            id = "gence",
            name = "Gəncə & Göygöl",
            subtitle = "Nizami yurdu və Göygöl",
            chapterRange = 21..25,
            normX = 0.30f,
            normY = 0.39f,
            radiusFactor = 0.09f
        ),
        AzerbaijanMapRegion(
            id = "seki",
            name = "Şəki & Qax",
            subtitle = "Xan Sarayı, şəbəkə, halva",
            chapterRange = 6..10,
            normX = 0.36f,
            normY = 0.22f,
            radiusFactor = 0.085f
        ),
        AzerbaijanMapRegion(
            id = "quba",
            name = "Quba & Xınalıq",
            subtitle = "Şahdağ və uca kəndlər",
            chapterRange = 16..20,
            normX = 0.56f,
            normY = 0.18f,
            radiusFactor = 0.085f
        ),
        AzerbaijanMapRegion(
            id = "lahic",
            name = "Lahıc & Şamaxı",
            subtitle = "Misgərlik və Şirvan irsi",
            chapterRange = 26..30,
            normX = 0.52f,
            normY = 0.36f,
            radiusFactor = 0.085f
        ),
        AzerbaijanMapRegion(
            id = "aran",
            name = "Göyçay & Aran",
            subtitle = "Nar bağları və Kür-Araz",
            chapterRange = 31..35,
            normX = 0.51f,
            normY = 0.54f,
            radiusFactor = 0.09f
        ),
        AzerbaijanMapRegion(
            id = "lenkeran",
            name = "Lənkəran & Talış",
            subtitle = "Hirkan meşələri və çay",
            chapterRange = 36..40,
            normX = 0.61f,
            normY = 0.78f,
            radiusFactor = 0.085f
        ),
        AzerbaijanMapRegion(
            id = "baki",
            name = "Bakı & Abşeron",
            subtitle = "İçərişəhər, Alov Qüllələri",
            chapterRange = 1..5,
            normX = 0.77f,
            normY = 0.43f,
            radiusFactor = 0.105f
        )
    )

    fun regionForChapter(chapterId: Int): AzerbaijanMapRegion {
        return ALL_REGIONS.firstOrNull { chapterId in it.chapterRange } ?: ALL_REGIONS.last()
    }
}
