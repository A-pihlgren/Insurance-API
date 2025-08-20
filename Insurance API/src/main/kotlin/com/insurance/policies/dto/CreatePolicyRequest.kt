package com.insurance.policies.dto

import jakarta.validation.constraints.*
import java.time.LocalDate

data class CreatePolicyRequest(
    @field:NotBlank(message = "Address is required")
    val address: String,

    @field:NotBlank(message = "Postal code is required")
    @field:Pattern(regexp = "^\\d{5}$",
        message = "Postal code must be 5 digits")

    val postalCode: String,
    @field:NotNull(message = "Start date is required")
    @field:FutureOrPresent(message = "Start date must be today or in the future")
    val startDate: LocalDate
)