package com.lecture.bank.domain.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "transaction_read_views")
data class TransactionReadView(
    @Id
    val id: Long = 0,

    @Column(nullable = false)
    val accountId: Long = 0,

    @Column(nullable = false)
    val accountNumber: String = "",

    @Column(nullable = false)
    val accountHolderName: String = "",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: TransactionType = TransactionType.DEPOSIT,

    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    val description: String = "",

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false, precision = 19, scale = 2)
    val balanceAfter: BigDecimal = BigDecimal.ZERO
)