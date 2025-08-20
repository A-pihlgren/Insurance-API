package com.insurance.policies.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.insurance.policies.dto.CreateInsuranceRequest
import com.insurance.policies.dto.CreatePolicyRequest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Assertions.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.*

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Insurance API Tests")
class InsuranceControllerIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    @DisplayName("Should create insurance with correct premium calculation")
    fun `should create insurance and calculate premium based on location`() {
        // Given: Insurance request for Stockholm address
        val request = CreateInsuranceRequest(
            personalNumber = "19900101-1234",
            address = "Kungsgatan 16",
            postalCode = "11135",  // Stockholm
            startDate = LocalDate.now().plusDays(1)
        )

        // When & Then: Create insurance
        mockMvc.perform(
            post("/api/insurances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.personalNumber").value("19900101-1234"))
            .andExpect(jsonPath("$.policies[0].address").value("Kungsgatan 16"))
            .andExpect(jsonPath("$.policies[0].monthlyPremium").value(750.0))  // Stockholm premium
            .andExpect(jsonPath("$.policies[0].endDate").doesNotExist())
    }

    @Test
    @DisplayName("Should handle policy timeline when customer moves")
    fun `should add new policy and end previous policy when customer moves`() {
        // Given: Existing insurance
        val createRequest = CreateInsuranceRequest(
            personalNumber = "19900101-1234",
            address = "Old Street 1",
            postalCode = "50123",  // Other city
            startDate = LocalDate.now().plusDays(1)
        )

        val createResult = mockMvc.perform(
            post("/api/insurances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )
            .andExpect(status().isCreated)
            .andReturn()

        val insuranceId = objectMapper.readTree(createResult.response.contentAsString)
            .get("id").asText()

        // When: Customer moves to new address
        val moveDate = LocalDate.now().plusMonths(2)
        val newPolicyRequest = CreatePolicyRequest(
            address = "Avenyn 10",
            postalCode = "41138",  // Gothenburg
            startDate = moveDate
        )

        mockMvc.perform(
            post("/api/insurances/$insuranceId/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newPolicyRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.monthlyPremium").value(650.0))  // Gothenburg premium

        // Then: Verify timeline - old policy should be ended
        val insurances = mockMvc.perform(
            get("/api/insurances?personalNumber=19900101-1234")
        )
            .andExpect(status().isOk)
            .andReturn()

        val insuranceData = objectMapper.readTree(insurances.response.contentAsString)[0]
        val policies = insuranceData.get("policies")

        assertEquals(2, policies.size())
        // First policy should end the day before new policy starts
        assertEquals(
            moveDate.minusDays(1).toString(),
            policies[0].get("endDate").asText()
        )
        // Second policy should have no end date
        assertNull(policies[1].get("endDate").textValue())
    }

    @Test
    @DisplayName("Should find active policies on specific date")
    fun `should return only active policies for a given date`() {
        // Given: Insurance starting in the future
        val futureDate = LocalDate.now().plusDays(10)
        val request = CreateInsuranceRequest(
            personalNumber = "19850515-5678",
            address = "Test Street 1",
            postalCode = "11135",
            startDate = futureDate
        )

        mockMvc.perform(
            post("/api/insurances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isCreated)

        // When & Then: Query before policy starts - should be empty
        mockMvc.perform(
            get("/api/policies")
                .param("personalNumber", "19850515-5678")
                .param("date", futureDate.minusDays(1).toString())
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isEmpty)

        // When & Then: Query after policy starts - should return policy
        mockMvc.perform(
            get("/api/policies")
                .param("personalNumber", "19850515-5678")
                .param("date", futureDate.plusDays(1).toString())
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].address").value("Test Street 1"))
    }

    @Test
    @DisplayName("Should validate required fields and formats")
    fun `should return validation errors for invalid input`() {
        // Given: Invalid request with multiple errors
        val invalidRequest = mapOf(
            "personalNumber" to "invalid-format",  // Wrong format
            "address" to "",                       // Empty
            "postalCode" to "123",                // Too short
            "startDate" to LocalDate.now().minusDays(1).toString()  // Past date
        )

        // When & Then: Should return 400 with validation errors
        mockMvc.perform(
            post("/api/insurances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation Failed"))
            .andExpect(jsonPath("$.message").exists())
    }

    @Test
    @DisplayName("Should handle business logic errors")
    fun `should reject policy with invalid date progression`() {
        // Given: Create insurance starting tomorrow
        val tomorrow = LocalDate.now().plusDays(1)
        val createRequest = CreateInsuranceRequest(
            personalNumber = "19900101-1234",
            address = "First Street 1",
            postalCode = "11135",
            startDate = tomorrow
        )

        val result = mockMvc.perform(
            post("/api/insurances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        ).andExpect(status().isCreated).andReturn()

        val insuranceId = objectMapper.readTree(result.response.contentAsString)
            .get("id").asText()

        // When: Try to add policy with same date (not after)
        val invalidPolicy = CreatePolicyRequest(
            address = "Second Street 2",
            postalCode = "22222",
            startDate = tomorrow  // Same date, should be rejected
        )

        // Then: Should return 400 error
        mockMvc.perform(
            post("/api/insurances/$insuranceId/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidPolicy))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("New policy start date must be after current policy start date"))
    }

    @Test
    @DisplayName("Should return 404 when insurance not found")
    fun `should return not found for non-existent insurance`() {
        val fakeId = UUID.randomUUID()

        mockMvc.perform(
            get("/api/insurances/$fakeId/policies")
                .param("date", LocalDate.now().toString())
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("Insurance with id $fakeId not found"))
    }
}