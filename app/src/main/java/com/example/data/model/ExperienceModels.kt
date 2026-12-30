package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class FeatureTier(val label: String) {
    FREE("Free"),
    PRO("Pro"),
    ULTIMATE("Ultimate")
}

enum class BannerPosition(val label: String) {
    TOP("Top"),
    FLOATING_PILL("Floating Pill"),
    CENTER_COMPACT("Upper Center")
}

enum class SwitcherLayout(val label: String) {
    HORIZONTAL_CARDS("Horizontal Cards"),
    VERTICAL_STACK("Vertical Stack"),
    LAYERED_DECK("Layered Deck"),
    COMPACT_GRID("Compact Grid"),
    EXPANDED_FOCUS("Expanded Focus")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class BackupSchedule(val label: String, val hours: Long) {
    MANUAL("Manual Only", 0L),
    DAILY("Daily", 24L),
    WEEKLY("Weekly", 168L)
}

data class StylePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val isPremium: Boolean,
    val tier: FeatureTier,
    val priceGhs: String,
    val accentHex: Long,
    val surfaceHex: Long,
    val surfaceAltHex: Long,
    val borderHex: Long,
    val textHex: Long,
    val cornerDp: Int,
    val isDark: Boolean,
    val premiumReason: String = "",
    val layoutVariant: String = "Standard",
    val blurStrength: Float = 0.6f,
    val shadowDp: Int = 8
) {
    val accentColor: Color get() = Color(accentHex)
    val surfaceColor: Color get() = Color(surfaceHex)
    val surfaceAltColor: Color get() = Color(surfaceAltHex)
    val borderColor: Color get() = Color(borderHex)
    val textColor: Color get() = Color(textHex)
}

data class ExperienceEdition(
    val id: String,
    val name: String,
    val eraLabel: String,
    val description: String,
    val isPremium: Boolean,
    val tier: FeatureTier,
    val priceGhs: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val notificationPresetId: String,
    val centerPresetId: String,
    val indicatorPresetId: String,
    val switcherPresetId: String,
    val homeThemeId: String,
    val storageThemeId: String,
    val iconCornerPercent: Int,
    val animationScale: Float,
    @DrawableRes val wallpaperRes: Int
)

data class StorePlan(
    val id: String,
    val title: String,
    val billingLabel: String,
    val priceGhs: String,
    val usdApprox: String,
    val badge: String?,
    val highlights: List<String>,
    val valueNote: String,
    val providerNote: String,
    val isCloudPlan: Boolean = false,
    val quotaLabel: String? = null
)

object PresetCatalog {

    val notificationPopupStyles: List<StylePreset> = listOf(
        // 5 FREE EDITIONS
        StylePreset(
            "np_classic_glass", "Classic Glass", "Frosted light-indigo translucent card",
            false, FeatureTier.FREE, "Free", 0xFF38BDF8, 0xCC1E293B, 0x99334155, 0x55FFFFFF, 0xFFF8FAFC, 24, true,
            layoutVariant = "Classic", blurStrength = 0.7f, shadowDp = 8
        ),
        StylePreset(
            "np_minimal_light", "Minimal Light", "Airy white crisp banner with fine border",
            false, FeatureTier.FREE, "Free", 0xFF007AFF, 0xF5F8FAFC, 0xFFE2E8F0, 0x330F172A, 0xFF0F172A, 20, false,
            layoutVariant = "Minimal", blurStrength = 0.3f, shadowDp = 4
        ),
        StylePreset(
            "np_midnight_dark", "Midnight Dark", "Pure slate-obsidian contrast banner",
            false, FeatureTier.FREE, "Free", 0xFF60A5FA, 0xF20B1221, 0xFF172033, 0x33FFFFFF, 0xFFF1F5F9, 22, true,
            layoutVariant = "Compact", blurStrength = 0.4f, shadowDp = 10
        ),
        StylePreset(
            "np_crystal_blur", "Crystal Blur", "Cool ice-tinted frosted refraction banner",
            false, FeatureTier.FREE, "Free", 0xFF22D3EE, 0xCC123047, 0xAA1E4A66, 0x66A5F3FC, 0xFFECFEFF, 26, true,
            layoutVariant = "Frosted", blurStrength = 0.85f, shadowDp = 12
        ),
        StylePreset(
            "np_modern_rounded", "Modern Rounded", "Soft pill silhouette with generous spacing",
            false, FeatureTier.FREE, "Free", 0xFF34D399, 0xEE182635, 0xFF243447, 0x446EE7B7, 0xFFF8FAFC, 32, true,
            layoutVariant = "Pill", blurStrength = 0.55f, shadowDp = 6
        ),
        // 10 PREMIUM EDITIONS
        StylePreset(
            "np_ultra_glass", "Ultra Glass", "High-depth double-rim liquid glass pane",
            true, FeatureTier.PRO, "Included in Pro", 0xFF7DD3FC, 0xB80F1E36, 0x99254166, 0x88E0F2FE, 0xFFFFFFFF, 28, true,
            "Multi-layer specular border rendering and tuned glass contrast.", "Layered", 0.95f, 16
        ),
        StylePreset(
            "np_dynamic_crystal", "Dynamic Crystal", "Expandable compact pill with crisp rim glow",
            true, FeatureTier.PRO, "Included in Pro", 0xFF818CF8, 0xEE0A0E1A, 0xFF1E1B4B, 0x77A5B4FC, 0xFFEEF2FF, 34, true,
            "Custom floating pill geometry with animated category badge.", "Dynamic Pill", 0.85f, 18
        ),
        StylePreset(
            "np_floating_pro", "Floating Pro", "Elevated studio card with crisp drop depth",
            true, FeatureTier.PRO, "Included in Pro", 0xFF38BDF8, 0xF5111827, 0xFF1F2937, 0x6638BDF8, 0xFFF9FAFB, 22, true,
            "Precision typography layout with studio elevation shadows.", "Studio", 0.65f, 20
        ),
        StylePreset(
            "np_aurora_translucent", "Aurora Translucent", "Teal-to-violet atmospheric glass gradient",
            true, FeatureTier.PRO, "Included in Pro", 0xFF2DD4BF, 0xCC0D2E38, 0xCC2A1E4D, 0x665EEAD4, 0xFFF0FDFA, 28, true,
            "Dual-tone aurora shader background with soft sheen.", "Aurora", 0.9f, 14
        ),
        StylePreset(
            "np_deep_space", "Deep Space", "Ultra-dark indigo surface with starlight rim",
            true, FeatureTier.PRO, "Included in Pro", 0xFF93C5FD, 0xFA050814, 0xFF0E1730, 0x4493C5FD, 0xFFEFF6FF, 24, true,
            "True deep-dark palette engineered for AMOLED efficiency.", "Horizon", 0.5f, 12
        ),
        StylePreset(
            "np_liquid_glass", "Liquid Glass Inspired", "Refractive pearl-silver curved glass shell",
            true, FeatureTier.ULTIMATE, "Ultimate", 0xFFE0F2FE, 0xB31E3A5F, 0x803B82F6, 0x99FFFFFF, 0xFFFFFFFF, 30, true,
            "Signature liquid-glass optical highlight framing.", "Liquid", 1.0f, 18
        ),
        StylePreset(
            "np_elegant_titanium", "Elegant Titanium", "Brushed warm graphite and metallic champagne trim",
            true, FeatureTier.ULTIMATE, "Ultimate", 0xFFD6B98C, 0xF21C1B19, 0xFF2F2C27, 0x66D6B98C, 0xFFFAF5ED, 20, true,
            "Refined metallic titanium accent system with warm serif poise.", "Titanium", 0.6f, 14
        ),
        StylePreset(
            "np_neon_edge", "Neon Edge", "Electric cyan-magenta precision perimeter line",
            true, FeatureTier.ULTIMATE, "Ultimate", 0xFF06B6D4, 0xF0090E1C, 0xFF17122E, 0xCC22D3EE, 0xFFECFEFF, 18, true,
            "High-contrast luminous edge indicator for fast scanning.", "Edge", 0.7f, 16
        ),
        StylePreset(
            "np_cinematic_blur", "Cinematic Blur", "Wide soft vignette banner with editorial spacing",
            true, FeatureTier.ULTIMATE, "Ultimate", 0xFFFCA5A5, 0xC81C1924, 0xAA312238, 0x55FECACA, 0xFFFFF1F2, 26, true,
            "Warm cinema-grade diffusion and relaxed reading hierarchy.", "Cinema", 0.95f, 20
        ),
        StylePreset(
            "np_ultimate_immersive", "Ultimate Immersive", "Full-width adaptive glass card with live badge",
            true, FeatureTier.ULTIMATE, "Ultimate", 0xFF38BDF8, 0xD90A1428, 0xCC1E3A5F, 0x8838BDF8, 0xFFFFFFFF, 32, true,
            "Flagship immersive card with priority category ribbon.", "Immersive", 1.0f, 24
        )
    )

