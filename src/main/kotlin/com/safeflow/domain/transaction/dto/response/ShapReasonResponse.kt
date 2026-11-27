package com.safeflow.domain.transaction.dto.response

import com.safeflow.domain.transaction.service.ShapReason
import java.math.BigDecimal

data class ShapReasonResponse(
    val feature: String,
    val shap: BigDecimal,
) {
    companion object {
        fun from(reason: ShapReason) = ShapReasonResponse(reason.feature, reason.shap)
    }
}
