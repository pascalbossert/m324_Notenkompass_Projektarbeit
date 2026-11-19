package ch.bbzw.m324.grade_compass.subject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubjectServiceTest {

    @Mock
    private SubjectRepository repository;

    @InjectMocks
    private SubjectService service;

    @Test
    void create_savesSubjectAndReturnsResponse() {
        when(repository.existsByNameIgnoreCase("Mathe")).thenReturn(false);
        when(repository.save(any(Subject.class))).thenAnswer(inv -> inv.getArgument(0));

        SubjectResponse response = service.create(new CreateSubjectRequest("Mathe"));

        assertThat(response.name()).isEqualTo("Mathe");
        verify(repository).save(any(Subject.class));
    }

    @Test
    void create_trimsNameBeforeCheckingAndSaving() {
        when(repository.existsByNameIgnoreCase("Mathe")).thenReturn(false);
        when(repository.save(any(Subject.class))).thenAnswer(inv -> inv.getArgument(0));

        SubjectResponse response = service.create(new CreateSubjectRequest("  Mathe  "));

        ArgumentCaptor<Subject> captor = ArgumentCaptor.forClass(Subject.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Mathe");
        assertThat(response.name()).isEqualTo("Mathe");
        verify(repository).existsByNameIgnoreCase("Mathe");
    }

    @Test
    void create_duplicateName_throwsConflictAndDoesNotSave() {
        when(repository.existsByNameIgnoreCase("Mathe")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateSubjectRequest("Mathe")))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT))
                .hasMessageContaining("Mathe");

        verify(repository, never()).save(any());
    }

    @Test
    void create_duplicateDetectedAfterTrimming_throwsConflict() {
        when(repository.existsByNameIgnoreCase("Mathe")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateSubjectRequest("  Mathe ")))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));

        verify(repository, never()).save(any());
    }

    @Test
    void update_changesNameAndTrimsWhitespace() {
        Subject subject = new Subject("Mathe");
        when(repository.findById(1L)).thenReturn(Optional.of(subject));
        when(repository.existsByNameIgnoreCaseAndIdNot("Physik", 1L)).thenReturn(false);
        when(repository.save(subject)).thenAnswer(inv -> inv.getArgument(0));

        SubjectResponse response = service.update(1L, new CreateSubjectRequest("  Physik  "));

        ArgumentCaptor<Subject> captor = ArgumentCaptor.forClass(Subject.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(subject);
        assertThat(captor.getValue().getName()).isEqualTo("Physik");
        assertThat(response.name()).isEqualTo("Physik");
        verify(repository).existsByNameIgnoreCaseAndIdNot("Physik", 1L);
    }

    @Test
    void update_unknownId_throwsNotFoundAndDoesNotSave() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, new CreateSubjectRequest("Physik")))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(repository).findById(99L);
        verify(repository, never()).save(any());
        verifyNoMoreInteractions(repository);
    }

    @Test
    void update_nameUsedByAnotherSubject_throwsConflictAndDoesNotSave() {
        Subject subject = new Subject("Mathe");
        when(repository.findById(1L)).thenReturn(Optional.of(subject));
        when(repository.existsByNameIgnoreCaseAndIdNot("Physik", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, new CreateSubjectRequest("  Physik  ")))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));

        verify(repository).existsByNameIgnoreCaseAndIdNot("Physik", 1L);
        verify(repository, never()).save(any());
        assertThat(subject.getName()).isEqualTo("Mathe");
    }

    @Test
    void delete_existingId_deletesSubject() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void delete_unknownId_throwsNotFoundAndDoesNotDelete() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        verify(repository).existsById(99L);
        verify(repository, never()).deleteById(any());
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findAll_mapsEntitiesToResponses() {
        when(repository.findAll()).thenReturn(List.of(new Subject("Mathe"), new Subject("Deutsch")));

        List<SubjectResponse> result = service.findAll();

        assertThat(result).extracting(SubjectResponse::name).containsExactly("Mathe", "Deutsch");
    }

    @Test
    void findAll_returnsEmptyListWhenNoSubjectsExist() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.findAll()).isEmpty();
    }
}