    val notificationCenterStyles: List<StylePreset> = listOf(
        StylePreset("nc_classic_frosted", "Classic Frosted", "Balanced translucent notification stack", false, FeatureTier.FREE, "Free", 0xFF38BDF8, 0xCC0F172A, 0xAA1E293B, 0x44FFFFFF, 0xFFF8FAFC, 24, true),
        StylePreset("nc_clean_daylight", "Clean Daylight", "Bright crisp cards for daytime clarity", false, FeatureTier.FREE, "Free", 0xFF0284C7, 0xF2F1F5F9, 0xFFFFFFFF, 0x220F172A, 0xFF0F172A, 22, false),
        StylePreset("nc_obsidian_shade", "Obsidian Shade", "Minimal dark stack with sharp separators", false, FeatureTier.FREE, "Free", 0xFF60A5FA, 0xF5070D1B, 0xFF111B2E, 0x33FFFFFF, 0xFFF1F5F9, 20, true),
        StylePreset("nc_arctic_mist", "Arctic Mist", "Cool translucent blue-tinted stack groups", false, FeatureTier.FREE, "Free", 0xFF22D3EE, 0xCC102A3F, 0xAA1A3C57, 0x55A5F3FC, 0xFFECFEFF, 26, true),
        StylePreset("nc_pill_stack", "Pill Stack", "Soft rounded grouped notification cards", false, FeatureTier.FREE, "Free", 0xFF34D399, 0xEE13222E, 0xFF1D3242, 0x446EE7B7, 0xFFF0FDF4, 30, true),
        StylePreset("nc_ultra_glass", "Ultra Glass", "Refined multi-layered specular glass center", true, FeatureTier.PRO, "Pro", 0xFF7DD3FC, 0xBF0B1C34, 0x991C3554, 0x77BAE6FD, 0xFFFFFFFF, 28, true, "High-contrast glassmorphism stacking."),
        StylePreset("nc_aurora_veil", "Aurora Veil", "Subtle cyan-violet ambient center backdrop", true, FeatureTier.PRO, "Pro", 0xFF2DD4BF, 0xD10B2836, 0xC4231B45, 0x665EEAD4, 0xFFF0FDFA, 26, true, "Dual-gradient translucent stack backdrop."),
        StylePreset("nc_studio_slate", "Studio Slate", "Clean architectural grid with date headers", true, FeatureTier.PRO, "Pro", 0xFF94A3B8, 0xF2151C28, 0xFF222D3E, 0x5594A3B8, 0xFFF8FAFC, 18, true, "Precision editorial date separators."),
        StylePreset("nc_oceanic_depth", "Oceanic Depth", "Deep cerulean translucent layered cards", true, FeatureTier.PRO, "Pro", 0xFF0EA5E9, 0xD9082032, 0xBF123B58, 0x6638BDF8, 0xFFE0F2FE, 26, true, "Layered ocean-depth card hierarchy."),
        StylePreset("nc_midnight_focus", "Midnight Focus", "Quiet low-glare reading stack for night use", true, FeatureTier.PRO, "Pro", 0xFF818CF8, 0xFA050814, 0xFF10152B, 0x44818CF8, 0xFFE0E7FF, 22, true, "Eye-comfort low-luminance card toning."),
        StylePreset("nc_liquid_pearl", "Liquid Pearl", "Luminous silver-glass aesthetic center", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFE2E8F0, 0xC020334F, 0x9E365075, 0x88FFFFFF, 0xFFFFFFFF, 30, true, "Flagship optical glass surface theme."),
        StylePreset("nc_titanium_pro", "Titanium Pro", "Warm brushed graphite cards with amber line", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFD6B98C, 0xF21B1A17, 0xFF2C2924, 0x66D6B98C, 0xFFFAF5ED, 20, true, "Industrial metallic accent treatment."),
        StylePreset("nc_prism_edge", "Prism Edge", "Crisp neon-rimmed app groups", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF06B6D4, 0xF0091020, 0xFF141D35, 0xBB22D3EE, 0xFFECFEFF, 18, true, "High-visibility group edge accents."),
        StylePreset("nc_velvet_cinema", "Velvet Cinema", "Plum-rose glass diffusion for relaxed reading", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFFDA4AF, 0xD01A1522, 0xBA2D2034, 0x55FECDD3, 0xFFFFF1F2, 26, true, "Cinema-inspired warm dark tinting."),
        StylePreset("nc_signature_air", "Signature Air", "Floating airy glass ribbons with wide padding", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF38BDF8, 0xC80D1B30, 0xA81D3557, 0x777DD3FC, 0xFFFFFFFF, 32, true, "Signature floating ribbon group spacing.")
    )

