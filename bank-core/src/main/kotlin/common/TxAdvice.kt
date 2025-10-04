package com.lecture.bank.core.common

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

interface TransactionRunner {
    fun <T> run (func: () ->T?) : T?    // @Transactional
    fun <T> readOnly (func: () ->T?) : T?   // @Transactional(readOnly = true
    fun <T> runNew (func: () ->T?) : T? // @Transactional(Propagation.REQUIRES_NEW)
}

@Component
class TransactionAdvice: TransactionRunner {
    @Transactional
    override fun <T> run(func: () -> T?): T? {
        TODO("Not yet implemented")
    }

    @Transactional(readOnly = true)
    override fun <T> readOnly(func: () -> T?): T? {
        TODO("Not yet implemented")
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    override fun <T> runNew(func: () -> T?): T? {
        TODO("Not yet implemented")
    }
}

@Component
class TxAdvice(
    private val advice: TransactionAdvice
) {
    fun <T> run (func: () ->T?) : T? = advice.run(func)
    fun <T> readOnly (func: () ->T?) : T?  = advice.run(func)
    fun <T> renNew (func: () ->T?) : T? = advice.run(func)
}