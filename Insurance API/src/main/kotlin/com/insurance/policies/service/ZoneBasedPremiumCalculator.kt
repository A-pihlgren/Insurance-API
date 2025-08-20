package com.insurance.policies.service

import org.springframework.stereotype.Component
import java.math.BigDecimal

// Premium calculator based on postal code zones
@Component
class ZoneBasedPremiumCalculator : PremiumCalculator {

    private val basePremium = BigDecimal("500.00")

    override fun calculateMonthlyPremium(address: String, postalCode: String): BigDecimal {
        val zone = postalCode.take(3)

        val multiplier = when (zone) {
            // Stockholm area (100-119)
            in "100".."119" -> BigDecimal("1.5")  // 50% higher

            // Gothenburg area (400-449)
            in "400".."449" -> BigDecimal("1.3")  // 30% higher

            // Malmö area (200-229)
            in "200".."229" -> BigDecimal("1.2")  // 20% higher

            // All other areas
            else -> BigDecimal("1.0")  // Base rate
        }

        return basePremium.multiply(multiplier)
    }
}