package com.aicareercoach.android.domain.usecase

import com.aicareercoach.android.domain.model.ListingRisk
import com.aicareercoach.android.domain.model.OfflineScamTriage
import com.aicareercoach.android.domain.model.ScamIndicator
import javax.inject.Inject

class OfflineScamTriageUseCase @Inject constructor() {
    operator fun invoke(text: String): OfflineScamTriage {
        val indicators = listOf(
            "UPFRONT_FEE" to Regex(
                "registration\\s+fee|activation\\s+fee|pay\\s+to\\s+apply",
                RegexOption.IGNORE_CASE,
            ),
            "MPESA_PAYMENT_REQUEST" to Regex(
                "mpesa|m-pesa|paybill|till number",
                RegexOption.IGNORE_CASE,
            ),
            "PERSONAL_EMAIL" to Regex(
                "[\\w.+-]+@(gmail|yahoo|outlook)\\.com",
                RegexOption.IGNORE_CASE,
            ),
            "WHATSAPP_ONLY_CONTACT" to Regex("whatsapp|wa\\.me", RegexOption.IGNORE_CASE),
            "URGENT_PRESSURE" to Regex(
                "urgent|immediately|today only|limited slots",
                RegexOption.IGNORE_CASE,
            ),
        ).mapNotNull { (code, pattern) ->
            pattern.find(text)?.let { match ->
                ScamIndicator(
                    code = code,
                    evidence = match.value,
                    explanation = "Offline text indicator only; this does not verify the employer or listing.",
                )
            }
        }
        val score = (100 - indicators.size * 18).coerceIn(10, 100)
        val risk = when {
            indicators.size >= 3 -> ListingRisk.HIGH
            indicators.size == 2 -> ListingRisk.MEDIUM
            else -> ListingRisk.LOW
        }
        return OfflineScamTriage(
            trustScore = score,
            risk = risk,
            indicators = indicators,
            verdict = "Offline indicator scan only. Verify the employer through official channels; never pay to apply.",
        )
    }
}
