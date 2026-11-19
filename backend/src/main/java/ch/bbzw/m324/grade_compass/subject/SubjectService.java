package ch.bbzw.m324.grade_compass.subject;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Creates, lists, updates and deletes school subjects.
 *
 * <p>Names are trimmed before saving. Duplicate checks ignore case and report
 * HTTP 409; update and delete report HTTP 404 for an unknown subject ID.
 */
@Service
public class SubjectService {

    /** Repository used for subject persistence and duplicate checks. */
    private final SubjectRepository repository;

    /**
     * Creates a service using the supplied persistence repository.
     *
     * @param repository repository used to read and save subjects
     */
    public SubjectService(SubjectRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates a subject after trimming its name and checking for duplicates.
     * Request validation is performed by the controller before this call.
     *
     * @param request validated request containing the subject name
     * @return saved subject, including its assigned ID
     * @throws ResponseStatusException with HTTP 409 if the name already exists,
     *         ignoring case
     */
    public SubjectResponse create(CreateSubjectRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Subject already exists: " + name);
        }
        return SubjectResponse.from(repository.save(new Subject(name)));
    }

    /**
     * Returns all persisted subjects as response objects.
     *
     * @return all subjects, or an empty list if none exist
     */
    public List<SubjectResponse> findAll() {
        return repository.findAll().stream().map(SubjectResponse::from).toList();
    }

    /**
     * Renames a subject within a transaction, trimming the supplied name.
     * The duplicate check excludes the subject being updated.
     *
     * @param id ID of the subject to update
     * @param request validated request containing the replacement name
     * @return saved subject with its updated name
     * @throws ResponseStatusException with HTTP 404 if the ID is unknown, or
     *         HTTP 409 if another subject already has the name, ignoring case
     */
    @Transactional
    public SubjectResponse update(Long id, CreateSubjectRequest request) {
        Subject subject = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found: " + id));
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Subject already exists: " + name);
        }
        subject.setName(name);
        return SubjectResponse.from(repository.save(subject));
    }

    /**
     * Deletes an existing subject by ID.
     *
     * @param id ID of the subject to delete
     * @throws ResponseStatusException with HTTP 404 if the ID is unknown
     */
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found: " + id);
        }
        repository.deleteById(id);
    }
}
