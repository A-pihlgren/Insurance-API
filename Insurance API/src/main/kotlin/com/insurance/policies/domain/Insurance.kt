package com.insurance.policies.domain

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * Insurance contract containing multiple policies for a policy holder
 */

@Entity
@Table(name = "Insurances")
class Insurance(@Column(name = "personal_number", nullable = false) val personalNumber: String) { //Datahase column settings

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    val id: UUID? = null

    // Policies associtated with this insurance, ordered by start date
    @OneToMany(mappedBy = "insurance", cascade = [(CascadeType.ALL)], fetch = FetchType.LAZY)
    @OrderBy("startDate ASC")
    val policies: MutableList<Policy> = mutableListOf()

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
        protected set
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }

    //adds a policy to this insurance
    fun addPolicy(policy: Policy) {
        policies.add(policy)
        policy.insurance = this
    }

    //finds the active policu on a specified date.
    fun getActivePolicyOnDate(date: LocalDate): Policy? {
        return policies.find { policy -> policy.isActiveOnDate(date)
        }
    }
}