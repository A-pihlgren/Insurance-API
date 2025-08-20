package com.insurance.policies.repository

import com.insurance.policies.domain.Insurance
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * Repository for Insurance entities
 */

@Repository
interface InsuranceRepository : JpaRepository<Insurance, UUID> {
    //find all insurances for a personal number
    fun findByPersonalNumber(personalNumber: String): List<Insurance>
}