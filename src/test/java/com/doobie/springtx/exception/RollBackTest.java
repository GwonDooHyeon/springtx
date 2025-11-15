package com.doobie.springtx.exception;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class RollBackTest {

    @Autowired
    RollBackService service;

    @Test
    void runtimeEx() {
        assertThatThrownBy(() -> service.runtimeEx())
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void checkEx() {
        assertThatThrownBy(() -> service.checkEx())
                .isInstanceOf(MyException.class);
    }

    @Test
    void checkRollbackEx() {
        assertThatThrownBy(() -> service.rollbackFor())
                .isInstanceOf(MyException.class);
    }

    @TestConfiguration
    static class RollBackConfig {

        @Bean
        public RollBackService rollbackService() {
            return new RollBackService();
        }
    }

    @Slf4j
    static class RollBackService {

        // 언체크 예외 => 롤백
        @Transactional
        public void runtimeEx() {
            log.info("runtimeEx");
            throw new RuntimeException();
        }

        // 체크 예외 => 커밋
        @Transactional
        public void checkEx() throws MyException {
            log.info("checkEx");
            throw new MyException();
        }

        // 체크 예외 rollbackFor 지정 => 롤백
        @Transactional(rollbackFor = MyException.class)
        public void rollbackFor() throws MyException {
            log.info("rollbackFor");
            throw new MyException();
        }

    }

    static class MyException extends Exception {
    }
}
