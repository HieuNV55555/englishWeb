package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Question;
import com.mycompany.myapp.repository.QuestionRepository;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Question}.
 */
@Service
@Transactional
public class QuestionService {

    private static final Logger LOG = LoggerFactory.getLogger(QuestionService.class);

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    /**
     * Save a question.
     *
     * @param question the entity to save.
     * @return the persisted entity.
     */
    public Question save(Question question) {
        LOG.debug("Request to save Question : {}", question);
        return questionRepository.save(question);
    }

    /**
     * Update a question.
     *
     * @param question the entity to save.
     * @return the persisted entity.
     */
    public Question update(Question question) {
        LOG.debug("Request to update Question : {}", question);
        return questionRepository.save(question);
    }

    /**
     * Partially update a question.
     *
     * @param question the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<Question> partialUpdate(Question question) {
        LOG.debug("Request to partially update Question : {}", question);

        return questionRepository
            .findById(question.getId())
            .map(existingQuestion -> {
                if (question.getText() != null) {
                    existingQuestion.setText(question.getText());
                }
                if (question.getType() != null) {
                    existingQuestion.setType(question.getType());
                }
                if (question.getAudioUrl() != null) {
                    existingQuestion.setAudioUrl(question.getAudioUrl());
                }
                if (question.getCorrectAnswer() != null) {
                    existingQuestion.setCorrectAnswer(question.getCorrectAnswer());
                }

                return existingQuestion;
            })
            .map(questionRepository::save);
    }

    /**
     * Get one question by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<Question> findOne(Long id) {
        LOG.debug("Request to get Question : {}", id);
        return questionRepository.findById(id);
    }

    /**
     * Delete the question by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Question : {}", id);
        questionRepository.deleteById(id);
    }
}
