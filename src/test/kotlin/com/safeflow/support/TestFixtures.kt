package com.safeflow.support

import com.safeflow.domain.customer.entity.Customer
import com.safeflow.domain.customer.entity.CustomerGrade
import com.safeflow.domain.transaction.entity.FdsStatus
import com.safeflow.domain.transaction.entity.Transaction
import java.math.BigDecimal
import java.time.LocalDateTime

object TestFixtures {
    fun customer(
        name: String = "테스트",
        accountNumber: String = "110-000-000001",
        balance: String = "1000000.00",
        grade: CustomerGrade = CustomerGrade.GENERAL,
        avgTxAmount: String = "50000.00",
        appLoginFreq: Int = 10,
        churnScore: String = "0.1000",
        isFalsePositiveVictim: Boolean = false,
        cardUsageChangeRate: String = "0.0000",
        loginFreqChangeRate: String = "0.0000",
    ) = Customer(
        name = name,
        accountNumber = accountNumber,
        balance = BigDecimal(balance),
        grade = grade,
        avgTxAmount = BigDecimal(avgTxAmount),
        appLoginFreq = appLoginFreq,
        churnScore = BigDecimal(churnScore),
        isFalsePositiveVictim = isFalsePositiveVictim,
        cardUsageChangeRate = BigDecimal(cardUsageChangeRate),
        loginFreqChangeRate = BigDecimal(loginFreqChangeRate),
    )

    fun transaction(
        customer: Customer,
        amount: String = "100000.00",
        txHour: Int = 13,
        isOverseas: Boolean = false,
        deviceChanged: Boolean = false,
        fraudScore: String = "0.0500",
        fdsStatus: FdsStatus = FdsStatus.NORMAL,
        isActualFraud: Boolean? = null,
        shapReasons: String = "[]",
        occurredAt: LocalDateTime? = null,
    ) = Transaction(
        customer = customer,
        amount = BigDecimal(amount),
        txHour = txHour,
        isOverseas = isOverseas,
        deviceChanged = deviceChanged,
        fraudScore = BigDecimal(fraudScore),
        fdsStatus = fdsStatus,
        isActualFraud = isActualFraud,
        shapReasons = shapReasons,
        occurredAt = occurredAt,
    )
}
