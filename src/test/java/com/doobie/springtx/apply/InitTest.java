package com.doobie.springtx.apply;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@SpringBootTest
class InitTest {

    @Autowired
    HelloInit helloInit;

    @Test
    void test() {
        // 초기화 코드는 스프링 초기화 시점에 호출.
        // 1. Bean으로 HelloInit 클래스를 등록
        // 2. @PostConstruct 어노테이션이 init1에 붙여져있으니 실행됨.
    }

    @TestConfiguration
    static class InitTestConfig {

        @Bean
        public HelloInit helloInit() {
            return new HelloInit();
        }

    }

    @Slf4j
    static class HelloInit {

        // @PostConstruct 메서드는 AOP 프록시가 생성되기 전에 실행되므로 @Transactional이 동작하지 않는다.
        @PostConstruct
        @Transactional
        public void init1() {
            boolean actualTransactionActive = TransactionSynchronizationManager.isActualTransactionActive();
            log.info("init1 : {}", actualTransactionActive);
        }

        // 컨테이너 및 AOP 가 띄워진후에 호출되어 트랜잭션을 얻는다.
        @EventListener(ApplicationReadyEvent.class)
        @Transactional
        public void init2() {
            boolean actualTransactionActive = TransactionSynchronizationManager.isActualTransactionActive();
            log.info("init2 : {}", actualTransactionActive);
        }
    }


}
