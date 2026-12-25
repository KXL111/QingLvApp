package com.qinglv.fit.ui.theme

import androidx.compose.ui.graphics.Color
import com.qinglv.fit.data.model.BodyMetric

// 操作统一用青绿，蓝紫区分体重和体脂，橙色标记有氧数据。
val AppleBg = Color(0xFFF5F7FB)
val AppleCard = Color.White
val AppleFill = Color(0xFFE3E8F2)
val AppleFillSoft = Color(0xFFF0F3FA)
val AppleSeparator = Color(0xFFE4E9F1)
val AppleObsidian = Color(0xFF00645C)
val AppleLabel = Color(0xFF17243B)
val AppleSecondary = Color(0xFF51617A)
val AppleTertiary = Color(0xFF606F86)
val MineralBlue = Color(0xFF285ED8)
val MineralBlueSoft = Color(0xFFE5F0FF)
val SlateViolet = Color(0xFF7043CF)
val SlateVioletSoft = Color(0xFFEFE9FF)
val BotanicalGreen = Color(0xFF00735F)
val BotanicalGreenLight = Color(0xFF18D6A3)
val BotanicalGreenSoft = Color(0xFFD4F9EB)

fun BodyMetric.accentColor() = when (id) {
    "weight" -> MineralBlue
    "body_fat" -> SlateViolet
    else -> Color(colorHex)
}

val EditorialCrimson = Color(0xFFD63B4C)
val EditorialCrimsonLight = Color(0xFFEB6B7A)
val EditorialCrimsonSoft = Color(0xFFFDECEF)

val BurnishedAmber = Color(0xFFB24112)
val BurnishedAmberLight = Color(0xFFFF8246)
val BurnishedAmberSoft = Color(0xFFFFEADB)

val AppleRed = Color(0xFFC94442)
val AppleRedSoft = Color(0xFFFCEEEF)

// 统一语义别名
val AppleBlue = MineralBlue
val AppleBlueSoft = MineralBlueSoft
val AppleIndigo = SlateViolet
val AppleIndigoSoft = SlateVioletSoft
val AppleGreen = BotanicalGreen
val AppleGreenLight = BotanicalGreenLight
val AppleGreenSoft = BotanicalGreenSoft
val ApplePink = EditorialCrimson
val ApplePinkLight = EditorialCrimsonLight
val ApplePinkSoft = EditorialCrimsonSoft
val AppleOrange = BurnishedAmber
val AppleOrangeLight = BurnishedAmberLight
val AppleOrangeSoft = BurnishedAmberSoft

val WarmPorcelain = AppleBg
val PureIvory = AppleCard
val SoftLinen = AppleFillSoft
val HairlineSand = AppleSeparator
val InkCharcoal = AppleLabel
val InkSlate = AppleSecondary
val InkMist = AppleTertiary
val SageGreen = BotanicalGreen
val SageDark = Color(0xFF1F6E43)
val SageSoft = BotanicalGreenSoft
val AmberTerracotta = BurnishedAmber
val AmberSoft = BurnishedAmberSoft
val DustyBlue = SlateViolet
val DustyBlueSoft = SlateVioletSoft
val SoftCoral = AppleRed
val SoftCoralBg = AppleRedSoft
