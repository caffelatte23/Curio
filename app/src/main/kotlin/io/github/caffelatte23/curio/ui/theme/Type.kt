package io.github.caffelatte23.curio.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private fun style(size: Int, weight: FontWeight, lineHeight: Double) =
    TextStyle(fontSize = size.sp, fontWeight = weight, lineHeight = lineHeight.em)

/** 文字の大きさ・太さ・行送り。 */
internal val CurioTypography = Typography(
    // 案の詳細の題名
    headlineSmall = style(23, FontWeight.Black, 1.4),
    // 画面の見出し
    titleLarge = style(22, FontWeight.Black, 1.4),
    // 大きいボタンと、表紙の題名
    titleMedium = style(16, FontWeight.Black, 1.4),
    // 節の見出し
    titleSmall = style(13, FontWeight.Bold, 1.4),
    // 一覧の題名と入力欄
    bodyLarge = style(15, FontWeight.Normal, 1.6),
    // 本文
    bodyMedium = style(14, FontWeight.Normal, 1.8),
    // 補足
    bodySmall = style(12, FontWeight.Normal, 1.6),
    // 小さいボタン
    labelLarge = style(13, FontWeight.Bold, 1.4),
    // タブ
    labelMedium = style(12, FontWeight.Normal, 1.4),
    // 印
    labelSmall = style(11, FontWeight.Bold, 1.4),
)
