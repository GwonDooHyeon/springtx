package com.doobie.springtx.apply;


import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@SpringBootTest
class TxLevelTest {

    @Autowired
    LevelService service;

    @Test
    void test() {
        service.write();
        service.read();
    }


    @TestConfiguration
    static class TxLevelTestConfig {
        @Bean
        LevelService levelService() {
            return new LevelService();
        }
    }

    @Slf4j
    @Transactional(readOnly = true)
    static class LevelService {

        @Transactional(readOnly = false)
        public void write() {
            log.info("write");
            printTxInfo();
        }

        @Transactional(readOnly = true)
        public void read() {
            log.info("read");
            printTxInfo();
        }

        private void printTxInfo() {
            // 트랜잭션 적용 확인
            boolean actualTransactionActive = TransactionSynchronizationManager.isActualTransactionActive();
            log.info("tx active: {}", actualTransactionActive);

            // 트랙잭션이 readonly 여부 확인
            boolean currentTransactionReadOnly = TransactionSynchronizationManager.isCurrentTransactionReadOnly();
            log.info("currentTransactionReadOnly: {}", currentTransactionReadOnly);
        }
    }
}
