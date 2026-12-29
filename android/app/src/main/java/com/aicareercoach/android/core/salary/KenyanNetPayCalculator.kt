package com.aicareercoach.android.core.salary

data class NetPayBreakdown(
    val grossKsh: Double,
    val nssfKsh: Double,
    val shifKsh: Double,
    val housingLevyKsh: Double,
    val payeBeforeReliefKsh: Double,
    val personalReliefKsh: Double,
    val payeKsh: Double,
    val netKsh: Double,
)

object KenyanNetPayCalculator {
    private const val PERSONAL_RELIEF = 2_400.0
    private const val SHIF_RATE = 0.0275
    private const val HOUSING_LEVY_RATE = 0.015
    private const val NSSF_RATE = 0.06
    private const val NSSF_UPPER_LIMIT = 108_000.0

    fun calculate(grossKsh: Double): NetPayBreakdown {
        require(grossKsh >= 0.0 && grossKsh.isFinite()) {
            "Gross salary must be a non-negative number."
        }
        val nssf = minOf(grossKsh, NSSF_UPPER_LIMIT) * NSSF_RATE
        val shif = if (grossKsh == 0.0) 0.0 else maxOf(300.0, grossKsh * SHIF_RATE)
            .coerceAtMost(grossKsh)
        val housingLevy = grossKsh * HOUSING_LEVY_RATE
        val taxableIncome = (grossKsh - nssf - shif - housingLevy).coerceAtLeast(0.0)
        val payeBeforeRelief = calculatePaye(taxableIncome)
        val paye = (payeBeforeRelief - PERSONAL_RELIEF).coerceAtLeast(0.0)
        return NetPayBreakdown(
            grossKsh = grossKsh,
            nssfKsh = nssf,
            shifKsh = shif,
            housingLevyKsh = housingLevy,
            payeBeforeReliefKsh = payeBeforeRelief,
            personalReliefKsh = minOf(PERSONAL_RELIEF, payeBeforeRelief),
            payeKsh = paye,
            netKsh = (grossKsh - nssf - shif - housingLevy - paye).coerceAtLeast(0.0),
        )
    }

    private fun calculatePaye(income: Double): Double {
        val bands = listOf(
            Triple(24_000.0, 0.10, 0.0),
            Triple(8_333.0, 0.25, 24_000.0),
            Triple(467_667.0, 0.30, 32_333.0),
            Triple(300_000.0, 0.325, 500_000.0),
        )
        var tax = 0.0
        for ((bandSize, rate, start) in bands) {
            tax += (income - start).coerceIn(0.0, bandSize) * rate
        }
        if (income > 800_000.0) tax += (income - 800_000.0) * 0.35
        return tax
    }
}
