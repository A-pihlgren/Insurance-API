package com.insurance.policies.dto

import java.time.LocalDateTime
import java.util.UUID

data class InsuranceResponse(
    val id: UUID,
    val personalNumber: String,
    val policies: List<PolicyResponse>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        /**
         * Convert an Insurance entity to response DTO.
         */
        fun from(insurance: com.insurance.policies.domain.Insurance): InsuranceResponse {
            return InsuranceResponse(
                id = insurance.id!!,
                personalNumber = insurance.personalNumber,
                policies = insurance.policies.map { PolicyResponse.from(it) },
                createdAt = insurance.createdAt,
                updatedAt = insurance.updatedAt
            )
        }
    }
}
