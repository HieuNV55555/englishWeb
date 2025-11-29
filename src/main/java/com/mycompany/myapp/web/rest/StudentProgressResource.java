package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.StudentProgress;
import com.mycompany.myapp.repository.StudentProgressRepository;
import com.mycompany.myapp.service.StudentProgressService;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.StudentProgress}.
 */
@RestController
@RequestMapping("/api/student-progresses")
public class StudentProgressResource {

    private static final Logger LOG = LoggerFactory.getLogger(StudentProgressResource.class);

    private static final String ENTITY_NAME = "studentProgress";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final StudentProgressService studentProgressService;

    private final StudentProgressRepository studentProgressRepository;

    public StudentProgressResource(StudentProgressService studentProgressService, StudentProgressRepository studentProgressRepository) {
        this.studentProgressService = studentProgressService;
        this.studentProgressRepository = studentProgressRepository;
    }

    /**
     * {@code POST  /student-progresses} : Create a new studentProgress.
     *
     * @param studentProgress the studentProgress to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new studentProgress, or with status {@code 400 (Bad Request)} if the studentProgress has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<StudentProgress> createStudentProgress(@RequestBody StudentProgress studentProgress) throws URISyntaxException {
        LOG.debug("REST request to save StudentProgress : {}", studentProgress);
        if (studentProgress.getId() != null) {
            throw new BadRequestAlertException("A new studentProgress cannot already have an ID", ENTITY_NAME, "idexists");
        }
        studentProgress = studentProgressService.save(studentProgress);
        return ResponseEntity.created(new URI("/api/student-progresses/" + studentProgress.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, studentProgress.getId().toString()))
            .body(studentProgress);
    }

    /**
     * {@code PUT  /student-progresses/:id} : Updates an existing studentProgress.
     *
     * @param id the id of the studentProgress to save.
     * @param studentProgress the studentProgress to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated studentProgress,
     * or with status {@code 400 (Bad Request)} if the studentProgress is not valid,
     * or with status {@code 500 (Internal Server Error)} if the studentProgress couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<StudentProgress> updateStudentProgress(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody StudentProgress studentProgress
    ) throws URISyntaxException {
        LOG.debug("REST request to update StudentProgress : {}, {}", id, studentProgress);
        if (studentProgress.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, studentProgress.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!studentProgressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        studentProgress = studentProgressService.update(studentProgress);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, studentProgress.getId().toString()))
            .body(studentProgress);
    }

    /**
     * {@code PATCH  /student-progresses/:id} : Partial updates given fields of an existing studentProgress, field will ignore if it is null
     *
     * @param id the id of the studentProgress to save.
     * @param studentProgress the studentProgress to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated studentProgress,
     * or with status {@code 400 (Bad Request)} if the studentProgress is not valid,
     * or with status {@code 404 (Not Found)} if the studentProgress is not found,
     * or with status {@code 500 (Internal Server Error)} if the studentProgress couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<StudentProgress> partialUpdateStudentProgress(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody StudentProgress studentProgress
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update StudentProgress partially : {}, {}", id, studentProgress);
        if (studentProgress.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, studentProgress.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!studentProgressRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<StudentProgress> result = studentProgressService.partialUpdate(studentProgress);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, studentProgress.getId().toString())
        );
    }

    /**
     * {@code GET  /student-progresses} : get all the studentProgresses.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of studentProgresses in body.
     */
    @GetMapping("")
    public List<StudentProgress> getAllStudentProgresses(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all StudentProgresses");
        return studentProgressService.findAll();
    }

    /**
     * {@code GET  /student-progresses/:id} : get the "id" studentProgress.
     *
     * @param id the id of the studentProgress to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the studentProgress, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<StudentProgress> getStudentProgress(@PathVariable("id") Long id) {
        LOG.debug("REST request to get StudentProgress : {}", id);
        Optional<StudentProgress> studentProgress = studentProgressService.findOne(id);
        return ResponseUtil.wrapOrNotFound(studentProgress);
    }

    /**
     * {@code DELETE  /student-progresses/:id} : delete the "id" studentProgress.
     *
     * @param id the id of the studentProgress to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentProgress(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete StudentProgress : {}", id);
        studentProgressService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
