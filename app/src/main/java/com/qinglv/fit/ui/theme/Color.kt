package com.qinglv.fit.ui.theme

import androidx.compose.ui.graphics.Color
import com.qinglv.fit.data.model.BodyMetric

val TrainingInk = Color(0xFF093F38)
val TrainingMint = Color(0xFFA1F4CE)

// 操作统一用青绿，蓝紫区分体重和体脂，橙色标记有氧数据。
val AppleBg = Color(0xFFF3F7F5)
val AppleCard = Color.White
val AppleFill = Color(0xFFDCE9E6)
val AppleFillSoft = Color(0xFFEAF3F1)
val AppleSeparator = Color(0xFFDFEAE5)
val AppleObsidian = Color(0xFF00594F)
val AppleLabel = Color(0xFF102D2B)
val AppleSecondary = Color(0xFF425E62)
val AppleTertiary = Color(0xFF536D71)
val MineralBlue = Color(0xFF165CB9)
val MineralBlueSoft = Color(0xFFE4EFFF)
val SlateViolet = Color(0xFF7040B9)
val SlateVioletSoft = Color(0xFFF1E9FF)
val BotanicalGreen = Color(0xFF006D59)
val BotanicalGreenLight = Color(0xFF17BD93)
val BotanicalGreenSoft = Color(0xFFD5F5E9)

fun BodyMetric.accentColor() = when (id) {
    "weight" -> MineralBlue
    "body_fat" -> SlateViolet
    else -> Color(colorHex)
}

val EditorialCrimson = Color(0xFFB52E50)
val EditorialCrimsonLight = Color(0xFFEA6684)
val EditorialCrimsonSoft = Color(0xFFFCE9EF)

val BurnishedAmber = Color(0xFFA3450B)
val BurnishedAmberLight = Color(0xFFF58942)
val BurnishedAmberSoft = Color(0xFFFFECD9)

val AppleRed = Color(0xFFB33140)
val AppleRedSoft = Color(0xFFFCEAED)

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
val SageDark = Color(0xFF135F47)
val SageSoft = BotanicalGreenSoft
val AmberTerracotta = BurnishedAmber
val AmberSoft = BurnishedAmberSoft
val DustyBlue = SlateViolet
val DustyBlueSoft = SlateVioletSoft
val SoftCoral = AppleRed
val SoftCoralBg = AppleRedSoft
