package com.insurance.policies.dto

import jakarta.validation.constraints.*
import java.time.LocalDate

data class CreateInsuranceRequest(
    @field:NotBlank(message = "Personal number is required")
    @field:Pattern(
        regexp = "^(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])-\\d{4}$",
        message = "Personal number must be in format YYYYMMDD-XXXX"
    )
    val personalNumber: String,

    @field:NotBlank(message = "Address is required")
    val address: String,

    @field:NotBlank(message = "Postal code is required")
    @field:Pattern(
        regexp = "^\\d{5}$",
        message = "Postal code must be 5 digits"
    )
    val postalCode: String,

    @field:NotNull(message = "Start date is required")
    @field:FutureOrPresent(message = "Start date must be today or in the future")
    val startDate: LocalDate
)


