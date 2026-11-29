package com.safeflow.domain.crm.dto.response

import com.safeflow.domain.customer.service.ChurnReason
import java.math.BigDecimal

data class ChurnReasonResponse(
    val feature: String,
    val contribution: BigDecimal,
) {
    companion object {
        fun from(reason: ChurnReason) = ChurnReasonResponse(reason.feature, reason.contribution)
    }
}
