package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Option;
import com.mycompany.myapp.repository.OptionRepository;
import com.mycompany.myapp.service.criteria.OptionCriteria;
import jakarta.persistence.criteria.JoinType;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Option} entities in the database.
 * The main input is a {@link OptionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link Option} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class OptionQueryService extends QueryService<Option> {

    private static final Logger LOG = LoggerFactory.getLogger(OptionQueryService.class);

    private final OptionRepository optionRepository;

    public OptionQueryService(OptionRepository optionRepository) {
        this.optionRepository = optionRepository;
    }

    /**
     * Return a {@link List} of {@link Option} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<Option> findByCriteria(OptionCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<Option> specification = createSpecification(criteria);
        return optionRepository.findAll(specification);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(OptionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Option> specification = createSpecification(criteria);
        return optionRepository.count(specification);
    }

    /**
     * Function to convert {@link OptionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Option> createSpecification(OptionCriteria criteria) {
        Specification<Option> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Option_.id),
                buildStringSpecification(criteria.getText(), Option_.text),
                buildSpecification(criteria.getIsCorrect(), Option_.isCorrect),
                buildSpecification(criteria.getQuestionId(), root -> root.join(Option_.question, JoinType.LEFT).get(Question_.id))
            );
        }
        return specification;
    }
}
