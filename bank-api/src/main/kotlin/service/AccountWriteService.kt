package com.lecture.bank.service

import com.lecture.bank.common.ApiResponse
import com.lecture.bank.core.common.CircuitBreakerUtils.execute
import com.lecture.bank.core.common.TxAdvice
import com.lecture.bank.core.lock.DistributedLockService
import com.lecture.bank.domain.dto.AccountView
import com.lecture.bank.domain.entity.Account
import com.lecture.bank.domain.entity.Transaction
import com.lecture.bank.domain.entity.TransactionType
import com.lecture.bank.domain.event.AccountCreatedEvent
import com.lecture.bank.domain.event.TransactionCreatedEvent
import com.lecture.bank.domain.repository.AccountRepository
import com.lecture.bank.domain.repository.TransactionRepository
import com.lecture.bank.event.publisher.EventPublisher
import com.lecture.bank.monitoring.metrics.BankMetrics
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class AccountWriteService(
    private val txAdvice: TxAdvice,
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val circuitBreaker: CircuitBreakerRegistry,
    private val lockService: DistributedLockService,
    private val eventPublisher: EventPublisher,
    private val metrics: BankMetrics
) {
    private val logger = LoggerFactory.getLogger(AccountWriteService::class.java)
    private val breaker = circuitBreaker.circuitBreaker("accountWrite")

    private fun randomAccountNumber(): String {
        return System.currentTimeMillis().toString()
    }

    fun createAccount(name: String, balance: BigDecimal): ResponseEntity<ApiResponse<AccountView>> {
        return breaker.execute(
            operation = {
                val account = txAdvice.run {
                    val accountNumber = randomAccountNumber()
                    val account = Account(
                        accountNumber = accountNumber,
                        balance = balance,
                        accountHolderName = name
                    )

                    accountRepository.save(account)
                }!!

                metrics.incrementAccountCreated()
                metrics.updateAccountCount(accountRepository.count())

                eventPublisher.publishAsync(
                    AccountCreatedEvent(
                        accountId = account.id,
                        accountNumber = account.accountNumber,
                        accountHolderName = account.accountHolderName,
                        initialBalance = account.balance
                    )
                )

                return@execute ApiResponse.success(
                    data = AccountView.from(account),
                    msg = "Account Created"
                )
            },
            fallback = { exception ->
                logger.warn("Create Account Failed", exception)
                ApiResponse.error<AccountView>(
                    msg = "Get Account Failed"
                )
            }
        )
    }

    fun transfer(fromAccount: String, toAccount: String, amount: BigDecimal): ResponseEntity<ApiResponse<String>> {
        return breaker.execute(
            operation = {
                lockService.executeWithTransactionLock(fromAccount, toAccount) {
                    transferInternal(fromAccount, toAccount, amount)
                }
            },
            fallback = { exception ->
                logger.warn("transfer Failed", exception)
                ApiResponse.error<String>(
                    msg = "transfer Failed"
                )
            }
        )!!
    }

    private fun transferInternal(fromAccount: String, toAccount: String, amount: BigDecimal): ResponseEntity<ApiResponse<String>> {
        return txAdvice.run {
            val fromAcct = accountRepository.findByAccountNumber(fromAccount)
            if (fromAcct == null) {
                return@run ApiResponse.error("From Account Not Found")
            }

            if (fromAcct.balance < amount) {
                return@run ApiResponse.error("From Account Balance limit")
            }

            val toAcct = accountRepository.findByAccountNumber(toAccount)
            if (toAcct == null) {
                return@run ApiResponse.error("To Account Not Found")
            }

            fromAcct.balance = fromAcct.balance.subtract(amount)
            toAcct.balance = toAcct.balance.add(amount)

            val savedFromAccount = accountRepository.save(fromAcct)
            val savedToAccount = accountRepository.save(toAcct)

            val fromTransaction = Transaction(
                account = fromAcct,
                amount = amount,
                type = TransactionType.TRANSFER,
                description = "Transfer From"
            )

            val savedFromTransaction = transactionRepository.save(fromTransaction)

            metrics.incrementTransaction("TRANSFER")

            eventPublisher.publishAsync(
                TransactionCreatedEvent(
                    transactionId = savedFromTransaction.id,
                    accountId = savedFromAccount.id,
                    type = TransactionType.TRANSFER,
                    description = "Transaction Created",
                    amount = amount,
                    balanceAfter = savedFromAccount.balance
                )
            )

            val toTransaction = Transaction(
                account = toAcct,
                amount = amount,
                type = TransactionType.TRANSFER,
                description = "Transfer To"
            )

            val savedToTransaction = transactionRepository.save(fromTransaction)

            metrics.incrementTransaction("TRANSFER")

            eventPublisher.publishAsync(
                TransactionCreatedEvent(
                    transactionId = savedToTransaction.id,
                    accountId = savedToAccount.id,
                    type = TransactionType.TRANSFER,
                    description = "Transaction Created",
                    amount = amount,
                    balanceAfter = savedFromAccount.balance
                )
            )

            return@run ApiResponse.success<String>(
                data = "Transfer Completed",
                msg = "Transfer Completed"
            )
        }!!
    }
}