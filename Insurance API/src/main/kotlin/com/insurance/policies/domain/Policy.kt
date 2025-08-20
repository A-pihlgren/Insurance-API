package com.insurance.policies.domain

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * Insurance policy with address, time period, and premium
 */

@Entity
@Table(name = "policies")
class Policy(
    @Column(nullable = false) //required in the datebase
    val address: String,
    @Column(name = "postal_code", nullable = false) //required in the datebase
    val postalCode: String,
    @Column(name = "start_date", nullable = false) //required in the datebase
    val startDate: LocalDate,
    @Column(name = "monthly_premium", nullable = false, precision = 10, scale = 2) //required in the datebase
    val monthlyPremium: BigDecimal
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    val id: UUID? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "insurance_id", nullable = false)
    lateinit var insurance: Insurance

    @Column(name = "end_date")
    var endDate: LocalDate? = null

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()

    // checks if policy is active on a specified date
    fun isActiveOnDate(date: LocalDate): Boolean {
        return date >= startDate && (endDate == null || date <= endDate)
    }

    // ends policy on specified date
    fun endPolicy(endDate: LocalDate) {
        require(endDate >= startDate){
            "End date must be on or after start date."
        }
        this.endDate = endDate
    }


}