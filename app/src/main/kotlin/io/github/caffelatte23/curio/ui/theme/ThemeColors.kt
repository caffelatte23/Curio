package io.github.caffelatte23.curio.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 夜の美術館（標準） */
internal val NightColors = CurioColors(
    isLight = false,
    background = Color(0xFF07080D),
    glow = listOf(
        Linear(180, Stop(Color(0xFF0C0E16), 0f), Stop(Color(0xFF07080D), 1f)),
        Glow(0.9f, 0.5f, 1.05f, 0.45f, Stop(Color(0x1FD69452), 0f), Stop(Color.Transparent, 0.6f)),
        Glow(1.2f, 0.6f, 0.15f, -0.05f, Stop(Color(0x336076FF), 0f), Stop(Color.Transparent, 0.6f)),
    ),
    surface = Color(0xFF0B0C12),
    ink = Color(0xFFF3F1EC),
    sub = Color(0xFFC9C5BD),
    muted = Color(0xFF8E8A84),
    gold = Color(0xFFE9C48A),
    glass = Color(0x0FFFFFFF),
    glassStrong = Color(0xB81C1E28),
    glassBorder = Color(0x1AFFFFFF),
    dash = Color(0x29FFFFFF),
    nav = Color(0xB80C0D13),
    navBorder = Color(0x12FFFFFF),
    accent = Linear(145, Stop(Color(0xFFF6D49B), 0f), Stop(Color(0xFFE39A55), 0.48f), Stop(Color(0xFFC0612E), 1f)),
    onAccent = Color(0xFF2A1608),
    accentShadow = DropShadow(6.dp, 18.dp, Color(0x59E28C46)),
    accentHighlight = Color(0x8CFFFFFF),
    button = Color(0x0FFFFFFF),
    onButton = Color(0xFFE8E5DF),
    notice = Color(0xFF8FB0FF),
    noticeInk = Color(0xFFA9C1FF),
    covers = Covers(
        backend = Cover(
            Linear(165, Stop(Color(0xFF2C4F96), 0f), Stop(Color(0xFF172B5C), 0.46f), Stop(Color(0xFF0A1430), 1f)),
            Color(0x8C78AAFF),
        ),
        oss = Cover(
            Linear(165, Stop(Color(0xFF2E8A70), 0f), Stop(Color(0xFF134235), 0.48f), Stop(Color(0xFF08211A), 1f)),
            Color(0x736EE6B4),
        ),
        mobile = Cover(
            Linear(165, Stop(Color(0xFF7656B4), 0f), Stop(Color(0xFF33225A), 0.48f), Stop(Color(0xFF170F2B), 1f)),
            Color(0x80C8A0FF),
        ),
        design = Cover(
            Linear(165, Stop(Color(0xFFB5583F), 0f), Stop(Color(0xFF5A2418), 0.48f), Stop(Color(0xFF2A0F0A), 1f)),
            Color(0x80FFAA78),
        ),
        cli = Cover(
            Linear(165, Stop(Color(0xFF4C4E58), 0f), Stop(Color(0xFF22232A), 0.48f), Stop(Color(0xFF101115), 1f)),
            Color(0x59C8D2E6),
        ),
    ),
    cover = CoverLook(
        ink = Color(0xFFFFFFFF),
        sub = Color(0xC7FFFFFF),
        sheen = Linear(160, Stop(Color(0x29FFFFFF), 0f), Stop(Color(0x08FFFFFF), 0.32f), Stop(Color(0x00FFFFFF), 0.5f)),
        scrim = Linear(180, Stop(Color.Transparent, 0.4f), Stop(Color(0x8C04050A), 0.72f), Stop(Color(0xD104050A), 1f)),
    ),
)

