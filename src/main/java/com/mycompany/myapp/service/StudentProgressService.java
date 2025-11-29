package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.StudentProgress;
import com.mycompany.myapp.repository.StudentProgressRepository;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.StudentProgress}.
 */
@Service
@Transactional
public class StudentProgressService {

    private static final Logger LOG = LoggerFactory.getLogger(StudentProgressService.class);

    private final StudentProgressRepository studentProgressRepository;

    public StudentProgressService(StudentProgressRepository studentProgressRepository) {
        this.studentProgressRepository = studentProgressRepository;
    }

    /**
     * Save a studentProgress.
     *
     * @param studentProgress the entity to save.
     * @return the persisted entity.
     */
    public StudentProgress save(StudentProgress studentProgress) {
        LOG.debug("Request to save StudentProgress : {}", studentProgress);
        return studentProgressRepository.save(studentProgress);
    }

    /**
     * Update a studentProgress.
     *
     * @param studentProgress the entity to save.
     * @return the persisted entity.
     */
    public StudentProgress update(StudentProgress studentProgress) {
        LOG.debug("Request to update StudentProgress : {}", studentProgress);
        return studentProgressRepository.save(studentProgress);
    }

    /**
     * Partially update a studentProgress.
     *
     * @param studentProgress the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<StudentProgress> partialUpdate(StudentProgress studentProgress) {
        LOG.debug("Request to partially update StudentProgress : {}", studentProgress);

        return studentProgressRepository
            .findById(studentProgress.getId())
            .map(existingStudentProgress -> {
                if (studentProgress.getIsCompleted() != null) {
                    existingStudentProgress.setIsCompleted(studentProgress.getIsCompleted());
                }
                if (studentProgress.getScore() != null) {
                    existingStudentProgress.setScore(studentProgress.getScore());
                }
                if (studentProgress.getCompletedAt() != null) {
                    existingStudentProgress.setCompletedAt(studentProgress.getCompletedAt());
                }

                return existingStudentProgress;
            })
            .map(studentProgressRepository::save);
    }

    /**
     * Get all the studentProgresses.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<StudentProgress> findAll() {
        LOG.debug("Request to get all StudentProgresses");
        return studentProgressRepository.findAll();
    }

    /**
     * Get all the studentProgresses with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<StudentProgress> findAllWithEagerRelationships(Pageable pageable) {
        return studentProgressRepository.findAllWithEagerRelationships(pageable);
    }

    /**
     * Get one studentProgress by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<StudentProgress> findOne(Long id) {
        LOG.debug("Request to get StudentProgress : {}", id);
        return studentProgressRepository.findOneWithEagerRelationships(id);
    }

    /**
     * Delete the studentProgress by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete StudentProgress : {}", id);
        studentProgressRepository.deleteById(id);
    }
}
