package io.github.mavarazo.lookout;

import org.springframework.boot.jpa.test.autoconfigure.AutoConfigureTestEntityManager;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;

@TestConfiguration
@AutoConfigureTestEntityManager
public class TestDataManagerTestConfig {

    @Bean
    public TestDataManager testDataManager(
            final TestEntityManager testEntityManager,
            final TransactionTemplate transactionTemplate,
            final DataSource dataSource) {
        return new TestDataManager(testEntityManager, transactionTemplate, dataSource);
    }
}