    val homeIndicatorStyles: List<StylePreset> = listOf(
        StylePreset("hi_classic_white", "Classic White", "Crisp rounded white gesture pill", false, FeatureTier.FREE, "Free", 0xFFFFFFFF, 0xFFFFFFFF, 0xCCFFFFFF, 0x33FFFFFF, 0xFF0F172A, 50, true),
        StylePreset("hi_adaptive_slate", "Adaptive Slate", "Subtle charcoal pill for light screens", false, FeatureTier.FREE, "Free", 0xFF1E293B, 0xFF334155, 0xFF64748B, 0x330F172A, 0xFFFFFFFF, 50, false),
        StylePreset("hi_frost_glass", "Frost Glass", "Soft translucent pearl bar", false, FeatureTier.FREE, "Free", 0xFFE2E8F0, 0xB8F8FAFC, 0x80CBD5E1, 0x66FFFFFF, 0xFF0F172A, 50, true),
        StylePreset("hi_ice_accent", "Ice Accent", "Minimal cool sky-blue bar", false, FeatureTier.FREE, "Free", 0xFF38BDF8, 0xFF38BDF8, 0xFF0EA5E9, 0x44BAE6FD, 0xFF082F49, 50, true),
        StylePreset("hi_slim_minimal", "Slim Minimal", "Ultra-sleek thin monochrome line", false, FeatureTier.FREE, "Free", 0xFFCBD5E1, 0xFFD1D5DB, 0xFF9CA3AF, 0x22FFFFFF, 0xFF0F172A, 50, true),
        StylePreset("hi_aurora_glow", "Aurora Glow", "Teal-to-cobalt gradient pill", true, FeatureTier.PRO, "Pro", 0xFF2DD4BF, 0xFF2DD4BF, 0xFF6366F1, 0x8899F6E4, 0xFFFFFFFF, 50, true, "Dual-color gradient rendering."),
        StylePreset("hi_dynamic_bevel", "Dynamic Bevel", "Elevated pill with specular top rim", true, FeatureTier.PRO, "Pro", 0xFF7DD3FC, 0xFFE0F2FE, 0xFF38BDF8, 0xAAFFFFFF, 0xFF0C4A6E, 50, true, "Specular rim sheen across pill surface."),
        StylePreset("hi_emerald_pulse", "Emerald Pulse", "Calm jade translucent gesture bar", true, FeatureTier.PRO, "Pro", 0xFF34D399, 0xFF34D399, 0xFF059669, 0x77A7F3D0, 0xFFFFFFFF, 50, true, "Luminous emerald tint with soft aura."),
        StylePreset("hi_indigo_halo", "Indigo Halo", "Deep violet-blue softly glowing bar", true, FeatureTier.PRO, "Pro", 0xFF818CF8, 0xFF818CF8, 0xFF4F46E5, 0x77C7D2FE, 0xFFFFFFFF, 50, true, "Soft indigo edge glow on swipe."),
        StylePreset("hi_chrome_line", "Chrome Line", "Metallic silver horizontal bar", true, FeatureTier.PRO, "Pro", 0xFFE5E7EB, 0xFFF3F4F6, 0xFF6B7280, 0x88FFFFFF, 0xFF111827, 50, true, "Brushed metallic sheen gradient."),
        StylePreset("hi_liquid_prism", "Liquid Prism", "Translucent rainbow-frost glass pill", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF67E8F9, 0xFF67E8F9, 0xFFC084FC, 0x99FFFFFF, 0xFF0F172A, 50, true, "Prismatic optical gradient bar."),
        StylePreset("hi_titanium_gold", "Titanium Gold", "Warm champagne metallic pill", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFD6B98C, 0xFFEAD4B0, 0xFF9C8058, 0x88F5E6CC, 0xFF1C1917, 50, true, "Warm titanium studio finish."),
        StylePreset("hi_neon_cyan", "Neon Cyan", "High-energy cyber cyan laser bar", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF06B6D4, 0xFF22D3EE, 0xFF0891B2, 0xCC67E8F9, 0xFF083344, 50, true, "High-contrast active neon glow."),
        StylePreset("hi_rose_quartz", "Rose Quartz", "Soft pearl-rose translucent indicator", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFFDA4AF, 0xFFFFE4E6, 0xFFFB7185, 0x88FECDD3, 0xFF4C0519, 50, true, "Subtle pearlescent rose glass finish."),
        StylePreset("hi_ultimate_beam", "Ultimate Beam", "Adaptive dual-layer gesture beam", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF38BDF8, 0xFFFFFFFF, 0xFF38BDF8, 0xBB7DD3FC, 0xFF0F172A, 50, true, "Multi-layer optical beam animation.")
    )

