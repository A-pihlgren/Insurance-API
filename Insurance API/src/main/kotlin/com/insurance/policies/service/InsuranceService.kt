package com.insurance.policies.service

import com.insurance.policies.domain.Insurance
import com.insurance.policies.domain.Policy
import com.insurance.policies.dto.*
import com.insurance.policies.repository.InsuranceRepository
import com.insurance.policies.repository.PolicyRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.*


/**
 * Service containing business logic for insurance operations
 */
@Service
@Transactional
class InsuranceService (
    private val insuranceRepository: InsuranceRepository,
    private val policyRepository: PolicyRepository,
    private val premiumCalculator: PremiumCalculator
) {

    // Create new insurance with initial policy
    fun createInsurance(request: CreateInsuranceRequest): Insurance {
        val insurance = Insurance(personalNumber = request.personalNumber)

        val premium = premiumCalculator.calculateMonthlyPremium(address = request.address,
            postalCode = request.postalCode)

        val policy = Policy( address = request.address, postalCode = request.postalCode,
            startDate = request.startDate, monthlyPremium = premium)

        insurance.addPolicy(policy)
        return insuranceRepository.save(insurance)
    }

        // add new policy to existing insurance, ending current policy
    fun addPolicy(insuranceId: UUID, request: CreatePolicyRequest) : Policy {
        val insurance = insuranceRepository.findById(insuranceId).orElseThrow {IllegalArgumentException("Insurance with id $insuranceId not found") }

        val currentPolicy = insurance.policies.lastOrNull()

        if (currentPolicy != null) {
            require(request.startDate > currentPolicy.startDate) {
                "New policy start date must be after current policy start date"
            }
            currentPolicy.endPolicy(request.startDate.minusDays(1))
        }

        val premium = premiumCalculator.calculateMonthlyPremium(address = request.address,
            postalCode = request.postalCode)

        val newPolicy = Policy(address = request.address,
            postalCode = request.postalCode,
            startDate = request.startDate,
            monthlyPremium = premium)

        insurance.addPolicy(newPolicy)
        val savedInsurance = insuranceRepository.save(insurance)

        return savedInsurance.policies.last()
    }


    //Find all insurance for a given personal number
    fun findInsurancesByPersonalNumber(personalNumber: String): List<Insurance> {
        return insuranceRepository.findByPersonalNumber(personalNumber)
    }

    //Find all active policies for a personal number on a given date, could return multiple policies
    fun findActivePolicies(personalNumber: String, date: LocalDate): List<Policy> {
        return policyRepository.findActivePoliciesByPersonalNumberAndDate(personalNumber, date)
    }

    //Get active policy for specific insurance on specific date
    fun getActivePolicyForInsurance(insuranceId: UUID, date: LocalDate): Policy? {
        if(!insuranceRepository.existsById(insuranceId)) {
            throw IllegalArgumentException("Insurance with id $insuranceId not found")
        }
        return policyRepository.findActiveByInsuranceIdAndDate(insuranceId, date)
    }
}