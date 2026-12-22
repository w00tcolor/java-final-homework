package com.mediaportal;

import static org.assertj.core.api.Assertions.assertThat;

import com.mediaportal.support.AbstractIntegrationTest;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * The application starts on an empty database: Flyway creates the schema
 * and Hibernate validates the entities against it ({@code ddl-auto: validate}).
 */
class DatabaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Test
    void allMigrationsAreAppliedOnEmptyDatabase() {
        MigrationInfo[] applied = flyway.info().applied();

        assertThat(flyway.info().pending()).isEmpty();
        assertThat(applied).isNotEmpty();
        assertThat(applied).allSatisfy(migration -> assertThat(migration.getState().isFailed()).isFalse());
    }
}