    val appSwitcherStyles: List<StylePreset> = listOf(
        StylePreset("as_classic_deck", "Classic Deck", "Horizontal rounded frosted cards", false, FeatureTier.FREE, "Free", 0xFF38BDF8, 0xDD132038, 0xFF1F304D, 0x44FFFFFF, 0xFFF8FAFC, 26, true, layoutVariant = SwitcherLayout.HORIZONTAL_CARDS.name),
        StylePreset("as_vertical_stack", "Vertical Stack", "Smooth stacked portrait app cards", false, FeatureTier.FREE, "Free", 0xFF60A5FA, 0xE60F172A, 0xFF1E293B, 0x33FFFFFF, 0xFFF1F5F9, 24, true, layoutVariant = SwitcherLayout.VERTICAL_STACK.name),
        StylePreset("as_light_sheet", "Light Sheet", "Clean bright porcelain card deck", false, FeatureTier.FREE, "Free", 0xFF0284C7, 0xF5F8FAFC, 0xFFE2E8F0, 0x220F172A, 0xFF0F172A, 22, false, layoutVariant = SwitcherLayout.HORIZONTAL_CARDS.name),
        StylePreset("as_compact_grid", "Compact Grid", "Dense two-column fast-switch cards", false, FeatureTier.FREE, "Free", 0xFF34D399, 0xEE142331, 0xFF1E3346, 0x336EE7B7, 0xFFF0FDF4, 20, true, layoutVariant = SwitcherLayout.COMPACT_GRID.name),
        StylePreset("as_layered_cards", "Layered Cards", "Depth-offset peeking card cascade", false, FeatureTier.FREE, "Free", 0xFF22D3EE, 0xDD10263A, 0xFF1C3F5E, 0x55A5F3FC, 0xFFECFEFF, 28, true, layoutVariant = SwitcherLayout.LAYERED_DECK.name),
        StylePreset("as_ultra_glass", "Ultra Glass", "Deep frosted translucent card gallery", true, FeatureTier.PRO, "Pro", 0xFF7DD3FC, 0xB80E1D34, 0xAA213B60, 0x88BAE6FD, 0xFFFFFFFF, 30, true, "Refined specular edge highlights.", SwitcherLayout.HORIZONTAL_CARDS.name),
        StylePreset("as_expanded_focus", "Expanded Focus", "Full-height hero card with neighbor peek", true, FeatureTier.PRO, "Pro", 0xFF818CF8, 0xEB0E1226, 0xFF1F264A, 0x66A5B4FC, 0xFFEEF2FF, 30, true, "Hero-scale focus carousel layout.", SwitcherLayout.EXPANDED_FOCUS.name),
        StylePreset("as_aurora_carousel", "Aurora Carousel", "Iridescent backdrop & translucent cards", true, FeatureTier.PRO, "Pro", 0xFF2DD4BF, 0xCC0D2D36, 0xCC271B45, 0x665EEAD4, 0xFFF0FDFA, 28, true, "Atmospheric aurora deck tinting.", SwitcherLayout.HORIZONTAL_CARDS.name),
        StylePreset("as_studio_depth", "Studio Depth", "Strong studio drop-shadowed vertical deck", true, FeatureTier.PRO, "Pro", 0xFF94A3B8, 0xF2151C28, 0xFF243043, 0x5594A3B8, 0xFFF8FAFC, 22, true, "Pronounced spatial elevation shadows.", SwitcherLayout.VERTICAL_STACK.name),
        StylePreset("as_night_minimal", "Night Minimal", "Ultra-dark energy-saving card row", true, FeatureTier.PRO, "Pro", 0xFF60A5FA, 0xFA050814, 0xFF0E1528, 0x4460A5FA, 0xFFEFF6FF, 24, true, "Low-power midnight AMOLED cards.", SwitcherLayout.COMPACT_GRID.name),
        StylePreset("as_liquid_depth", "Liquid Depth", "Curved optical glass layered switcher", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFE0F2FE, 0xB3193252, 0x992D5685, 0x99FFFFFF, 0xFFFFFFFF, 32, true, "Liquid-glass refraction deck styling.", SwitcherLayout.LAYERED_DECK.name),
        StylePreset("as_titanium_deck", "Titanium Deck", "Warm graphite cards with brushed gold trim", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFD6B98C, 0xF21C1A17, 0xFF2E2A24, 0x66D6B98C, 0xFFFAF5ED, 22, true, "Signature metallic titanium deck.", SwitcherLayout.EXPANDED_FOCUS.name),
        StylePreset("as_neon_arcade", "Neon Edge", "Crisp cyan-rimmed fast-switching cards", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF06B6D4, 0xF0090E1C, 0xFF141E38, 0xBB22D3EE, 0xFFECFEFF, 20, true, "High-contrast glowing card borders.", SwitcherLayout.HORIZONTAL_CARDS.name),
        StylePreset("as_cinema_stack", "Cinema Stack", "Wide editorial preview stack", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFFDA4AF, 0xD01C1624, 0xBA302238, 0x55FECDD3, 0xFFFFF1F2, 28, true, "Cinema-grade warm frosted toning.", SwitcherLayout.VERTICAL_STACK.name),
        StylePreset("as_ultimate_spatial", "Ultimate Spatial", "Signature spatial layered overview", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF38BDF8, 0xCC0A162B, 0xAA1D3A61, 0x887DD3FC, 0xFFFFFFFF, 32, true, "Flagship multi-layered spatial view.", SwitcherLayout.LAYERED_DECK.name)
    )

