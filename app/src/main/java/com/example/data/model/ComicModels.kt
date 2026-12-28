package com.example.data.model

import androidx.annotation.DrawableRes

enum class ComicGenre(val label: String) {
    ALL("All"),
    NOIR("Noir"),
    SCI_FI("Sci-Fi"),
    FANTASY("Fantasy"),
    ACTION("Action"),
    MYSTERY("Mystery"),
    HORROR("Horror"),
    SLICE_OF_LIFE("Slice of Life"),
    ANTHOLOGY("Anthology")
}

enum class LicenseType(val label: String, val shortLabel: String) {
    PUBLIC_DOMAIN("Public Domain Archive", "PD"),
    CREATIVE_COMMONS("Creative Commons CC BY-NC", "CC-BY"),
    CREATOR_FREE("Creator Free Edition", "FREE"),
    FREE_ISSUE_ONE("Free Debut Issue", "CH #1")
}

enum class ComicFormat(val label: String) {
    SINGLE_ISSUE("Single Issue"),
    TRADE_PAPERBACK("Trade Paperback"),
    WEBTOON_STRIP("Vertical Strip")
}

enum class AgeRating(val code: String, val label: String) {
    ALL_AGES("E", "All Ages"),
    TEEN("T", "Teen 13+"),
    TEEN_PLUS("T+", "Teen+ 15+"),
    MATURE("M", "Mature 17+")
}

enum class CoverMotif {
    NEON_NOIR_PHOTO,
    STARBOUND_PHOTO,
    SOLSTICE_PHOTO,
    IRON_RONIN_PHOTO,
    ARCTIC_SIGNAL,
    CLOCKWORK_MANOR,
    MIDNIGHT_DINER,
    PULP_SKY_ACE,
    HARBOR_GHOST,
    MECHA_GARAGE
}

enum class PageLayout {
    SPLASH,
    TWO_TIER,
    THREE_PANEL_ACTION,
    FOUR_GRID,
    WIDE_CINEMATIC
}

enum class BubbleTail {
    LEFT,
    RIGHT,
    NONE
}

data class SpeechBubbleData(
    val speaker: String,
    val text: String,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.25f,
    val tail: BubbleTail = BubbleTail.LEFT,
    val isThought: Boolean = false
)

data class SfxCallout(
    val text: String,
    val xFraction: Float,
    val yFraction: Float,
    val rotation: Float = -10f,
    val colorHex: Long = 0xFFD92B2B
)

data class ComicPanelData(
    val sceneMotif: String,
    val caption: String? = null,
    val isAmberCaption: Boolean = true,
    val bubbles: List<SpeechBubbleData> = emptyList(),
    val sfx: SfxCallout? = null,
    val paletteTop: Long = 0xFF1B2335,
    val paletteBottom: Long = 0xFF0D111C,
    val paletteAccent: Long = 0xFF3AD8F5,
    val cropOffsetX: Float = 0.5f,
    val cropOffsetY: Float = 0.5f,
    val cropScale: Float = 1.2f,
    val useCoverArt: Boolean = false
)

data class ComicPage(
    val pageNumber: Int,
    val layout: PageLayout,
    val pagePaperHex: Long = 0xFFFBF6EA,
    val panels: List<ComicPanelData>
)

data class ComicIssue(
    val issueId: String,
    val comicId: String,
    val number: Int,
    val title: String,
    val releaseDate: String,
    val pageCount: Int,
    val fileSizeMb: Double,
    val pages: List<ComicPage>
)

data class ComicBook(
    val id: String,
    val title: String,
    val subtitle: String,
    val issueLabel: String,
    val publisher: String,
    val writer: String,
    val artist: String,
    val colorist: String,
    val letterer: String,
    val releaseDate: String,
    val pageCount: Int,
    val fileSizeMb: Double,
    val isbn: String,
    val sku: String,
    val originalMsrp: Double,
    val rating: Float,
    val ratingCount: Int,
    val readCountLabel: String,
    val popularityScore: Int,
    val genre: ComicGenre,
    val licenseType: LicenseType,
    val format: ComicFormat,
    val ageRating: AgeRating,
    val synopsis: String,
    val tags: List<String>,
    val isFeatured: Boolean = false,
    val isStaffPick: Boolean = false,
    val isTrending: Boolean = false,
    val isNewRelease: Boolean = false,
    val trendRank: Int? = null,
    @DrawableRes val coverResId: Int? = null,
    val coverMotif: CoverMotif,
    val coverPrimaryHex: Long,
    val coverAccentHex: Long,
    val ratingDistribution: List<Float>, // 5-star to 1-star fractions
    val issues: List<ComicIssue>
)

enum class SortOption(val label: String) {
    POPULAR("Most Popular"),
    RATING("Highest Rated"),
    NEWEST("Newest First"),
    PAGES("Most Pages"),
    TITLE_AZ("Title A–Z")
}

data class OrderReceiptItem(
    val comicId: String,
    val title: String,
    val issueLabel: String,
    val sku: String,
    val publisher: String,
    val originalMsrp: Double,
    val licenseShort: String
)

data class PublisherInfo(
    val name: String,
    val tagline: String,
    val accentHex: Long,
    val titleCount: Int
)
