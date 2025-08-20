package com.insurance.policies.controller

import com.insurance.policies.dto.*
import com.insurance.policies.service.InsuranceService
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.*

/**
 * REST API for insurnace and policy management
 */

@RestController
class InsuranceController (private val insuranceService: InsuranceService) {

    // create new insurance with initial policy
    @PostMapping("/api/insurances")
    @ResponseStatus(HttpStatus.CREATED)
    fun createInsurance(@Valid @RequestBody request: CreateInsuranceRequest
    ): ResponseEntity<InsuranceResponse> {
        val insurance = insuranceService.createInsurance(request)
        val response = InsuranceResponse.from(insurance)

        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    // add new policy to existing insurance
    @PostMapping("/api/insurances/{insuranceId}/policies")
    @ResponseStatus(HttpStatus.CREATED)
    fun addPolicy(
        @PathVariable insuranceId: UUID,
        @Valid @RequestBody request: CreatePolicyRequest
    ): ResponseEntity<PolicyResponse> {
        val policy = insuranceService.addPolicy(insuranceId, request)
        val response = PolicyResponse.from(policy)

        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }


    //Get all insurances for a personal number
    @GetMapping("/api/insurances")
    fun getInsurancesByPersonalNumber(
        @RequestParam personalNumber: String
    ): List<InsuranceResponse> {
        val insurances = insuranceService.findInsurancesByPersonalNumber(personalNumber)
        return insurances.map { InsuranceResponse.from(it) }
    }

    //Get all active policies for a personal number on a specific date
    @GetMapping("/api/policies")
    fun getActivePolicies(
        @RequestParam personalNumber: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate
    ): List<PolicyResponse> {
        val policies = insuranceService.findActivePolicies(personalNumber, date)

        return policies.map { PolicyResponse.from(it) }
    }

    //Get active policy for a specific insurance on a specific date
    @GetMapping("/api/insurances/{insuranceId}/policies")    fun getInsurancePolicy(
        @PathVariable insuranceId: UUID,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate
    ): ResponseEntity<PolicyResponse> {
        val policy = insuranceService.getActivePolicyForInsurance(insuranceId, date)

        return policy?.let {
            ResponseEntity.ok(PolicyResponse.from(it))
        } ?: ResponseEntity.notFound().build()
    }
}