    val homeScreenThemes: List<StylePreset> = listOf(
        StylePreset("hs_liquid_blue", "Liquid Blue", "Signature frosted sapphire glass home", false, FeatureTier.FREE, "Free", 0xFF38BDF8, 0xCC0B1423, 0x991A2E4D, 0x55FFFFFF, 0xFFF8FAFC, 26, true),
        StylePreset("hs_daylight_clean", "Daylight Clean", "Crisp pearl-light icons and frosted dock", false, FeatureTier.FREE, "Free", 0xFF007AFF, 0xE6F1F5F9, 0xCCF8FAFC, 0x330F172A, 0xFF0F172A, 24, false),
        StylePreset("hs_midnight_grid", "Midnight Grid", "Sleek dark minimal launcher grid", false, FeatureTier.FREE, "Free", 0xFF60A5FA, 0xF2070D1B, 0xCC131E33, 0x33FFFFFF, 0xFFF8FAFC, 22, true),
        StylePreset("hs_soft_frost", "Soft Frost", "Balanced translucent silver dock & folders", false, FeatureTier.FREE, "Free", 0xFF94A3B8, 0xC81E293B, 0xAA334155, 0x55E2E8F0, 0xFFF8FAFC, 28, true),
        StylePreset("hs_emerald_calm", "Emerald Calm", "Fresh mint-slate natural palette", false, FeatureTier.FREE, "Free", 0xFF34D399, 0xCC0F2622, 0xAA1B3D36, 0x446EE7B7, 0xFFF0FDF4, 24, true),
        StylePreset("hs_aurora_glass", "Aurora Glass", "Teal & violet glass icon halos", true, FeatureTier.PRO, "Pro", 0xFF2DD4BF, 0xCC0A2530, 0xB8211842, 0x665EEAD4, 0xFFF0FDFA, 28, true, "Aurora wallpaper & tinted dock shell."),
        StylePreset("hs_crystal_pro", "Crystal Pro", "High-clarity translucent folders & icons", true, FeatureTier.PRO, "Pro", 0xFF7DD3FC, 0xB80E223D, 0x991C3E66, 0x77BAE6FD, 0xFFFFFFFF, 30, true, "Crystal-clear frosted dock chrome."),
        StylePreset("hs_studio_dark", "Studio Dark", "Precision monochrome industrial grid", true, FeatureTier.PRO, "Pro", 0xFFE2E8F0, 0xF212161F, 0xCC222938, 0x44FFFFFF, 0xFFF8FAFC, 20, true, "Cohesive minimal icon backing plates."),
        StylePreset("hs_twilight_indigo", "Twilight Indigo", "Deep twilight blue with soft glow", true, FeatureTier.PRO, "Pro", 0xFF818CF8, 0xD90E1330, 0xBF1E2554, 0x66A5B4FC, 0xFFEEF2FF, 26, true, "Custom indigo dock & widget tint."),
        StylePreset("hs_ocean_horizon", "Ocean Horizon", "Coastal cerulean calm workspace", true, FeatureTier.PRO, "Pro", 0xFF0EA5E9, 0xCC07243A, 0xAA133F5E, 0x557DD3FC, 0xFFE0F2FE, 26, true, "Deep marine gradient workspace."),
        StylePreset("hs_titanium_signature", "Titanium Signature", "Brushed warm titanium home experience", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFD6B98C, 0xF21B1916, 0xCC2E2922, 0x66D6B98C, 0xFFFAF5ED, 22, true, "Custom brushed titanium wallpaper set."),
        StylePreset("hs_liquid_optics", "Liquid Optics", "Glass-refracted curved dock and cards", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFE0F2FE, 0xB3193252, 0x992C5685, 0x99FFFFFF, 0xFFFFFFFF, 32, true, "Optical specular folder containers."),
        StylePreset("hs_cyber_edge", "Neon Edge", "Electric cyan accent grid", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF06B6D4, 0xF0080D1A, 0xCC131C36, 0xBB22D3EE, 0xFFECFEFF, 18, true, "Luminous edge icon outlines."),
        StylePreset("hs_cinema_warm", "Cinema Warm", "Warm dusk slate & rose highlights", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFFDA4AF, 0xD41B1522, 0xBA302238, 0x55FECDD3, 0xFFFFF1F2, 26, true, "Editorial warm cinema color grading."),
        StylePreset("hs_ultimate_horizon", "Ultimate Horizon", "Flagship full personalization theme", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF38BDF8, 0xCC081326, 0xAA1B385C, 0x887DD3FC, 0xFFFFFFFF, 32, true, "Unlocks complete adaptive dock styling.")
    )

