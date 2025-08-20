package com.insurance.policies.service

import java.math.BigDecimal

// Interface for calculating insurance premiums
interface PremiumCalculator {

     //Calculate the monthly premium for a policy based on address and postal code.
    fun calculateMonthlyPremium(address: String, postalCode: String): BigDecimal
}