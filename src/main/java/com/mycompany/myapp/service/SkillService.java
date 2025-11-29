package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Skill;
import com.mycompany.myapp.repository.SkillRepository;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Skill}.
 */
@Service
@Transactional
public class SkillService {

    private static final Logger LOG = LoggerFactory.getLogger(SkillService.class);

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Save a skill.
     *
     * @param skill the entity to save.
     * @return the persisted entity.
     */
    public Skill save(Skill skill) {
        LOG.debug("Request to save Skill : {}", skill);
        return skillRepository.save(skill);
    }

    /**
     * Update a skill.
     *
     * @param skill the entity to save.
     * @return the persisted entity.
     */
    public Skill update(Skill skill) {
        LOG.debug("Request to update Skill : {}", skill);
        return skillRepository.save(skill);
    }

    /**
     * Partially update a skill.
     *
     * @param skill the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<Skill> partialUpdate(Skill skill) {
        LOG.debug("Request to partially update Skill : {}", skill);

        return skillRepository
            .findById(skill.getId())
            .map(existingSkill -> {
                if (skill.getTitle() != null) {
                    existingSkill.setTitle(skill.getTitle());
                }
                if (skill.getDescription() != null) {
                    existingSkill.setDescription(skill.getDescription());
                }
                if (skill.getIcon() != null) {
                    existingSkill.setIcon(skill.getIcon());
                }
                if (skill.getColor() != null) {
                    existingSkill.setColor(skill.getColor());
                }

                return existingSkill;
            })
            .map(skillRepository::save);
    }

    /**
     * Get one skill by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<Skill> findOne(Long id) {
        LOG.debug("Request to get Skill : {}", id);
        return skillRepository.findById(id);
    }

    /**
     * Delete the skill by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Skill : {}", id);
        skillRepository.deleteById(id);
    }
}