    val storageThemes: List<StylePreset> = listOf(
        StylePreset("st_classic_ring", "Classic Ring", "Clean circular storage gauge card", false, FeatureTier.FREE, "Free", 0xFF38BDF8, 0xCC101C30, 0xAA1E2E4A, 0x44FFFFFF, 0xFFF8FAFC, 24, true),
        StylePreset("st_daylight_bars", "Daylight Bars", "Crisp light horizontal category bars", false, FeatureTier.FREE, "Free", 0xFF0284C7, 0xF5F8FAFC, 0xFFE2E8F0, 0x220F172A, 0xFF0F172A, 22, false),
        StylePreset("st_midnight_stats", "Midnight Stats", "High-contrast dark capacity overview", false, FeatureTier.FREE, "Free", 0xFF60A5FA, 0xF5070D1B, 0xFF131D30, 0x33FFFFFF, 0xFFF1F5F9, 20, true),
        StylePreset("st_arctic_meter", "Arctic Meter", "Cool ice-cyan segmented gauge", false, FeatureTier.FREE, "Free", 0xFF22D3EE, 0xCC0E2A3F, 0xAA18415E, 0x55A5F3FC, 0xFFECFEFF, 26, true),
        StylePreset("st_minimal_blocks", "Minimal Blocks", "Structured tile summary layout", false, FeatureTier.FREE, "Free", 0xFF34D399, 0xEE132524, 0xFF1F3B39, 0x446EE7B7, 0xFFF0FDF4, 24, true),
        StylePreset("st_ultra_glass", "Ultra Glass", "Translucent multi-ring dashboard", true, FeatureTier.PRO, "Pro", 0xFF7DD3FC, 0xBF0B1C34, 0x991C3658, 0x77BAE6FD, 0xFFFFFFFF, 28, true, "Specular frosted metric cards."),
        StylePreset("st_aurora_insights", "Aurora Insights", "Teal-violet gradient storage charts", true, FeatureTier.PRO, "Pro", 0xFF2DD4BF, 0xD10B2836, 0xC4231B45, 0x665EEAD4, 0xFFF0FDFA, 26, true, "Gradient analytical breakdown theme."),
        StylePreset("st_studio_telemetry", "Studio Telemetry", "Technical mono-styled capacity console", true, FeatureTier.PRO, "Pro", 0xFF94A3B8, 0xF2151C28, 0xFF222D3E, 0x5594A3B8, 0xFFF8FAFC, 18, true, "Precision monospace metric styling."),
        StylePreset("st_ocean_vault", "Ocean Vault", "Deep blue vault backup styling", true, FeatureTier.PRO, "Pro", 0xFF0EA5E9, 0xD9082032, 0xBF123B58, 0x6638BDF8, 0xFFE0F2FE, 26, true, "Vault-inspired layered backup cards."),
        StylePreset("st_indigo_pulse", "Indigo Pulse", "Twilight analytics dashboard theme", true, FeatureTier.PRO, "Pro", 0xFF818CF8, 0xEA0C1028, 0xFF1A214A, 0x55A5B4FC, 0xFFEEF2FF, 24, true, "Calm twilight analytics layout."),
        StylePreset("st_titanium_vault", "Titanium Vault", "Brushed warm metallic storage console", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFD6B98C, 0xF21B1A17, 0xFF2C2924, 0x66D6B98C, 0xFFFAF5ED, 20, true, "Industrial metallic storage theme."),
        StylePreset("st_liquid_crystal", "Liquid Crystal", "Optical glass curved meter dashboard", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFE0F2FE, 0xB3193252, 0x992D5685, 0x99FFFFFF, 0xFFFFFFFF, 30, true, "Liquid-glass refraction chart deck."),
        StylePreset("st_neon_grid", "Neon Edge", "High-contrast glowing cyan metrics", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF06B6D4, 0xF0091020, 0xFF141D35, 0xBB22D3EE, 0xFFECFEFF, 18, true, "High-visibility neon storage bars."),
        StylePreset("st_cinema_archive", "Cinema Archive", "Warm rose-slate media archive look", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFFDA4AF, 0xD01A1522, 0xBA2D2034, 0x55FECDD3, 0xFFFFF1F2, 26, true, "Refined media-first archive layout."),
        StylePreset("st_ultimate_cloud", "Ultimate Vault", "Flagship full-spectrum cloud console", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF38BDF8, 0xCC0A162B, 0xAA1D3A61, 0x887DD3FC, 0xFFFFFFFF, 32, true, "Flagship vault dashboard appearance.")
    )