/** 朝の窓辺 */
internal val DawnColors = CurioColors(
    isLight = true,
    background = Color(0xFFEEF1F7),
    glow = listOf(
        Linear(180, Stop(Color(0xFFF6F7FA), 0f), Stop(Color(0xFFE9ECF3), 1f)),
        Glow(0.9f, 0.5f, 0f, 1.05f, Stop(Color(0xB3C8EEDE), 0f), Stop(Color(0x00C8EEDE), 0.6f)),
        Glow(0.8f, 0.5f, 1.05f, 0.4f, Stop(Color(0xB3BACEFF), 0f), Stop(Color(0x00BACEFF), 0.6f)),
        Glow(0.9f, 0.55f, 0.1f, 0f, Stop(Color(0xBFFFCEB4), 0f), Stop(Color(0x00FFCEB4), 0.6f)),
    ),
    surface = Color(0xFFF4F5F9),
    ink = Color(0xFF1E2230),
    sub = Color(0xFF4A5063),
    muted = Color(0xFF5F6578),
    gold = Color(0xFFA85E22),
    glass = Color(0x8CFFFFFF),
    glassStrong = Color(0xD9FFFFFF),
    glassBorder = Color(0xD9FFFFFF),
    dash = Color(0x2E1E2230),
    nav = Color(0x9EFFFFFF),
    navBorder = Color(0xE6FFFFFF),
    accent = Linear(145, Stop(Color(0xFFFFD2B4), 0f), Stop(Color(0xFFF29468), 0.52f), Stop(Color(0xFFDA643E), 1f)),
    onAccent = Color(0xFF3A160A),
    accentShadow = DropShadow(8.dp, 20.dp, Color(0x52DA643E)),
    accentHighlight = Color(0xB3FFFFFF),
    button = Color(0xB8FFFFFF),
    onButton = Color(0xFF4A5063),
    notice = Color(0xFF5B79D9),
    noticeInk = Color(0xFF4566C9),
    covers = Covers(
        backend = Cover(
            Linear(160, Stop(Color(0xFF9CBBFF), 0f), Stop(Color(0xFF5D80E2), 0.5f), Stop(Color(0xFF3B55B2), 1f)),
            Color(0x99FFFFFF),
        ),
        oss = Cover(
            Linear(160, Stop(Color(0xFF8CDCC0), 0f), Stop(Color(0xFF3EA383), 0.5f), Stop(Color(0xFF22745C), 1f)),
            Color(0x8CFFFFFF),
        ),
        mobile = Cover(
            Linear(160, Stop(Color(0xFFD0B4FF), 0f), Stop(Color(0xFF8F6CE0), 0.5f), Stop(Color(0xFF6143B2), 1f)),
            Color(0x8CFFFFFF),
        ),
        design = Cover(
            Linear(160, Stop(Color(0xFFFFBEA4), 0f), Stop(Color(0xFFEC7C60), 0.5f), Stop(Color(0xFFC2523C), 1f)),
            Color(0x8CFFFFFF),
        ),
        cli = Cover(
            Linear(160, Stop(Color(0xFFC3C8D4), 0f), Stop(Color(0xFF7C8396), 0.5f), Stop(Color(0xFF4E5466), 1f)),
            Color(0x80FFFFFF),
        ),
    ),
    cover = CoverLook(
        ink = Color(0xFFFFFFFF),
        sub = Color(0xE6FFFFFF),
        sheen = Linear(
            160,
            Stop(Color(0x66FFFFFF), 0f),
            Stop(Color(0x14FFFFFF), 0.35f),
            Stop(Color(0x00FFFFFF), 0.55f),
        ),
        scrim = Linear(
            180,
            Stop(Color.Transparent, 0.42f),
            Stop(Color(0x61161A34), 0.76f),
            Stop(Color(0x99161A34), 1f),
        ),
    ),
)

