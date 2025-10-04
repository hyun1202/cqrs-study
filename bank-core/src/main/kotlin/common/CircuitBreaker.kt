package com.lecture.bank.core.common

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.circuitbreaker.CircuitBreaker
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
class CircuitBreakerConfiguration {

    @Bean
    fun circuitBreakerRegistry(): CircuitBreakerRegistry {
        /*
            1. 최근 5번의 호출 중 3번 이상이 필요하고 이 기준에서 50%를 넘어선다면 -> open
            2. Open에서 30초 대기한 다음 half Open
            3. half Open 상태에서 3번의 호출을 허용하면서 테스트 해보고 다음 상태를 결정
         */
        val config = CircuitBreakerConfig.custom()
            .failureRateThreshold(50f)  // 실패율 임계값 == 50%
            .waitDurationInOpenState(Duration.ofSeconds(30)) // 30초동안 차단
            .permittedNumberOfCallsInHalfOpenState(3)   // 반열림 상태에서의 상태 기준 값 (허용하는 호출 수)
            .slidingWindowSize(5)   // 실패율 계산, 최근 5개 항목만 검사
            .minimumNumberOfCalls(3)    // 실패율을 계산하기 위해 최소 3번의 호출이 있어야 함
            .build()

        return CircuitBreakerRegistry.of(config)
    }
}

object CircuitBreakerUtils {

    fun <T> CircuitBreaker.execute(
        // 실행하고자 하는 함수
        operation: () -> T,
        fallback: (Exception) -> T
    ): T {
        return try {
            // 익명함수를 서킷 브레이커 객체로 감싸 호출
            // this -> circuitBreaker 객체 자체
            // 서킷 브레이커가 상태를 감시하며 실행 여부 결정
            val supplier = CircuitBreaker.decorateSupplier(this) { operation() }
            supplier.get()
        } catch (e: Exception) {
            fallback(e)
        }
    }
}