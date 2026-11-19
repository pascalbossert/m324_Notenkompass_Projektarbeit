package ch.bbzw.m324.grade_compass;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class AdminConfigTest {

    private static final String TEST_PASSWORD = "test-only-value";

    @Test
    void isAdmin_acceptsConfiguredCredentials() {
        AdminConfig config = new AdminConfig(TEST_PASSWORD);

        assertThat(config.isAdmin("admin", TEST_PASSWORD)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"admin,wrong", "other,test-only-value", ",test-only-value", "admin,"})
    void isAdmin_rejectsWrongOrMissingCredentials(String user, String password) {
        AdminConfig config = new AdminConfig(TEST_PASSWORD);

        assertThat(config.isAdmin(user, password)).isFalse();
    }

    @ParameterizedTest
    @CsvSource(value = {"''", "'   '"})
    void isAdmin_rejectsUnconfiguredOrBlankPassword(String password) {
        AdminConfig config = new AdminConfig(password);

        assertThat(config.isAdmin("admin", password)).isFalse();
    }
}