/** 夕暮れ */
internal val DuskColors = CurioColors(
    isLight = false,
    background = Color(0xFF120C1A),
    glow = listOf(
        Linear(180, Stop(Color(0xFF1C1230), 0f), Stop(Color(0xFF120C1A), 0.55f), Stop(Color(0xFF1E0F18), 1f)),
        Glow(0.9f, 0.5f, 0f, -0.05f, Stop(Color(0x528C50C8), 0f), Stop(Color(0x008C50C8), 0.6f)),
        Glow(1.2f, 0.55f, 0.5f, 1.12f, Stop(Color(0x61FF8C5A), 0f), Stop(Color(0x00FF8C5A), 0.6f)),
    ),
    surface = Color(0xFF160E20),
    ink = Color(0xFFFBEFE8),
    sub = Color(0xFFE0C9C4),
    muted = Color(0xFFA893A0),
    gold = Color(0xFFFFC08A),
    glass = Color(0x12FFE6DC),
    glassStrong = Color(0xD128182C),
    glassBorder = Color(0x29FFC8BE),
    dash = Color(0x33FFC8BE),
    nav = Color(0xC2160E1C),
    navBorder = Color(0x1AFFC8BE),
    accent = Linear(145, Stop(Color(0xFFFFD3A1), 0f), Stop(Color(0xFFFF8C6B), 0.5f), Stop(Color(0xFFE0457A), 1f)),
    onAccent = Color(0xFF2A0A14),
    accentShadow = DropShadow(6.dp, 18.dp, Color(0x59FF786E)),
    accentHighlight = Color(0x8CFFFFFF),
    button = Color(0x12FFE6DC),
    onButton = Color(0xFFEBDDD8),
    notice = Color(0xFF9C8CF0),
    noticeInk = Color(0xFFB9AEFF),
    covers = Covers(
        backend = Cover(
            Linear(165, Stop(Color(0xFF5B6BD6), 0f), Stop(Color(0xFF3A2C7A), 0.5f), Stop(Color(0xFF1C1338), 1f)),
            Color(0x7AFFAA8C),
        ),
        oss = Cover(
            Linear(165, Stop(Color(0xFF3FA68E), 0f), Stop(Color(0xFF24506A), 0.5f), Stop(Color(0xFF13213A), 1f)),
            Color(0x73FFB48C),
        ),
        mobile = Cover(
            Linear(165, Stop(Color(0xFFB068D0), 0f), Stop(Color(0xFF5A2C7A), 0.5f), Stop(Color(0xFF25123A), 1f)),
            Color(0x73FFB496),
        ),
        design = Cover(
            Linear(165, Stop(Color(0xFFFF8A6A), 0f), Stop(Color(0xFFB0386A), 0.5f), Stop(Color(0xFF4A1530), 1f)),
            Color(0x80FFD2A0),
        ),
        cli = Cover(
            Linear(165, Stop(Color(0xFF7A6A8C), 0f), Stop(Color(0xFF3A2E48), 0.5f), Stop(Color(0xFF1A1422), 1f)),
            Color(0x61FFB496),
        ),
    ),
    cover = CoverLook(
        ink = Color(0xFFFFFFFF),
        sub = Color(0xD1FFFFFF),
        sheen = Linear(160, Stop(Color(0x2EFFDCC8), 0f), Stop(Color(0x08FFDCC8), 0.32f), Stop(Color(0x00FFDCC8), 0.5f)),
        scrim = Linear(180, Stop(Color.Transparent, 0.4f), Stop(Color(0x8C140818), 0.72f), Stop(Color(0xD1140818), 1f)),
    ),
)

/** 青磁 */
internal val CeladonColors = CurioColors(
    isLight = true,
    background = Color(0xFFE7EEEA),
    glow = listOf(
        Linear(180, Stop(Color(0xFFEFF4F1), 0f), Stop(Color(0xFFDCE6E1), 1f)),
        Glow(0.9f, 0.55f, 1f, 1.05f, Stop(Color(0x618CB9A8), 0f), Stop(Color(0x008CB9A8), 0.6f)),
        Glow(1f, 0.55f, 0.25f, -0.1f, Stop(Color(0xF2FFFFFF), 0f), Stop(Color(0x00FFFFFF), 0.6f)),
    ),
    surface = Color(0xFFEEF3F0),
    ink = Color(0xFF1B2A26),
    sub = Color(0xFF455852),
    muted = Color(0xFF56685F),
    gold = Color(0xFF7E5F24),
    glass = Color(0x99FFFFFF),
    glassStrong = Color(0xE0FFFFFF),
    glassBorder = Color(0xE6FFFFFF),
    dash = Color(0x2E1B2A26),
    nav = Color(0xB8F0F5F2),
    navBorder = Color(0xE6FFFFFF),
    accent = Linear(145, Stop(Color(0xFFF7D9B8), 0f), Stop(Color(0xFFD98E5E), 0.5f), Stop(Color(0xFFA85A34), 1f)),
    onAccent = Color(0xFF2E1406),
    accentShadow = DropShadow(8.dp, 18.dp, Color(0x4DA85A34)),
    accentHighlight = Color(0xB3FFFFFF),
    button = Color(0xBFFFFFFF),
    onButton = Color(0xFF455852),
    notice = Color(0xFF4F75AE),
    noticeInk = Color(0xFF3F669E),
    covers = Covers(
        backend = Cover(
            Linear(160, Stop(Color(0xFF7C9ED0), 0f), Stop(Color(0xFF3C6098), 0.5f), Stop(Color(0xFF223E6A), 1f)),
            Color(0x80FFFFFF),
        ),
        oss = Cover(
            Linear(160, Stop(Color(0xFFA6CFBF), 0f), Stop(Color(0xFF5E9886), 0.5f), Stop(Color(0xFF36695A), 1f)),
            Color(0x80FFFFFF),
        ),
        mobile = Cover(
            Linear(160, Stop(Color(0xFFC2AEDD), 0f), Stop(Color(0xFF7D67A8), 0.5f), Stop(Color(0xFF54437A), 1f)),
            Color(0x80FFFFFF),
        ),
        design = Cover(
            Linear(160, Stop(Color(0xFFEDAE88), 0f), Stop(Color(0xFFC06E46), 0.5f), Stop(Color(0xFF8A4426), 1f)),
            Color(0x80FFFFFF),
        ),
        cli = Cover(
            Linear(160, Stop(Color(0xFFB2B9B6), 0f), Stop(Color(0xFF6E7773), 0.5f), Stop(Color(0xFF474E4B), 1f)),
            Color(0x73FFFFFF),
        ),
    ),
    cover = CoverLook(
        ink = Color(0xFFFFFFFF),
        sub = Color(0xE6FFFFFF),
        sheen = Glow(
            1.2f,
            0.6f,
            0.2f,
            0f,
            Stop(Color(0x7AFFFFFF), 0f),
            Stop(Color(0x1AFFFFFF), 0.4f),
            Stop(Color(0x00FFFFFF), 0.62f),
        ),
        scrim = Linear(
            180,
            Stop(Color.Transparent, 0.45f),
            Stop(Color(0x570A1E1A), 0.78f),
            Stop(Color(0x940A1E1A), 1f),
        ),
    ),
)

