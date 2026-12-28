package io.github.caffelatte23.curio.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private fun style(size: Int, weight: FontWeight, lineHeight: Double) =
    TextStyle(fontSize = size.sp, fontWeight = weight, lineHeight = lineHeight.em)

/** 文字の大きさ・太さ・行送り。実機では大きく見えるので、画面デザインの数字より一段小さくしている。 */
internal val CurioTypography = Typography(
    // 案の詳細の題名
    headlineSmall = style(20, FontWeight.Black, 1.4),
    // 画面の見出し
    titleLarge = style(20, FontWeight.Black, 1.4),
    // 大きいボタンと、表紙の題名
    titleMedium = style(15, FontWeight.Black, 1.4),
    // 節の見出し
    titleSmall = style(12, FontWeight.Bold, 1.4),
    // 一覧の題名と入力欄
    bodyLarge = style(14, FontWeight.Normal, 1.4),
    // 本文
    bodyMedium = style(13, FontWeight.Normal, 1.7),
    // 補足
    bodySmall = style(11, FontWeight.Normal, 1.4),
    // 小さいボタン
    labelLarge = style(12, FontWeight.Bold, 1.4),
    // タブ
    labelMedium = style(11, FontWeight.Normal, 1.4),
    // 印
    labelSmall = style(10, FontWeight.Bold, 1.4),
)
