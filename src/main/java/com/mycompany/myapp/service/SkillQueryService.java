package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Skill;
import com.mycompany.myapp.repository.SkillRepository;
import com.mycompany.myapp.service.criteria.SkillCriteria;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Skill} entities in the database.
 * The main input is a {@link SkillCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link Skill} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class SkillQueryService extends QueryService<Skill> {

    private static final Logger LOG = LoggerFactory.getLogger(SkillQueryService.class);

    private final SkillRepository skillRepository;

    public SkillQueryService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Return a {@link Page} of {@link Skill} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<Skill> findByCriteria(SkillCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Skill> specification = createSpecification(criteria);
        return skillRepository.findAll(specification, page);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(SkillCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Skill> specification = createSpecification(criteria);
        return skillRepository.count(specification);
    }

    /**
     * Function to convert {@link SkillCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Skill> createSpecification(SkillCriteria criteria) {
        Specification<Skill> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Skill_.id),
                buildStringSpecification(criteria.getTitle(), Skill_.title),
                buildStringSpecification(criteria.getDescription(), Skill_.description),
                buildStringSpecification(criteria.getIcon(), Skill_.icon),
                buildStringSpecification(criteria.getColor(), Skill_.color),
                buildSpecification(criteria.getLessonsId(), root -> root.join(Skill_.lessons, JoinType.LEFT).get(Lesson_.id)),
                buildSpecification(criteria.getCourseId(), root -> root.join(Skill_.course, JoinType.LEFT).get(Course_.id))
            );
        }
        return specification;
    }
}
