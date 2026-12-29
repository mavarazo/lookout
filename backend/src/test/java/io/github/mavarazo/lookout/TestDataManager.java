package io.github.mavarazo.lookout;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class TestDataManager {

    private static final Set<String> LIQUIBASE_TABLES = Set.of("DATABASECHANGELOG", "DATABASECHANGELOGLOCK");

    private final TestEntityManager testEntityManager;
    private final TransactionTemplate transactionTemplate;
    private final DataSource dataSource;

    public TestDataManager(
            final TestEntityManager testEntityManager,
            final TransactionTemplate transactionTemplate,
            final DataSource dataSource) {
        this.testEntityManager = testEntityManager;
        this.transactionTemplate = transactionTemplate;
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        this.dataSource = dataSource;
    }

    public <T> T findById(final Class<T> entity, final Object id) {
        return transactionTemplate.execute(
                _ -> testEntityManager.getEntityManager().find(entity, id));
    }

    public <T> List<T> findAll(final Class<T> entity) {
        return transactionTemplate.execute(_ -> {
            final EntityManager entityManager = testEntityManager.getEntityManager();
            final TypedQuery<T> query = entityManager.createQuery("from " + entity.getSimpleName(), entity);
            return query.getResultList();
        });
    }

    public <T> void save(final List<T> entities) {
        entities.forEach(this::save);
    }

    public <T> T save(final T entity) {
        return transactionTemplate.execute(_ -> testEntityManager.persist(entity));
    }

    public <T> T update(final T entity) {
        return transactionTemplate.execute(_ -> {
            final T mergedEntity = testEntityManager.merge(entity);
            testEntityManager.flush();
            return mergedEntity;
        });
    }

    public void truncateAll() {
        try (final Connection connection = dataSource.getConnection()) {
            final List<String> tables = new ArrayList<>();

            try (final ResultSet result = connection
                    .getMetaData()
                    .getTables(connection.getCatalog(), connection.getSchema(), "%", new String[] {"TABLE"})) {
                while (result.next()) {
                    final String table = result.getString("TABLE_NAME");
                    if (!LIQUIBASE_TABLES.contains(table.toUpperCase(Locale.ROOT))) {
                        tables.add(table);
                    }
                }
            }

            if (tables.isEmpty()) {
                return;
            }

            final String tableList =
                    tables.stream().map(table -> "\"" + table + "\"").collect(Collectors.joining(", "));

            try (final Statement statement = connection.createStatement()) {
                statement.execute("TRUNCATE TABLE " + tableList + " RESTART IDENTITY CASCADE");
            }
        } catch (final Exception e) {
            throw new IllegalStateException("Failed to truncate test tables", e);
        }
    }
}
