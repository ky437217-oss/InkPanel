package com.example.data.catalog

import com.example.R
import com.example.data.local.ReviewEntity
import com.example.data.model.AgeRating
import com.example.data.model.ComicBook
import com.example.data.model.ComicFormat
import com.example.data.model.ComicGenre
import com.example.data.model.ComicIssue
import com.example.data.model.CoverMotif
import com.example.data.model.LicenseType
import com.example.data.model.PublisherInfo

object ComicCatalog {

    val comics: List<ComicBook> by lazy {
        listOf(
            ComicBook(
                id = "razors_edge",
                title = "Razor's Edge: Rain Circuit",
                subtitle = "A Neon Noir Detective Mystery",
                issueLabel = "Vol. 1 • #01–03",
                publisher = "Redline Editions",
                writer = "Hector Morales",
                artist = "Kenji Takahashi",
                colorist = "Nadia Osei",
                letterer = "Samir Patel",
                releaseDate = "Dec 18, 2026",
                pageCount = 18,
                fileSizeMb = 24.6,
                isbn = "978-1-96042-011-4",
                sku = "RL-RE-001-DIG",
                originalMsrp = 4.99,
                rating = 4.9f,
                ratingCount = 1284,
                readCountLabel = "48.2K reads",
                popularityScore = 99,
                genre = ComicGenre.NOIR,
                licenseType = LicenseType.CREATOR_FREE,
                format = ComicFormat.SINGLE_ISSUE,
                ageRating = AgeRating.MATURE,
                synopsis = "When a dead courier's keycard wakes up beneath Synth Ramen in Sector 9, disgraced inspector Cole Vance has until dawn to stop Club 21 from auctioning the city's memory vault.",
                tags = listOf("Cyberpunk", "Detective", "Rainy City", "Complete Arc"),
                isFeatured = true,
                isStaffPick = true,
                isTrending = true,
                isNewRelease = true,
                trendRank = 1,
                coverResId = R.drawable.img_comic_neon_noir_1798449834445,
                coverMotif = CoverMotif.NEON_NOIR_PHOTO,
                coverPrimaryHex = 0xFF0E1726,
                coverAccentHex = 0xFF2DE2E6,
                ratingDistribution = listOf(0.84f, 0.11f, 0.03f, 0.01f, 0.01f),
                issues = listOf(
                    ComicIssue("re_1", "razors_edge", 1, "Rain Circuit", "Dec 04, 2026", 6, 8.2, ComicStoryScripts.buildNeonNoirPages(1)),
                    ComicIssue("re_2", "razors_edge", 2, "Neon Underpass", "Dec 11, 2026", 6, 8.1, ComicStoryScripts.buildNeonNoirPages(2)),
                    ComicIssue("re_3", "razors_edge", 3, "Glass Harbor", "Dec 18, 2026", 6, 8.3, ComicStoryScripts.buildNeonNoirPages(3))
                )
            ),
            ComicBook(
                id = "starbound_halcyon",
                title = "Starbound: Beyond Halcyon",
                subtitle = "Retro-Futuristic Space Opera",
                issueLabel = "Issue #01–03",
                publisher = "Meridian Comics",
                writer = "Claire Moreau",
                artist = "Tomasz Zielinski",
                colorist = "Mina Cho",
                letterer = "Leo Grant",
                releaseDate = "Dec 12, 2026",
                pageCount = 18,
                fileSizeMb = 29.4,
                isbn = "978-1-96042-024-4",
                sku = "MC-SB-001-DIG",
                originalMsrp = 3.99,
                rating = 4.8f,
                ratingCount = 962,
                readCountLabel = "36.7K reads",
                popularityScore = 95,
                genre = ComicGenre.SCI_FI,
                licenseType = LicenseType.CREATIVE_COMMONS,
                format = ComicFormat.SINGLE_ISSUE,
                ageRating = AgeRating.TEEN,
                synopsis = "Stranded on a terracotta canyon ridge beneath the cobalt rings of Halcyon-4, surveyor Kora Lin discovers an ancient brass vessel transmitting a welcome beacon four centuries too early.",
                tags = listOf("Space Opera", "Ligne Claire", "Exploration", "CC BY-NC"),
                isStaffPick = true,
                isTrending = true,
                isNewRelease = true,
                trendRank = 2,
                coverResId = R.drawable.img_comic_starbound_1798449834116,
                coverMotif = CoverMotif.STARBOUND_PHOTO,
                coverPrimaryHex = 0xFF132D52,
                coverAccentHex = 0xFFE07A3F,
                ratingDistribution = listOf(0.79f, 0.14f, 0.04f, 0.02f, 0.01f),
                issues = listOf(
                    ComicIssue("sb_1", "starbound_halcyon", 1, "Outer Survey", "Nov 28, 2026", 6, 9.8, ComicStoryScripts.buildStarboundPages(1)),
                    ComicIssue("sb_2", "starbound_halcyon", 2, "The Second Ring", "Dec 05, 2026", 6, 9.9, ComicStoryScripts.buildStarboundPages(2)),
                    ComicIssue("sb_3", "starbound_halcyon", 3, "Brass Leviathan", "Dec 12, 2026", 6, 9.7, ComicStoryScripts.buildStarboundPages(3))
                )
            ),
            ComicBook(
                id = "solstice_keep",
                title = "Solstice Keep",
                subtitle = "The Lantern Bridge Chronicles",
                issueLabel = "Book One • #01–02",
                publisher = "Paper Lantern Studio",
                writer = "Anika Verma",
                artist = "Rowan Blake",
                colorist = "Rowan Blake",
                letterer = "Hannah Lind",
                releaseDate = "Nov 30, 2026",
                pageCount = 10,
                fileSizeMb = 21.0,
                isbn = "978-1-96042-039-8",
                sku = "PL-SK-001-DIG",
                originalMsrp = 5.99,
                rating = 4.9f,
                ratingCount = 1540,
                readCountLabel = "61.4K reads",
                popularityScore = 97,
                genre = ComicGenre.FANTASY,
                licenseType = LicenseType.CREATIVE_COMMONS,
                format = ComicFormat.TRADE_PAPERBACK,
                ageRating = AgeRating.ALL_AGES,
                synopsis = "Once every hundredth autumn, the floating citadel lowers its mossy bridge. Armed with a brass lantern and stubborn hope, young Tamsin climbs to reclaim the forgotten solstice bell.",
                tags = listOf("High Fantasy", "Watercolor", "All Ages", "Award Winner"),
                isStaffPick = true,
                isTrending = true,
                trendRank = 3,
                coverResId = R.drawable.img_comic_solstice_1798449834570,
                coverMotif = CoverMotif.SOLSTICE_PHOTO,
                coverPrimaryHex = 0xFF3E5E78,
                coverAccentHex = 0xFFF4C95D,
                ratingDistribution = listOf(0.87f, 0.09f, 0.02f, 0.01f, 0.01f),
                issues = listOf(
                    ComicIssue("sk_1", "solstice_keep", 1, "The Lantern Bridge", "Nov 15, 2026", 5, 10.6, ComicStoryScripts.buildSolsticePages(1)),
                    ComicIssue("sk_2", "solstice_keep", 2, "The Bell of Mist", "Nov 30, 2026", 5, 10.4, ComicStoryScripts.buildSolsticePages(2))
                )
            ),
            ComicBook(
                id = "iron_ronin",
                title = "Iron Ronin: Ash Bridge",
                subtitle = "Sumi-e Samurai Graphic Novel",
                issueLabel = "Scroll #01–02",
                publisher = "Ironclad Press",
                writer = "Daiki Sato",
                artist = "Daiki Sato",
                colorist = "Mei-Ling Wu",
                letterer = "Gabe Ortiz",
                releaseDate = "Dec 21, 2026",
                pageCount = 10,
                fileSizeMb = 19.8,
                isbn = "978-1-96042-048-0",
                sku = "IC-IR-001-DIG",
                originalMsrp = 4.99,
                rating = 4.8f,
                ratingCount = 815,
                readCountLabel = "29.9K reads",
                popularityScore = 93,
                genre = ComicGenre.ACTION,
                licenseType = LicenseType.FREE_ISSUE_ONE,
                format = ComicFormat.SINGLE_ISSUE,
                ageRating = AgeRating.TEEN_PLUS,
                synopsis = "Exiled from the crimson citadel, lone ronin Kuroda guards the wooden crossing at Kiri Valley—facing twelve spears with an unblemished promise painted in ink and ash.",
                tags = listOf("Samurai", "Sumi-e Ink", "Martial Arts", "High Action"),
                isStaffPick = true,
                isTrending = true,
                isNewRelease = true,
                trendRank = 4,
                coverResId = R.drawable.img_comic_iron_ronin_1798449834764,
                coverMotif = CoverMotif.IRON_RONIN_PHOTO,
                coverPrimaryHex = 0xFF421916,
                coverAccentHex = 0xFFD92B2B,
                ratingDistribution = listOf(0.80f, 0.13f, 0.04f, 0.02f, 0.01f),
                issues = listOf(
                    ComicIssue("ir_1", "iron_ronin", 1, "Six Petals", "Dec 07, 2026", 5, 9.9, ComicStoryScripts.buildRoninPages(1)),
                    ComicIssue("ir_2", "iron_ronin", 2, "Vermilion Crossing", "Dec 21, 2026", 5, 9.9, ComicStoryScripts.buildRoninPages(2))
                )
            ),
            ComicBook(
                id = "arctic_signal",
                title = "Station Borealis",
                subtitle = "A Polar Horror Anthology",
                issueLabel = "Issue #01",
                publisher = "Valkyrie Archive",
                writer = "Freja Holm",
                artist = "Mateo Alvarez",
                colorist = "Soren Vik",
                letterer = "Beth Harper",
                releaseDate = "Dec 09, 2026",
                pageCount = 4,
                fileSizeMb = 14.2,
                isbn = "978-1-96042-052-7",
                sku = "VA-SB-001-DIG",
                originalMsrp = 3.99,
                rating = 4.6f,
                ratingCount = 412,
                readCountLabel = "15.8K reads",
                popularityScore = 84,
                genre = ComicGenre.HORROR,
                licenseType = LicenseType.CREATOR_FREE,
                format = ComicFormat.SINGLE_ISSUE,
                ageRating = AgeRating.MATURE,
                synopsis = "During the sixty-day polar night, radio operator Ingrid picks up a Morse distress call from a weather station abandoned in 1978—repeating her own voice.",
                tags = listOf("Arctic", "Slow Burn", "Mystery Horror"),
                isTrending = true,
                isNewRelease = true,
                trendRank = 5,
                coverMotif = CoverMotif.ARCTIC_SIGNAL,
                coverPrimaryHex = 0xFF0C2233,
                coverAccentHex = 0xFF64DFDF,
                ratingDistribution = listOf(0.70f, 0.19f, 0.07f, 0.03f, 0.01f),
                issues = listOf(
                    ComicIssue(
                        "as_1", "arctic_signal", 1, "Zero Horizon", "Dec 09, 2026", 4, 14.2,
                        ComicStoryScripts.buildGenericStoryPages(
                            "79° NORTH  •  POLAR NIGHT DAY 44", "Ingrid", "The shortwave dial froze on frequency 44.2.",
                            0xFF0E2C42, 0xFF08141E, 0xFF64DFDF, true, "CRACKLE!"
                        )
                    )
                )
            ),
            ComicBook(
                id = "clockwork_manor",
                title = "The Clockwork Manor",
                subtitle = "Golden Age Detective Revival",
                issueLabel = "Restored #14",
                publisher = "Valkyrie Archive",
                writer = "Arthur Pendelton (1948)",
                artist = "Eleanor Voss (1948)",
                colorist = "Archive Remaster",
                letterer = "Archive Remaster",
                releaseDate = "Oct 22, 2026",
                pageCount = 4,
                fileSizeMb = 11.5,
                isbn = "978-1-96042-061-9",
                sku = "VA-CM-014-PD",
                originalMsrp = 2.99,
                rating = 4.5f,
                ratingCount = 638,
                readCountLabel = "22.1K reads",
                popularityScore = 79,
                genre = ComicGenre.MYSTERY,
                licenseType = LicenseType.PUBLIC_DOMAIN,
                format = ComicFormat.SINGLE_ISSUE,
                ageRating = AgeRating.ALL_AGES,
                synopsis = "Digitally restored from original 1948 newsprint plates. When an eccentric horologist vanishes inside a locked pendulum tower, journalist Dotty Hayes follows the ticking gears.",
                tags = listOf("Public Domain", "Vintage 1948", "Whodunit"),
                coverMotif = CoverMotif.CLOCKWORK_MANOR,
                coverPrimaryHex = 0xFF2B201A,
                coverAccentHex = 0xFFE9B44C,
                ratingDistribution = listOf(0.66f, 0.22f, 0.08f, 0.03f, 0.01f),
                issues = listOf(
                    ComicIssue(
                        "cm_1", "clockwork_manor", 14, "Thirteenth Chime", "Oct 22, 2026", 4, 11.5,
                        ComicStoryScripts.buildGenericStoryPages(
                            "BLACKWOOD ESTATE  •  1948", "Dotty", "Nobody winds a dead man's grandfather clock.",
                            0xFF3E2B1E, 0xFF1A120E, 0xFFE9B44C, false, "TICK-TOCK!"
                        )
                    )
                )
            ),
            ComicBook(
                id = "midnight_diner",
                title = "Corner Booth at 3 AM",
                subtitle = "Quiet Stories Over Coffee",
                issueLabel = "Vol. 2 • Web Strip",
                publisher = "Paper Lantern Studio",
                writer = "Yuki Watanabe",
                artist = "Yuki Watanabe",
                colorist = "Sofia Conti",
                letterer = "Daniel Kim",
                releaseDate = "Dec 01, 2026",
                pageCount = 4,
                fileSizeMb = 9.4,
                isbn = "978-1-96042-070-1",
                sku = "PL-CB-002-WEB",
                originalMsrp = 2.99,
                rating = 4.9f,
                ratingCount = 720,
                readCountLabel = "31.5K reads",
                popularityScore = 88,
                genre = ComicGenre.SLICE_OF_LIFE,
                licenseType = LicenseType.CREATIVE_COMMONS,
                format = ComicFormat.WEBTOON_STRIP,
                ageRating = AgeRating.ALL_AGES,
                synopsis = "Heartwarming illustrated vignettes from a tiny coastal diner where night-shift nurses, jazz students, and insomniac bakers swap pancakes and small miracles before sunrise.",
                tags = listOf("Cozy", "Vertical Strip", "Slice of Life"),
                isNewRelease = true,
                coverMotif = CoverMotif.MIDNIGHT_DINER,
                coverPrimaryHex = 0xFF263B3A,
                coverAccentHex = 0xFFF4A261,
                ratingDistribution = listOf(0.86f, 0.10f, 0.03f, 0.01f, 0.00f),
                issues = listOf(
                    ComicIssue(
                        "md_1", "midnight_diner", 1, "Blueberry Pancakes", "Dec 01, 2026", 4, 9.4,
                        ComicStoryScripts.buildGenericStoryPages(
                            "HARBOR DINER  •  03:10 AM", "Hana", "Fresh pot on the burner. Tell me the whole story.",
                            0xFF284240, 0xFF162423, 0xFFF4A261, false, "POUR!"
                        )
                    )
                )
            ),
            ComicBook(
                id = "pulp_sky_ace",
                title = "Sky Ace Squadron",
                subtitle = "1942 Pulp Aviation Classics",
                issueLabel = "Archive #07",
                publisher = "Valkyrie Archive",
                writer = "Frank Holloway (1942)",
                artist = "Charles Briggs (1942)",
                colorist = "Archive Remaster",
                letterer = "Archive Remaster",
                releaseDate = "Sep 18, 2026",
                pageCount = 4,
                fileSizeMb = 12.1,
                isbn = "978-1-96042-084-8",
                sku = "VA-SA-007-PD",
                originalMsrp = 1.99,
                rating = 4.4f,
                ratingCount = 309,
                readCountLabel = "14.2K reads",
                popularityScore = 71,
                genre = ComicGenre.ANTHOLOGY,
                licenseType = LicenseType.PUBLIC_DOMAIN,
                format = ComicFormat.SINGLE_ISSUE,
                ageRating = AgeRating.ALL_AGES,
                synopsis = "Restored Golden Age aviation thrills featuring biplane couriers racing monsoons across the Pacific ridge to deliver urgent medical crates before nightfall.",
                tags = listOf("Public Domain", "Aviation", "Golden Age"),
                coverMotif = CoverMotif.PULP_SKY_ACE,
                coverPrimaryHex = 0xFF1E4E8C,
                coverAccentHex = 0xFFD92B2B,
                ratingDistribution = listOf(0.60f, 0.24f, 0.11f, 0.03f, 0.02f),
                issues = listOf(
                    ComicIssue(
                        "sa_1", "pulp_sky_ace", 7, "Cloudburst Express", "Sep 18, 2026", 4, 12.1,
                        ComicStoryScripts.buildGenericStoryPages(
                            "PACIFIC RIDGE  •  1942", "Ace Miller", "Propeller's singing true—let's clear that ridge!",
                            0xFF1E4E8C, 0xFFE6A145, 0xFFD92B2B, false, "VROOOOM!"
                        )
                    )
                )
            ),
            ComicBook(
                id = "harbor_ghost",
                title = "Foghorn at Pier 8",
                subtitle = "Maritime Mystery Graphic Novel",
                issueLabel = "Complete One-Shot",
                publisher = "Redline Editions",
                writer = "Maeve Gallagher",
                artist = "Jonah Price",
                colorist = "Jonah Price",
                letterer = "Tessa Ray",
                releaseDate = "Nov 11, 2026",
                pageCount = 4,
                fileSizeMb = 16.0,
                isbn = "978-1-96042-091-6",
                sku = "RL-FP-001-DIG",
                originalMsrp = 4.49,
                rating = 4.7f,
                ratingCount = 528,
                readCountLabel = "19.7K reads",
                popularityScore = 82,
                genre = ComicGenre.MYSTERY,
                licenseType = LicenseType.CREATOR_FREE,
                format = ComicFormat.TRADE_PAPERBACK,
                ageRating = AgeRating.TEEN,
                synopsis = "Every Tuesday at low tide, a lighthouse keeper's grandson fishes a sealed bottle from Pier 8—each containing an accurate map of tomorrow's missing tugboat.",
                tags = listOf("Coastal", "Mystery", "Atmospheric"),
                coverMotif = CoverMotif.HARBOR_GHOST,
                coverPrimaryHex = 0xFF1D313B,
                coverAccentHex = 0xFFE07A5F,
                ratingDistribution = listOf(0.75f, 0.17f, 0.05f, 0.02f, 0.01f),
                issues = listOf(
                    ComicIssue(
                        "hg_1", "harbor_ghost", 1, "Low Tide Map", "Nov 11, 2026", 4, 16.0,
                        ComicStoryScripts.buildGenericStoryPages(
                            "PIER 8  •  LOW TIDE", "Owen", "Same wax seal. Tomorrow's harbor chart.",
                            0xFF1D313B, 0xFF3E5C6B, 0xFFE07A5F, true, "BWOOOOM!"
                        )
                    )
                )
            ),
            ComicBook(
                id = "mecha_garage",
                title = "Grease & Titanium",
                subtitle = "Indie Mecha Pit-Crew Series",
                issueLabel = "Issue #01",
                publisher = "Ironclad Press",
                writer = "Dev Menon",
                artist = "Lucas Ferretti",
                colorist = "Nadia Osei",
                letterer = "Gabe Ortiz",
                releaseDate = "Dec 15, 2026",
                pageCount = 4,
                fileSizeMb = 18.7,
                isbn = "978-1-96042-099-2",
                sku = "IC-GT-001-DIG",
                originalMsrp = 3.99,
                rating = 4.8f,
                ratingCount = 604,
                readCountLabel = "25.3K reads",
                popularityScore = 89,
                genre = ComicGenre.SCI_FI,
                licenseType = LicenseType.FREE_ISSUE_ONE,
                format = ComicFormat.SINGLE_ISSUE,
                ageRating = AgeRating.TEEN,
                synopsis = "Two rookie mechanics buy a rusted decommissioned salvage mech at dockside auction and have seventy-two hours to tune its reactor before the harbor derby.",
                tags = listOf("Mecha", "Underdog", "High Energy"),
                isNewRelease = true,
                coverMotif = CoverMotif.MECHA_GARAGE,
                coverPrimaryHex = 0xFF23262E,
                coverAccentHex = 0xFFFFB703,
                ratingDistribution = listOf(0.81f, 0.13f, 0.04f, 0.01f, 0.01f),
                issues = listOf(
                    ComicIssue(
                        "mg_1", "mecha_garage", 1, "Bay Four Ignition", "Dec 15, 2026", 4, 18.7,
                        ComicStoryScripts.buildGenericStoryPages(
                            "DRY DOCK BAY 4  •  T-MINUS 72H", "Rani", "Kill the welding torch—core pressure just hit green!",
                            0xFF2B2F3B, 0xFF14161D, 0xFFFFB703, true, "CLANK!"
                        )
                    )
                )
            )
        )
    }

