package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Lesson;
import com.mycompany.myapp.repository.LessonRepository;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Lesson}.
 */
@Service
@Transactional
public class LessonService {

    private static final Logger LOG = LoggerFactory.getLogger(LessonService.class);

    private final LessonRepository lessonRepository;

    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    /**
     * Save a lesson.
     *
     * @param lesson the entity to save.
     * @return the persisted entity.
     */
    public Lesson save(Lesson lesson) {
        LOG.debug("Request to save Lesson : {}", lesson);
        return lessonRepository.save(lesson);
    }

    /**
     * Update a lesson.
     *
     * @param lesson the entity to save.
     * @return the persisted entity.
     */
    public Lesson update(Lesson lesson) {
        LOG.debug("Request to update Lesson : {}", lesson);
        return lessonRepository.save(lesson);
    }

    /**
     * Partially update a lesson.
     *
     * @param lesson the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<Lesson> partialUpdate(Lesson lesson) {
        LOG.debug("Request to partially update Lesson : {}", lesson);

        return lessonRepository
            .findById(lesson.getId())
            .map(existingLesson -> {
                if (lesson.getTitle() != null) {
                    existingLesson.setTitle(lesson.getTitle());
                }
                if (lesson.getOrder() != null) {
                    existingLesson.setOrder(lesson.getOrder());
                }

                return existingLesson;
            })
            .map(lessonRepository::save);
    }

    /**
     * Get one lesson by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<Lesson> findOne(Long id) {
        LOG.debug("Request to get Lesson : {}", id);
        return lessonRepository.findById(id);
    }

    /**
     * Delete the lesson by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Lesson : {}", id);
        lessonRepository.deleteById(id);
    }
}
