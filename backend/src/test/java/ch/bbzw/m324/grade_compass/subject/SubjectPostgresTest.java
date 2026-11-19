package ch.bbzw.m324.grade_compass.subject;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.docker.compose.enabled=false")
@Testcontainers
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SubjectPostgresTest {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private SubjectRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void save_thenReload_readsSubjectFromPostgres() {
        Subject saved = repository.saveAndFlush(new Subject("Mathe"));
        Long id = saved.getId();
        assertThat(id).isPositive();
        entityManager.clear();

        assertThat(repository.findById(id)).hasValueSatisfying(subject -> {
            assertThat(subject.getId()).isEqualTo(id);
            assertThat(subject.getName()).isEqualTo("Mathe");
        });
    }

    @Test
    void save_duplicateName_isRejectedByPostgresUniqueConstraint() {
        repository.saveAndFlush(new Subject("Mathe"));
        entityManager.clear();

        Subject duplicate = new Subject("Mathe");
        assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