    val experienceEditions: List<ExperienceEdition> = listOf(
        ExperienceEdition("ed_classic", "Classic Edition", "Timeless Minimal", "Balanced frosted glass banners, clean white gesture pill, and classic rounded deck.", false, FeatureTier.FREE, "Free", 0xFF38BDF8, 0xFF0F172A, "np_classic_glass", "nc_classic_frosted", "hi_classic_white", "as_classic_deck", "hs_liquid_blue", "st_classic_ring", 24, 1.0f, R.drawable.img_splash_hero_1798601313929),
        ExperienceEdition("ed_heritage", "Heritage Edition", "Crisp Daylight", "Light airy surfaces, high-legibility dark text, and subtle porcelain card shadows.", false, FeatureTier.FREE, "Free", 0xFF0284C7, 0xFFF1F5F9, "np_minimal_light", "nc_clean_daylight", "hi_adaptive_slate", "as_light_sheet", "hs_daylight_clean", "st_daylight_bars", 20, 0.9f, R.drawable.img_dashboard_bg_1798601315292),
        ExperienceEdition("ed_modern", "Modern Edition", "Obsidian Contrast", "Refined dark slate aesthetic with crisp vertical switcher stack and slim indicator.", false, FeatureTier.FREE, "Free", 0xFF60A5FA, 0xFF070D1B, "np_midnight_dark", "nc_obsidian_shade", "hi_slim_minimal", "as_vertical_stack", "hs_midnight_grid", "st_midnight_stats", 26, 1.0f, R.drawable.img_splash_hero_1798601313929),
        ExperienceEdition("ed_modern_pro", "Modern Pro Edition", "Arctic Glass", "Icy cyan frosted surfaces paired with a layered cascading app switcher deck.", false, FeatureTier.FREE, "Free", 0xFF22D3EE, 0xFF0E2A3F, "np_crystal_blur", "nc_arctic_mist", "hi_ice_accent", "as_layered_cards", "hs_soft_frost", "st_arctic_meter", 28, 1.05f, R.drawable.img_wallpaper_aurora_1798601325821),
        ExperienceEdition("ed_ultra", "Ultra Edition", "Emerald Pill", "Soft pill geometry, compact two-column app switcher, and calm jade highlights.", false, FeatureTier.FREE, "Free", 0xFF34D399, 0xFF0F2622, "np_modern_rounded", "nc_pill_stack", "hi_frost_glass", "as_compact_grid", "hs_emerald_calm", "st_minimal_blocks", 30, 0.95f, R.drawable.img_wallpaper_aurora_1798601325821),
        ExperienceEdition("ed_crystal", "Crystal Edition", "Specular Glass", "Multi-layered frosted transparency across notifications, dock, and storage console.", true, FeatureTier.PRO, "Pro", 0xFF7DD3FC, 0xFF0E223D, "np_ultra_glass", "nc_ultra_glass", "hi_dynamic_bevel", "as_ultra_glass", "hs_crystal_pro", "st_ultra_glass", 28, 1.1f, R.drawable.img_splash_hero_1798601313929),
        ExperienceEdition("ed_dynamic", "Dynamic Edition", "Adaptive Pill", "Floating pill banners, expanded hero app switcher cards, and indigo pulse gauge.", true, FeatureTier.PRO, "Pro", 0xFF818CF8, 0xFF0E1330, "np_dynamic_crystal", "nc_midnight_focus", "hi_indigo_halo", "as_expanded_focus", "hs_twilight_indigo", "st_indigo_pulse", 32, 1.15f, R.drawable.img_splash_hero_1798601313929),
        ExperienceEdition("ed_titanium", "Titanium Edition", "Brushed Metal", "Sculpted warm graphite surfaces with brushed champagne titanium trim throughout.", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFD6B98C, 0xFF1C1A17, "np_elegant_titanium", "nc_titanium_pro", "hi_titanium_gold", "as_titanium_deck", "hs_titanium_signature", "st_titanium_vault", 22, 1.0f, R.drawable.img_wallpaper_titanium_1798601328229),
        ExperienceEdition("ed_immersive", "Immersive Edition", "Spatial Horizon", "Wide floating ribbons with multi-depth layered cards and ocean-blue vault UI.", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF38BDF8, 0xFF0A162B, "np_ultimate_immersive", "nc_oceanic_depth", "hi_ultimate_beam", "as_ultimate_spatial", "hs_ultimate_horizon", "st_ultimate_cloud", 30, 1.1f, R.drawable.img_dashboard_bg_1798601315292),
        ExperienceEdition("ed_aurora", "Aurora Edition", "Northern Glass", "Atmospheric teal-to-violet gradient glass across every supported screen.", true, FeatureTier.PRO, "Pro", 0xFF2DD4BF, 0xFF0A2530, "np_aurora_translucent", "nc_aurora_veil", "hi_aurora_glow", "as_aurora_carousel", "hs_aurora_glass", "st_aurora_insights", 28, 1.1f, R.drawable.img_wallpaper_aurora_1798601325821),
        ExperienceEdition("ed_glass", "Glass Edition", "Liquid Optics", "Refractive pearl-silver glass styling inspired by modern translucent interfaces.", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFE0F2FE, 0xFF193252, "np_liquid_glass", "nc_liquid_pearl", "hi_liquid_prism", "as_liquid_depth", "hs_liquid_optics", "st_liquid_crystal", 32, 1.15f, R.drawable.img_dashboard_bg_1798601315292),
        ExperienceEdition("ed_cinematic", "Cinematic Edition", "Editorial Warmth", "Warm rose-plum dark diffusion with relaxed editorial typography and wide cards.", true, FeatureTier.ULTIMATE, "Ultimate", 0xFFFDA4AF, 0xFF1B1522, "np_cinematic_blur", "nc_velvet_cinema", "hi_rose_quartz", "as_cinema_stack", "hs_cinema_warm", "st_cinema_archive", 26, 1.05f, R.drawable.img_wallpaper_titanium_1798601328229),
        ExperienceEdition("ed_advanced_pro", "Advanced Pro Edition", "Studio Precision", "High-density studio telemetry styling with elevated vertical switcher deck.", true, FeatureTier.PRO, "Pro", 0xFF94A3B8, 0xFF151C28, "np_floating_pro", "nc_studio_slate", "hi_chrome_line", "as_studio_depth", "hs_studio_dark", "st_studio_telemetry", 20, 0.9f, R.drawable.img_dashboard_bg_1798601315292),
        ExperienceEdition("ed_ultimate", "Ultimate Edition", "Electric Precision", "Sharp high-contrast neon-edge perimeter styling for rapid visual scanning.", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF06B6D4, 0xFF080D1A, "np_neon_edge", "nc_prism_edge", "hi_neon_cyan", "as_neon_arcade", "hs_cyber_edge", "st_neon_grid", 18, 0.85f, R.drawable.img_wallpaper_aurora_1798601325821),
        ExperienceEdition("ed_signature", "Signature Edition", "Deep Space Flagship", "Ultra-dark indigo flagship configuration pairing deep contrast with smooth flow.", true, FeatureTier.ULTIMATE, "Ultimate", 0xFF93C5FD, 0xFF050814, "np_deep_space", "nc_signature_air", "hi_emerald_pulse", "as_night_minimal", "hs_ocean_horizon", "st_ocean_vault", 28, 1.0f, R.drawable.img_splash_hero_1798601313929)
    )

