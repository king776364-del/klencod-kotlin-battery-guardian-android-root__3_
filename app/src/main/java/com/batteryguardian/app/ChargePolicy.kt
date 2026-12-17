package com.batteryguardian.app

data class ChargePolicy(
    val enabled: Boolean = false,
    val stopAtPercent: Int = 80,
    val resumeAtPercent: Int = 20
) {
    fun validate(): String? = when {
        stopAtPercent !in 50..100 -> "نسبة الإيقاف يجب أن تكون بين 50 و100"
        resumeAtPercent !in 5 until stopAtPercent -> "نسبة إعادة الشحن يجب أن تكون أقل من نسبة الإيقاف"
        else -> null
    }
}
