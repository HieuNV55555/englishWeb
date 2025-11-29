package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Option;
import com.mycompany.myapp.repository.OptionRepository;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Option}.
 */
@Service
@Transactional
public class OptionService {

    private static final Logger LOG = LoggerFactory.getLogger(OptionService.class);

    private final OptionRepository optionRepository;

    public OptionService(OptionRepository optionRepository) {
        this.optionRepository = optionRepository;
    }

    /**
     * Save a option.
     *
     * @param option the entity to save.
     * @return the persisted entity.
     */
    public Option save(Option option) {
        LOG.debug("Request to save Option : {}", option);
        return optionRepository.save(option);
    }

    /**
     * Update a option.
     *
     * @param option the entity to save.
     * @return the persisted entity.
     */
    public Option update(Option option) {
        LOG.debug("Request to update Option : {}", option);
        return optionRepository.save(option);
    }

    /**
     * Partially update a option.
     *
     * @param option the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<Option> partialUpdate(Option option) {
        LOG.debug("Request to partially update Option : {}", option);

        return optionRepository
            .findById(option.getId())
            .map(existingOption -> {
                if (option.getText() != null) {
                    existingOption.setText(option.getText());
                }
                if (option.getIsCorrect() != null) {
                    existingOption.setIsCorrect(option.getIsCorrect());
                }

                return existingOption;
            })
            .map(optionRepository::save);
    }

    /**
     * Get one option by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<Option> findOne(Long id) {
        LOG.debug("Request to get Option : {}", id);
        return optionRepository.findById(id);
    }

    /**
     * Delete the option by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Option : {}", id);
        optionRepository.deleteById(id);
    }
}