    val experiencePlans: List<StorePlan> = listOf(
        StorePlan(
            id = "plan_pro_monthly",
            title = "Pro Monthly",
            billingLabel = "Per month • Cancel anytime",
            priceGhs = "GHS 25",
            usdApprox = "≈ $1.60/mo",
            badge = "Flexible",
            highlights = listOf(
                "Unlocks 5 Pro presets per feature (30 total Pro styles)",
                "Unlocks 5 Pro Experience Editions",
                "Custom Notification Center blur, spacing & typography",
                "Expanded App Switcher focus & studio layouts"
            ),
            valueNote = "Priced competitively below typical GHS 40–65/mo launcher subscriptions in Ghana while covering maintenance, design updates, and store fees.",
            providerNote = "Google Play Billing or merchant-verified Ghanaian Mobile Money (Paystack/Hubtel) with server-side webhook verification."
        ),
        StorePlan(
            id = "plan_pro_annual",
            title = "Pro Annual",
            billingLabel = "Per year • Save 34%",
            priceGhs = "GHS 199",
            usdApprox = "≈ $12.80/yr",
            badge = "Best Value",
            highlights = listOf(
                "Everything in Pro Monthly for 12 full months",
                "Equivalent to GHS 16.58 per month",
                "Priority compatibility updates for new Android versions",
                "Receipt archiving and instant purchase restoration"
            ),
            valueNote = "Ideal annual commitment that reduces payment gateway fees per transaction and funds continuous OS-update compatibility.",
            providerNote = "Auto-renewable only through official Google Play Billing; Mobile Money uses non-renewing prepaid 12-month passes."
        ),
        StorePlan(
            id = "plan_pro_onetime",
            title = "Pro One-Time",
            billingLabel = "Single payment • Pro tier",
            priceGhs = "GHS 349",
            usdApprox = "≈ $22.50 once",
            badge = "No Subscription",
            highlights = listOf(
                "Permanent unlock of all Pro styles & editions",
                "Zero recurring monthly or annual charges",
                "Restorable on new Android devices via verified receipt"
            ),
            valueNote = "Benchmarked at ~1.75× Pro Annual to stay sustainable for ongoing on-device engine support without recurring revenue.",
            providerNote = "Non-consumable in-app product verified server-side before entitlement activation."
        ),
        StorePlan(
            id = "plan_ultimate_lifetime",
            title = "Ultimate Lifetime",
            billingLabel = "Single payment • All 15 styles",
            priceGhs = "GHS 599",
            usdApprox = "≈ $38.60 once",
            badge = "Flagship",
            highlights = listOf(
                "Unlocks ALL 15 styles across all 6 engines (90 presets total)",
                "All 15 Experience Editions including Titanium, Liquid Glass & Signature",
                "Full visual customization controls & future design packs",
                "Note: Does not include paid cloud storage infrastructure"
            ),
            valueNote = "Separated from cloud storage so one-time buyers never subsidize ongoing recurring cloud storage server bills.",
            providerNote = "Requires verified backend receipt signature; never unlocked client-side without provider confirmation."
        )
    )

    val cloudStoragePlans: List<StorePlan> = listOf(
        StorePlan(
            id = "cloud_saf_local",
            title = "Device Folder Backup (SAF)",
            billingLabel = "Free • Bring your own destination",
            priceGhs = "GHS 0",
            usdApprox = "No subscription",
            badge = "Available Now",
            highlights = listOf(
                "Back up selected files directly to SD card, USB OTG, or a mounted Drive folder",
                "Real SHA-256 duplicate scanning & WorkManager scheduling",
                "100% on-device privacy — zero app server uploads"
            ),
            valueNote = "Uses Android Storage Access Framework directly without artificial limits or fictional storage quotas.",
            providerNote = "Local/mounted Android DocumentsProvider (no recurring cloud bill).",
            isCloudPlan = true,
            quotaLabel = "Depends on chosen drive"
        ),
        StorePlan(
            id = "cloud_50gb",
            title = "Cloud Vault 50 GB",
            billingLabel = "Proposed monthly • Requires live backend",
            priceGhs = "GHS 35 / mo",
            usdApprox = "≈ $2.25/mo",
            badge = "Provider-Backed",
            highlights = listOf(
                "50 GB real cloud object storage (not device internal RAM/ROM)",
                "Encrypted HTTPS upload & selective restore",
                "Cancel anytime; 30-day download grace window"
            ),
            valueNote = "Covers raw object storage (~$0.02–0.026/GB-mo), egress bandwidth, backups, payment processing fees (~2–3%), and FX margin.",
            providerNote = "Requires connecting Google Cloud Storage / S3 / Google Drive API backend via verified merchant account.",
            isCloudPlan = true,
            quotaLabel = "50 GB remote"
        ),
        StorePlan(
            id = "cloud_200gb",
            title = "Cloud Vault 200 GB",
            billingLabel = "Proposed monthly • Requires live backend",
            priceGhs = "GHS 85 / mo",
            usdApprox = "≈ $5.50/mo",
            badge = "Popular Quota",
            highlights = listOf(
                "200 GB remote backup storage for photos & archives",
                "Versioned restore checkpoints & integrity checksums",
                "Explicit per-folder upload consent"
            ),
            valueNote = "Priced in line with regional cloud storage tiers while covering real bandwidth & redundant object storage costs.",
            providerNote = "Requires live authenticated cloud storage backend. No fake storage is simulated when offline.",
            isCloudPlan = true,
            quotaLabel = "200 GB remote"
        )
    )

    fun findNotificationPopup(id: String): StylePreset =
        notificationPopupStyles.find { it.id == id } ?: notificationPopupStyles.first()

    fun findNotificationCenter(id: String): StylePreset =
        notificationCenterStyles.find { it.id == id } ?: notificationCenterStyles.first()

    fun findHomeIndicator(id: String): StylePreset =
        homeIndicatorStyles.find { it.id == id } ?: homeIndicatorStyles.first()

    fun findAppSwitcher(id: String): StylePreset =
        appSwitcherStyles.find { it.id == id } ?: appSwitcherStyles.first()

    fun findHomeTheme(id: String): StylePreset =
        homeScreenThemes.find { it.id == id } ?: homeScreenThemes.first()

    fun findStorageTheme(id: String): StylePreset =
        storageThemes.find { it.id == id } ?: storageThemes.first()

    fun findEdition(id: String): ExperienceEdition =
        experienceEditions.find { it.id == id } ?: experienceEditions.first()
}
