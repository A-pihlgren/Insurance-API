package com.insurance.policies.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID


data class PolicyResponse(
    val id: UUID,
    val address: String,
    val postalCode: String,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val monthlyPremium: BigDecimal
) {
    companion object {

        fun from(policy: com.insurance.policies.domain.Policy): PolicyResponse {
            return PolicyResponse(
                id = policy.id!!,
                address = policy.address,
                postalCode = policy.postalCode,
                startDate = policy.startDate,
                endDate = policy.endDate,
                monthlyPremium = policy.monthlyPremium
            )
        }
    }
}