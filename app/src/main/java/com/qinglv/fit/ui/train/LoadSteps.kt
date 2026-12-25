package com.qinglv.fit.ui.train

import java.math.BigDecimal

internal enum class LoadStep(val min: String, val max: String, val increment: String) {
    SETS("1", "99", "1"),
    REPS("1", "999", "1"),
    WEIGHT("0", "999.99", "0.5");

    private val pattern = if (this.increment == "1") Regex("[0-9]{0,${max.length}}")
        else Regex("[0-9]{0,3}([.,][0-9]{0,2})?")

    fun accepts(raw: String) = pattern.matches(raw)

    fun adjust(raw: String, increase: Boolean): String? {
        val current = raw.replace(',', '.').toBigDecimalOrNull()
        if (current == null && !increase) return null
        val step = BigDecimal(increment)
        val next = if (increase) (current ?: BigDecimal.ZERO) + step else current!! - step
        val bounded = next.coerceIn(BigDecimal(min), BigDecimal(max))
        return if (current != null && bounded.compareTo(current) == 0) null
            else bounded.stripTrailingZeros().toPlainString()
    }
}
