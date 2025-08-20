package com.insurance.policies.repository

import com.insurance.policies.domain.Policy
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.UUID

/**
 * Repository for Policy entities
 */
@Repository
interface PolicyRepository : JpaRepository<Policy, UUID> {

    // Find active policies for a personal number on a given date
    @Query(""" 
        SELECT p FROM Policy p
        JOIN p.insurance i
        WHERE i.personalNumber = :personalNumber
        AND p.startDate <= :date
        AND (p.endDate IS NULL OR p.endDate >= :date)
    """)
    fun findActivePoliciesByPersonalNumberAndDate(@Param("personalNumber") personalNumber: String,
                                                  @Param("date") date: LocalDate
    ): List<Policy>

    //find all policies for an insurance
    fun findByInsuranceId(insuranceId: UUID): List<Policy>
    @Query("""
        SELECT p FROM Policy p
        WHERE p.insurance.id = :insuranceId
        AND p.startDate <= :date
        AND (p.endDate IS NULL OR p.endDate >= :date)
    """)

    fun findActiveByInsuranceIdAndDate(@Param("insuranceId") insuranceId: UUID,
                                       @Param("date") date: LocalDate
    ): Policy?
}