/** 墨と金 */
internal val SumiColors = CurioColors(
    isLight = false,
    background = Color(0xFF080808),
    glow = listOf(
        Linear(180, Stop(Color(0xFF131210), 0f), Stop(Color(0xFF070707), 1f)),
        Glow(0.8f, 0.4f, 1f, 1f, Stop(Color(0x12C9A96A), 0f), Stop(Color.Transparent, 0.6f)),
        Glow(1.1f, 0.55f, 0.5f, -0.1f, Stop(Color(0x2EC9A96A), 0f), Stop(Color.Transparent, 0.6f)),
    ),
    surface = Color(0xFF0B0B0B),
    ink = Color(0xFFEFE9DD),
    sub = Color(0xFFC2B9A7),
    muted = Color(0xFF968D7C),
    gold = Color(0xFFD8B77A),
    glass = Color(0x0DFFF5E1),
    glassStrong = Color(0xD9181613),
    glassBorder = Color(0x3DD6B678),
    dash = Color(0x40D6B678),
    nav = Color(0xD10A0A0A),
    navBorder = Color(0x24D6B678),
    accent = Linear(145, Stop(Color(0xFFF4E2B0), 0f), Stop(Color(0xFFCBA460), 0.5f), Stop(Color(0xFF8E6A2E), 1f)),
    onAccent = Color(0xFF1E1608),
    accentShadow = DropShadow(6.dp, 18.dp, Color(0x4DC9A15C)),
    accentHighlight = Color(0x99FFFAE6),
    button = Color(0x0DFFF5E1),
    onButton = Color(0xFFE3DCCD),
    notice = Color(0xFFC9D2E3),
    noticeInk = Color(0xFFC9D2E3),
    covers = Covers(
        backend = Cover(
            Linear(165, Stop(Color(0xFF2B303B), 0f), Stop(Color(0xFF15171D), 0.55f), Stop(Color(0xFF0A0B0E), 1f)),
            Color(0x42D8B77A),
        ),
        oss = Cover(
            Linear(165, Stop(Color(0xFF2A342F), 0f), Stop(Color(0xFF141A17), 0.55f), Stop(Color(0xFF0A0D0B), 1f)),
            Color(0x42D8B77A),
        ),
        mobile = Cover(
            Linear(165, Stop(Color(0xFF312B38), 0f), Stop(Color(0xFF17141B), 0.55f), Stop(Color(0xFF0C0A0E), 1f)),
            Color(0x42D8B77A),
        ),
        design = Cover(
            Linear(165, Stop(Color(0xFF3A2C27), 0f), Stop(Color(0xFF1C1512), 0.55f), Stop(Color(0xFF0E0A09), 1f)),
            Color(0x47D8B77A),
        ),
        cli = Cover(
            Linear(165, Stop(Color(0xFF2E2D2A), 0f), Stop(Color(0xFF161514), 0.55f), Stop(Color(0xFF0B0B0A), 1f)),
            Color(0x3DD8B77A),
        ),
    ),
    cover = CoverLook(
        ink = Color(0xFFF5EEDF),
        sub = Color(0xC2F5EEDF),
        sheen = Linear(160, Stop(Color(0x1FFFF0D2), 0f), Stop(Color(0x05FFF0D2), 0.32f), Stop(Color(0x00FFF0D2), 0.5f)),
        scrim = Linear(180, Stop(Color.Transparent, 0.4f), Stop(Color(0x80000000), 0.72f), Stop(Color(0xCC000000), 1f)),
    ),
)
