package ch.bbzw.m324.grade_compass.grade;

import ch.bbzw.m324.grade_compass.subject.Subject;
import ch.bbzw.m324.grade_compass.subject.SubjectRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GradeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        gradeRepository.deleteAll();
        subjectRepository.deleteAll();
    }

    @Test
    void createThenList_showsCreatedGrade() throws Exception {
        Long subjectId = subjectRepository.saveAndFlush(new Subject("Mathe")).getId();

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":5.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.subjectId").value(subjectId))
                .andExpect(jsonPath("$.value").value(5.5));

        gradeRepository.flush();
        entityManager.clear();
        Grade saved = gradeRepository.findAll().getFirst();
        assertThat(gradeRepository.count()).isEqualTo(1);
        assertThat(saved.getSubjectId()).isEqualTo(subjectId);
        assertThat(saved.getValue()).isEqualTo(5.5);
        assertThat(saved.getComment()).isEqualTo(GradeService.DEFAULT_COMMENT);

        mockMvc.perform(get("/api/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(saved.getId()))
                .andExpect(jsonPath("$[0].subjectId").value(subjectId))
                .andExpect(jsonPath("$[0].value").value(5.5));
    }

    @Test
    void create_invalidValue_returns400AndStoresNothing() throws Exception {
        Long subjectId = subjectRepository.saveAndFlush(new Subject("Mathe")).getId();

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":7}"))
                .andExpect(status().isBadRequest());

        assertThat(gradeRepository.count()).isZero();
    }

    @Test
    void create_moreThanTwoDecimalPlaces_storesRoundedValue() throws Exception {
        Long subjectId = subjectRepository.saveAndFlush(new Subject("Mathe")).getId();

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":4.236}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value(4.24));

        gradeRepository.flush();
        entityManager.clear();
        assertThat(gradeRepository.findAll()).singleElement()
                .satisfies(grade -> assertThat(grade.getValue()).isEqualTo(4.24));
    }

    @Test
    void create_nonexistentSubject_currentlyReturns201AndStoresOrphanGrade() throws Exception {
        Long missingSubjectId = 999999L;
        assertThat(subjectRepository.existsById(missingSubjectId)).isFalse();

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + missingSubjectId + ",\"value\":5.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subjectId").value(missingSubjectId));

        gradeRepository.flush();
        entityManager.clear();
        assertThat(gradeRepository.findAll()).singleElement()
                .satisfies(grade -> assertThat(grade.getSubjectId()).isEqualTo(missingSubjectId));
        assertThat(subjectRepository.existsById(missingSubjectId)).isFalse();
    }
}

