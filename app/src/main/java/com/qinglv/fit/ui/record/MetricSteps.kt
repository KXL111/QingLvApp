package com.qinglv.fit.ui.record

import kotlin.math.roundToInt

// 与记录表单的两位小数精度一致，也保留手输值的小数部分。
internal fun stepMetric(value: Double, step: Double, direction: Int, min: Double, max: Double): Double =
    (((value + step * direction) * 100).roundToInt() / 100.0).coerceIn(min, max)
