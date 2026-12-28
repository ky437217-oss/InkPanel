package com.example.data.catalog

import com.example.data.model.BubbleTail
import com.example.data.model.ComicPage
import com.example.data.model.ComicPanelData
import com.example.data.model.PageLayout
import com.example.data.model.SfxCallout
import com.example.data.model.SpeechBubbleData

/**
 * Generates authentic, story-driven multi-panel comic pages for each title and issue.
 * Flagship titles weave zoomed crops of their bundled graphic novel artwork together with
 * custom illustrated comic scenes, captions, speech bubbles, and sound effects.
 */
object ComicStoryScripts {

    fun buildNeonNoirPages(issueNum: Int): List<ComicPage> = listOf(
        ComicPage(
            pageNumber = 1,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFF101218,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "neon_alley",
                    caption = if (issueNum == 1)
                        "SECTOR 9  •  02:14 AM. The rain washes neon off the concrete, never the debt."
                    else
                        "SECTOR 9  •  TWO NIGHTS LATER. Club 21 locked its shutters before the sirens arrived.",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData(
                            speaker = "Vance",
                            text = if (issueNum == 1) "Funny how a dead courier still pings on my wire."
                            else "Somebody paid clean creds to erase this block.",
                            xFraction = 0.56f, yFraction = 0.24f, tail = BubbleTail.LEFT
                        )
                    ),
                    useCoverArt = true, cropOffsetX = 0.5f, cropOffsetY = 0.45f, cropScale = 1.05f,
                    paletteTop = 0xFF0E1726, paletteBottom = 0xFF070A12, paletteAccent = 0xFF2DE2E6
                )
            )
        ),
        ComicPage(
            pageNumber = 2,
            layout = PageLayout.TWO_TIER,
            pagePaperHex = 0xFF101218,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "rain_roof",
                    caption = "The dead-drop sat behind Synth Ramen, buzzing under a loose fuse plate.",
                    isAmberCaption = false,
                    bubbles = listOf(
                        SpeechBubbleData("Vance", "One encrypted brass keycard. No crest. Just '21'.", 0.34f, 0.30f, BubbleTail.RIGHT)
                    ),
                    sfx = SfxCallout("BZZZT!", 0.78f, 0.72f, -12f, 0xFFFFB703),
                    paletteTop = 0xFF17223B, paletteBottom = 0xFF090D16, paletteAccent = 0xFFFFB703
                ),
                ComicPanelData(
                    sceneMotif = "neon_close",
                    caption = "My trench coat smelled of ozone and burnt espresso.",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Operator", "Vance, walk away. Harbor Security already flagged that key.", 0.5f, 0.25f, BubbleTail.NONE, isThought = true),
                        SpeechBubbleData("Vance", "Tell them I'm running late.", 0.62f, 0.72f, BubbleTail.LEFT)
                    ),
                    useCoverArt = true, cropOffsetX = 0.48f, cropOffsetY = 0.75f, cropScale = 2.0f,
                    paletteTop = 0xFF14213D, paletteBottom = 0xFF080A10, paletteAccent = 0xFF2DE2E6
                )
            )
        ),
        ComicPage(
            pageNumber = 3,
            layout = PageLayout.THREE_PANEL_ACTION,
            pagePaperHex = 0xFF101218,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "neon_alley",
                    caption = "A drone spotlight sliced straight across the arcade awning.",
                    isAmberCaption = true,
                    sfx = SfxCallout("WHIRR!", 0.72f, 0.28f, 8f, 0xFF2DE2E6),
                    useCoverArt = true, cropOffsetX = 0.85f, cropOffsetY = 0.45f, cropScale = 2.2f,
                    paletteTop = 0xFF0E2A3A, paletteBottom = 0xFF08121B, paletteAccent = 0xFF2DE2E6
                ),
                ComicPanelData(
                    sceneMotif = "city_chase",
                    bubbles = listOf(
                        SpeechBubbleData("Guard", "HOLD IT, INSPECTOR!", 0.5f, 0.30f, BubbleTail.LEFT)
                    ),
                    sfx = SfxCallout("SPLASH!", 0.65f, 0.78f, -8f, 0xFFFF5252),
                    paletteTop = 0xFF2B1B2E, paletteBottom = 0xFF0D0E18, paletteAccent = 0xFFFF5252
                ),
                ComicPanelData(
                    sceneMotif = "door_breach",
                    caption = "Steel shutter. Five inches of daylight left.",
                    isAmberCaption = false,
                    bubbles = listOf(
                        SpeechBubbleData("Vance", "Hold the noodle shop open, pops!", 0.48f, 0.26f, BubbleTail.RIGHT)
                    ),
                    sfx = SfxCallout("CLANG!", 0.25f, 0.72f, 14f, 0xFFFFD166),
                    paletteTop = 0xFF1E293B, paletteBottom = 0xFF090D16, paletteAccent = 0xFFFFD166
                )
            )
        ),
        ComicPage(
            pageNumber = 4,
            layout = PageLayout.FOUR_GRID,
            pagePaperHex = 0xFF101218,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "diner_steam",
                    caption = "Steam and ginger broth hid the back stairwell.",
                    isAmberCaption = true,
                    paletteTop = 0xFF3E2723, paletteBottom = 0xFF141114, paletteAccent = 0xFFFFB703
                ),
                ComicPanelData(
                    sceneMotif = "card_scan",
                    bubbles = listOf(
                        SpeechBubbleData("Vance", "Club 21... floor minus-four.", 0.5f, 0.34f, BubbleTail.LEFT)
                    ),
                    sfx = SfxCallout("BEEP.", 0.75f, 0.75f, -5f, 0xFF3DD68C),
                    paletteTop = 0xFF102A24, paletteBottom = 0xFF071311, paletteAccent = 0xFF3DD68C
                ),
                ComicPanelData(
                    sceneMotif = "neon_close",
                    bubbles = listOf(
                        SpeechBubbleData("Mina", "You're two hours past dead, Detective.", 0.5f, 0.34f, BubbleTail.RIGHT)
                    ),
                    paletteTop = 0xFF281A38, paletteBottom = 0xFF0E0B18, paletteAccent = 0xFFF72585
                ),
                ComicPanelData(
                    sceneMotif = "rain_roof",
                    caption = "She tossed a manifest across the wet steel table.",
                    isAmberCaption = false,
                    bubbles = listOf(
                        SpeechBubbleData("Mina", "They're auctioning the city's memory vault at dawn.", 0.5f, 0.32f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF1B2438, paletteBottom = 0xFF0A0D16, paletteAccent = 0xFF2DE2E6
                )
            )
        ),
        ComicPage(
            pageNumber = 5,
            layout = PageLayout.WIDE_CINEMATIC,
            pagePaperHex = 0xFF101218,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "city_chase",
                    caption = "From the catwalk, every billboard blinked the same countdown: 04:12:09.",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Vance", "Then we cut the power before the skyline wakes up.", 0.65f, 0.28f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF0F2038, paletteBottom = 0xFF070C18, paletteAccent = 0xFFFFB703
                ),
                ComicPanelData(
                    sceneMotif = "neon_alley",
                    caption = "Rain kept falling. Neon kept lying.",
                    isAmberCaption = true,
                    useCoverArt = true, cropOffsetX = 0.2f, cropOffsetY = 0.35f, cropScale = 1.9f,
                    paletteTop = 0xFF221A2B, paletteBottom = 0xFF090910, paletteAccent = 0xFF2DE2E6
                )
            )
        ),
        ComicPage(
            pageNumber = 6,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFF101218,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "rain_roof",
                    caption = "TO BE CONTINUED IN ISSUE #${issueNum + 1}: 'GLASS HARBOR'",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Vance", "Let's go break a monopoly.", 0.5f, 0.72f, BubbleTail.LEFT)
                    ),
                    sfx = SfxCallout("KRA-KOOM!", 0.45f, 0.22f, -9f, 0xFFFFB703),
                    paletteTop = 0xFF1A2540, paletteBottom = 0xFF080B14, paletteAccent = 0xFFFF5252
                )
            )
        )
    )

    fun buildStarboundPages(issueNum: Int): List<ComicPage> = listOf(
        ComicPage(
            pageNumber = 1,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFFFBF6EA,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "starbound_ridge",
                    caption = "HALCYON-4  •  DAY 112 OF THE OUTER SURVEY.",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Capt. Kora", "There goes the courier ship. Next window's in nine months.", 0.38f, 0.22f, BubbleTail.RIGHT)
                    ),
                    useCoverArt = true, cropOffsetX = 0.5f, cropOffsetY = 0.48f, cropScale = 1.04f,
                    paletteTop = 0xFF142D52, paletteBottom = 0xFFC46D3B, paletteAccent = 0xFF56B4E9
                )
            )
        ),
        ComicPage(
            pageNumber = 2,
            layout = PageLayout.TWO_TIER,
            pagePaperHex = 0xFFFBF6EA,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "starbound_rocket",
                    caption = "The silver hull tore a golden seam through the upper clouds.",
                    isAmberCaption = false,
                    sfx = SfxCallout("ROOOAAR!", 0.62f, 0.35f, -14f, 0xFFD92B2B),
                    useCoverArt = true, cropOffsetX = 0.36f, cropOffsetY = 0.58f, cropScale = 2.0f,
                    paletteTop = 0xFF1E3A6D, paletteBottom = 0xFFE07A3F, paletteAccent = 0xFFF6BD60
                ),
                ComicPanelData(
                    sceneMotif = "alien_canyon",
                    bubbles = listOf(
                        SpeechBubbleData("Unit-7", "Telemetry confirms: beacon signal comes from beneath the river bend.", 0.48f, 0.28f, BubbleTail.LEFT),
                        SpeechBubbleData("Kora", "Impossible. Cartographers marked that basin dry.", 0.58f, 0.72f, BubbleTail.RIGHT)
                    ),
                    paletteTop = 0xFF3E4A6D, paletteBottom = 0xFFB85C38, paletteAccent = 0xFF72EFDD
                )
            )
        ),
        ComicPage(
            pageNumber = 3,
            layout = PageLayout.THREE_PANEL_ACTION,
            pagePaperHex = 0xFFFBF6EA,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "starbound_ridge",
                    caption = "Oxygen gauge: 68%. Solar wind climbing.",
                    isAmberCaption = true,
                    useCoverArt = true, cropOffsetX = 0.78f, cropOffsetY = 0.38f, cropScale = 2.2f,
                    paletteTop = 0xFF16325C, paletteBottom = 0xFFD17A42, paletteAccent = 0xFF7CC6FE
                ),
                ComicPanelData(
                    sceneMotif = "planet_horizon",
                    bubbles = listOf(
                        SpeechBubbleData("Kora", "Ring shadows are shifting early. Let's descend before dusk.", 0.5f, 0.32f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF0E2954, paletteBottom = 0xFF2E6F95, paletteAccent = 0xFFF6BD60
                ),
                ComicPanelData(
                    sceneMotif = "alien_canyon",
                    sfx = SfxCallout("CRUNCH!", 0.48f, 0.68f, 10f, 0xFFD92B2B),
                    bubbles = listOf(
                        SpeechBubbleData("Kora", "Whoa—that stone wasn't sandstone!", 0.48f, 0.26f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF8C4A27, paletteBottom = 0xFF422114, paletteAccent = 0xFF64DFDF
                )
            )
        ),
        ComicPage(
            pageNumber = 4,
            layout = PageLayout.TWO_TIER,
            pagePaperHex = 0xFFFBF6EA,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "ancient_arch",
                    caption = "Half-buried brass ribs curved overhead like the spine of a sleeping leviathan.",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Unit-7", "Hull alloy predates our colony fleet by four centuries.", 0.48f, 0.30f, BubbleTail.RIGHT)
                    ),
                    paletteTop = 0xFF2A3B59, paletteBottom = 0xFF1B2436, paletteAccent = 0xFFFFB703
                ),
                ComicPanelData(
                    sceneMotif = "planet_horizon",
                    bubbles = listOf(
                        SpeechBubbleData("Kora", "Then somebody got to Halcyon first... and left the lights on.", 0.5f, 0.30f, BubbleTail.LEFT)
                    ),
                    sfx = SfxCallout("HUMMM...", 0.72f, 0.74f, -4f, 0xFF48CAE4),
                    paletteTop = 0xFF0E2240, paletteBottom = 0xFF1F4E78, paletteAccent = 0xFF48CAE4
                )
            )
        ),
        ComicPage(
            pageNumber = 5,
            layout = PageLayout.WIDE_CINEMATIC,
            pagePaperHex = 0xFFFBF6EA,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "starbound_ridge",
                    caption = "Across the canyon, a single hatch cracked open and painted the valley turquoise.",
                    isAmberCaption = false,
                    useCoverArt = true, cropOffsetX = 0.5f, cropOffsetY = 0.25f, cropScale = 1.6f,
                    paletteTop = 0xFF112A46, paletteBottom = 0xFF1D4E89, paletteAccent = 0xFF48CAE4
                ),
                ComicPanelData(
                    sceneMotif = "alien_canyon",
                    bubbles = listOf(
                        SpeechBubbleData("Voice", "WELCOME HOME, SURVEYOR.", 0.5f, 0.5f, BubbleTail.NONE)
                    ),
                    paletteTop = 0xFF0A1D33, paletteBottom = 0xFF145DA0, paletteAccent = 0xFF64DFDF
                )
            )
        ),
        ComicPage(
            pageNumber = 6,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFFFBF6EA,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "planet_horizon",
                    caption = "END OF ISSUE #${issueNum}  •  NEXT: 'THE SECOND RING'",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Kora", "Command... cancel the pickup. We found the real mission.", 0.5f, 0.72f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF0A192F, paletteBottom = 0xFFD97236, paletteAccent = 0xFF64DFDF
                )
            )
        )
    )

    fun buildSolsticePages(issueNum: Int): List<ComicPage> = listOf(
        ComicPage(
            pageNumber = 1,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFFF9F3E3,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "citadel_bridge",
                    caption = "THE LANTERN BRIDGE  •  EVERY HUNDREDTH AUTUMN, THE KEEP LOWERED ITS CHAINS.",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Tamsin", "Stay lit, little flame. One bridge left.", 0.62f, 0.28f, BubbleTail.RIGHT)
                    ),
                    useCoverArt = true, cropOffsetX = 0.5f, cropOffsetY = 0.5f, cropScale = 1.05f,
                    paletteTop = 0xFF3E5E78, paletteBottom = 0xFFD9A85B, paletteAccent = 0xFFF4C95D
                )
            )
        ),
        ComicPage(
            pageNumber = 2,
            layout = PageLayout.TWO_TIER,
            pagePaperHex = 0xFFF9F3E3,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "citadel_bridge",
                    caption = "High above the mist, the clocktowers chimed without bells.",
                    isAmberCaption = false,
                    useCoverArt = true, cropOffsetX = 0.30f, cropOffsetY = 0.28f, cropScale = 2.0f,
                    paletteTop = 0xFF476985, paletteBottom = 0xFFCC9B52, paletteAccent = 0xFFF6D57E
                ),
                ComicPanelData(
                    sceneMotif = "lantern_glow",
                    bubbles = listOf(
                        SpeechBubbleData("Tamsin", "Grandmother swore the Keeper traded memories for light.", 0.45f, 0.30f, BubbleTail.LEFT),
                        SpeechBubbleData("Pip", "Good thing I hid extra wicks in your satchel!", 0.62f, 0.72f, BubbleTail.RIGHT)
                    ),
                    paletteTop = 0xFF2D4339, paletteBottom = 0xFF1A2822, paletteAccent = 0xFFF6BD60
                )
            )
        ),
        ComicPage(
            pageNumber = 3,
            layout = PageLayout.THREE_PANEL_ACTION,
            pagePaperHex = 0xFFF9F3E3,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "floating_isle",
                    caption = "A gust swept off the northern waterfall, lifting her cloak.",
                    isAmberCaption = true,
                    sfx = SfxCallout("WHOOOSH!", 0.52f, 0.34f, -10f, 0xFF1E6091),
                    paletteTop = 0xFF467599, paletteBottom = 0xFFA2C4D9, paletteAccent = 0xFFF8E19E
                ),
                ComicPanelData(
                    sceneMotif = "citadel_bridge",
                    bubbles = listOf(
                        SpeechBubbleData("Tamsin", "Hold the rail!", 0.48f, 0.30f, BubbleTail.LEFT)
                    ),
                    useCoverArt = true, cropOffsetX = 0.70f, cropOffsetY = 0.50f, cropScale = 2.1f,
                    paletteTop = 0xFF3E5E78, paletteBottom = 0xFFC79B59, paletteAccent = 0xFFF4C95D
                ),
                ComicPanelData(
                    sceneMotif = "ancient_arch",
                    caption = "Inside the gatehouse: stone steps polished by boots that vanished ages ago.",
                    isAmberCaption = true,
                    paletteTop = 0xFF2F3E46, paletteBottom = 0xFF1A2428, paletteAccent = 0xFFE9C46A
                )
            )
        ),
        ComicPage(
            pageNumber = 4,
            layout = PageLayout.TWO_TIER,
            pagePaperHex = 0xFFF9F3E3,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "lantern_glow",
                    bubbles = listOf(
                        SpeechBubbleData("Keeper", "You carried brass fire across the arch. Name what you lost.", 0.5f, 0.28f, BubbleTail.RIGHT)
                    ),
                    paletteTop = 0xFF24303C, paletteBottom = 0xFF121820, paletteAccent = 0xFFF4C95D
                ),
                ComicPanelData(
                    sceneMotif = "floating_isle",
                    bubbles = listOf(
                        SpeechBubbleData("Tamsin", "Nothing for myself. My village forgot how winter ends.", 0.5f, 0.30f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF3E6B89, paletteBottom = 0xFFDFB160, paletteAccent = 0xFFFFE599
                )
            )
        ),
        ComicPage(
            pageNumber = 5,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFFF9F3E3,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "citadel_bridge",
                    caption = "END OF CHAPTER #${issueNum}  •  'SOLSTICE KEEP' CONTINUES IN CH #${issueNum + 1}",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Keeper", "Then light the solstice bell, child of the valley.", 0.5f, 0.72f, BubbleTail.LEFT)
                    ),
                    sfx = SfxCallout("DOOONG!", 0.48f, 0.22f, -6f, 0xFFD99100),
                    useCoverArt = true, cropOffsetX = 0.5f, cropOffsetY = 0.36f, cropScale = 1.2f,
                    paletteTop = 0xFF3A5A78, paletteBottom = 0xFFD99E4E, paletteAccent = 0xFFFFE18A
                )
            )
        )
    )

    fun buildRoninPages(issueNum: Int): List<ComicPage> = listOf(
        ComicPage(
            pageNumber = 1,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFFF4EAD5,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "ronin_bridge",
                    caption = "PROVINCE OF KIRI  •  SIX PETALS FELL BEFORE THE FIRST DRAW.",
                    isAmberCaption = true,
                    bubbles = listOf(
                        SpeechBubbleData("Kuroda", "Cross the bridge and keep your steel sheathed.", 0.50f, 0.20f, BubbleTail.LEFT)
                    ),
                    useCoverArt = true, cropOffsetX = 0.5f, cropOffsetY = 0.48f, cropScale = 1.04f,
                    paletteTop = 0xFF7D2E1D, paletteBottom = 0xFFD8BE94, paletteAccent = 0xFFB92B27
                )
            )
        ),
        ComicPage(
            pageNumber = 2,
            layout = PageLayout.THREE_PANEL_ACTION,
            pagePaperHex = 0xFFF4EAD5,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "katana_flash",
                    caption = "Wind stilled. Water paused beneath the vermilion arch.",
                    isAmberCaption = false,
                    sfx = SfxCallout("SHING!", 0.58f, 0.45f, -18f, 0xFFD92B2B),
                    paletteTop = 0xFF1A1615, paletteBottom = 0xFF8C271E, paletteAccent = 0xFFF4EAD5
                ),
                ComicPanelData(
                    sceneMotif = "ronin_bridge",
                    bubbles = listOf(
                        SpeechBubbleData("Captain", "You abandoned the banner, Kuroda.", 0.5f, 0.28f, BubbleTail.RIGHT)
                    ),
                    useCoverArt = true, cropOffsetX = 0.52f, cropOffsetY = 0.42f, cropScale = 2.3f,
                    paletteTop = 0xFF4A1F18, paletteBottom = 0xFFD5B88E, paletteAccent = 0xFFC83228
                ),
                ComicPanelData(
                    sceneMotif = "petal_storm",
                    bubbles = listOf(
                        SpeechBubbleData("Kuroda", "No. The banner abandoned the village.", 0.48f, 0.34f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF6B2219, paletteBottom = 0xFFDFC89E, paletteAccent = 0xFF141418
                )
            )
        ),
        ComicPage(
            pageNumber = 3,
            layout = PageLayout.TWO_TIER,
            pagePaperHex = 0xFFF4EAD5,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "petal_storm",
                    caption = "Steel met steel once. Echoes rolled up both ridges.",
                    isAmberCaption = true,
                    sfx = SfxCallout("KRAANG!", 0.52f, 0.50f, -12f, 0xFF141418),
                    paletteTop = 0xFFC83B2B, paletteBottom = 0xFF2B1210, paletteAccent = 0xFFF8E8CE
                ),
                ComicPanelData(
                    sceneMotif = "ronin_bridge",
                    bubbles = listOf(
                        SpeechBubbleData("Scout", "He didn't even break the bridge lantern...", 0.5f, 0.30f, BubbleTail.LEFT)
                    ),
                    useCoverArt = true, cropOffsetX = 0.5f, cropOffsetY = 0.72f, cropScale = 1.9f,
                    paletteTop = 0xFF2B2623, paletteBottom = 0xFFE3CEA8, paletteAccent = 0xFFB82A24
                )
            )
        ),
        ComicPage(
            pageNumber = 4,
            layout = PageLayout.WIDE_CINEMATIC,
            pagePaperHex = 0xFFF4EAD5,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "katana_flash",
                    caption = "By nightfall, twelve spears turned back toward the valley gate.",
                    isAmberCaption = true,
                    paletteTop = 0xFF33201E, paletteBottom = 0xFFC45C3E, paletteAccent = 0xFFF4EAD5
                ),
                ComicPanelData(
                    sceneMotif = "petal_storm",
                    bubbles = listOf(
                        SpeechBubbleData("Kuroda", "A promise inked in ash stays sharper than iron.", 0.5f, 0.38f, BubbleTail.LEFT)
                    ),
                    paletteTop = 0xFF1C1817, paletteBottom = 0xFF8E2920, paletteAccent = 0xFFF2DEC0
                )
            )
        ),
        ComicPage(
            pageNumber = 5,
            layout = PageLayout.SPLASH,
            pagePaperHex = 0xFFF4EAD5,
            panels = listOf(
                ComicPanelData(
                    sceneMotif = "ronin_bridge",
                    caption = "END OF SCROLL #${issueNum}  •  'IRON RONIN: ASH BRIDGE'",
                    isAmberCaption = true,
                    sfx = SfxCallout("ZAAAN!", 0.48f, 0.25f, -7f, 0xFFD92B2B),
                    paletteTop = 0xFF421916, paletteBottom = 0xFFD7BC94, paletteAccent = 0xFFD92B2B
                )
            )
        )
    )

    fun buildGenericStoryPages(
        setting: String,
        lead: String,
        hook: String,
        topHex: Long,
        bottomHex: Long,
        accentHex: Long,
        darkPaper: Boolean,
        sfxWord: String
    ): List<ComicPage> {
        val paper = if (darkPaper) 0xFF12141A else 0xFFFBF6EA
        return listOf(
            ComicPage(
                pageNumber = 1,
                layout = PageLayout.SPLASH,
                pagePaperHex = paper,
                panels = listOf(
                    ComicPanelData(
                        sceneMotif = "city_chase",
                        caption = "$setting  •  $hook",
                        isAmberCaption = true,
                        bubbles = listOf(SpeechBubbleData(lead, "Stay close. Once we pass the sign, there's no rewind.", 0.52f, 0.28f, BubbleTail.LEFT)),
                        paletteTop = topHex, paletteBottom = bottomHex, paletteAccent = accentHex
                    )
                )
            ),
            ComicPage(
                pageNumber = 2,
                layout = PageLayout.TWO_TIER,
                pagePaperHex = paper,
                panels = listOf(
                    ComicPanelData(
                        sceneMotif = "ancient_arch",
                        caption = "Every clue was folded into margins nobody bothered reading.",
                        isAmberCaption = false,
                        bubbles = listOf(SpeechBubbleData(lead, "Look at the date stamp on the back.", 0.46f, 0.30f, BubbleTail.RIGHT)),
                        paletteTop = topHex, paletteBottom = bottomHex, paletteAccent = accentHex
                    ),
                    ComicPanelData(
                        sceneMotif = "diner_steam",
                        sfx = SfxCallout(sfxWord, 0.64f, 0.65f, -11f, accentHex),
                        bubbles = listOf(SpeechBubbleData("Partner", "You hear that too?", 0.44f, 0.28f, BubbleTail.LEFT)),
                        paletteTop = bottomHex, paletteBottom = topHex, paletteAccent = accentHex
                    )
                )
            ),
            ComicPage(
                pageNumber = 3,
                layout = PageLayout.THREE_PANEL_ACTION,
                pagePaperHex = paper,
                panels = listOf(
                    ComicPanelData(
                        sceneMotif = "rain_roof",
                        caption = "A single lamp flickered across the corridor.",
                        isAmberCaption = true,
                        paletteTop = topHex, paletteBottom = bottomHex, paletteAccent = accentHex
                    ),
                    ComicPanelData(
                        sceneMotif = "card_scan",
                        bubbles = listOf(SpeechBubbleData(lead, "Got it! Opening the vault channel now.", 0.5f, 0.34f, BubbleTail.LEFT)),
                        sfx = SfxCallout("CLICK!", 0.72f, 0.75f, 6f, accentHex),
                        paletteTop = bottomHex, paletteBottom = topHex, paletteAccent = accentHex
                    ),
                    ComicPanelData(
                        sceneMotif = "door_breach",
                        bubbles = listOf(SpeechBubbleData("Partner", "Move—before the alarm catches up!", 0.5f, 0.28f, BubbleTail.RIGHT)),
                        paletteTop = topHex, paletteBottom = bottomHex, paletteAccent = accentHex
                    )
                )
            ),
            ComicPage(
                pageNumber = 4,
                layout = PageLayout.TWO_TIER,
                pagePaperHex = paper,
                panels = listOf(
                    ComicPanelData(
                        sceneMotif = "planet_horizon",
                        caption = "Beyond the treeline, the morning sky cracked wide open.",
                        isAmberCaption = true,
                        bubbles = listOf(SpeechBubbleData(lead, "All those pages... and this was only the prologue.", 0.48f, 0.30f, BubbleTail.LEFT)),
                        paletteTop = topHex, paletteBottom = bottomHex, paletteAccent = accentHex
                    ),
                    ComicPanelData(
                        sceneMotif = "lantern_glow",
                        caption = "END OF FREE EDITION  •  SHARE & REVIEW IN INKPANEL",
                        isAmberCaption = true,
                        paletteTop = bottomHex, paletteBottom = topHex, paletteAccent = accentHex
                    )
                )
            )
        )
    }
}