    val publishers: List<PublisherInfo> by lazy {
        listOf(
            PublisherInfo("Redline Editions", "Noir & Crime", 0xFFD92B2B, 2),
            PublisherInfo("Meridian Comics", "Sci-Fi Futures", 0xFF1E4E8C, 1),
            PublisherInfo("Paper Lantern Studio", "Fantasy & Cozy", 0xFFD68E00, 2),
            PublisherInfo("Ironclad Press", "Action & Mecha", 0xFF28272E, 2),
            PublisherInfo("Valkyrie Archive", "Public Domain", 0xFF0E7A49, 3)
        )
    }

    fun getById(id: String): ComicBook? = comics.find { it.id == id }

    fun seedReviews(): List<ReviewEntity> {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        return listOf(
            ReviewEntity(
                comicId = "razors_edge",
                authorName = "Marcus T.",
                rating = 5,
                headline = "Incredible noir lettering and atmosphere",
                body = "The rain-soaked alleys and crisp dialogue feel like a deluxe print hardcover. Hard to believe the whole arc is free.",
                createdAt = now - 2 * day
            ),
            ReviewEntity(
                comicId = "razors_edge",
                authorName = "Elena R.",
                rating = 5,
                headline = "Hooked from page one",
                body = "Synth Ramen dead-drop scene is iconic. Binged all three issues back to back in paged mode.",
                createdAt = now - 5 * day
            ),
            ReviewEntity(
                comicId = "starbound_halcyon",
                authorName = "Devon K.",
                rating = 5,
                headline = "Classic European sci-fi vibes",
                body = "Ligne claire artwork paired with warm gouache planetscapes. Stunning read in horizontal mode.",
                createdAt = now - 3 * day
            ),
            ReviewEntity(
                comicId = "solstice_keep",
                authorName = "Priya S.",
                rating = 5,
                headline = "Cozy, sweeping adventure for any age",
                body = "The lantern bridge splash page took my breath away. One of the best indie fantasy comics in the archive.",
                createdAt = now - 4 * day
            ),
            ReviewEntity(
                comicId = "iron_ronin",
                authorName = "Ken M.",
                rating = 5,
                headline = "Bold brushwork, razor-sharp pacing",
                body = "Every silent pause before the sword draw lands perfectly. Can't wait for Scroll #03.",
                createdAt = now - 1 * day
            )
        )
    }
}
