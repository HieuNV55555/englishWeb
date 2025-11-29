package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class SkillCriteriaTest {

    @Test
    void newSkillCriteriaHasAllFiltersNullTest() {
        var skillCriteria = new SkillCriteria();
        assertThat(skillCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void skillCriteriaFluentMethodsCreatesFiltersTest() {
        var skillCriteria = new SkillCriteria();

        setAllFilters(skillCriteria);

        assertThat(skillCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void skillCriteriaCopyCreatesNullFilterTest() {
        var skillCriteria = new SkillCriteria();
        var copy = skillCriteria.copy();

        assertThat(skillCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(skillCriteria)
        );
    }

    @Test
    void skillCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var skillCriteria = new SkillCriteria();
        setAllFilters(skillCriteria);

        var copy = skillCriteria.copy();

        assertThat(skillCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(skillCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var skillCriteria = new SkillCriteria();

        assertThat(skillCriteria).hasToString("SkillCriteria{}");
    }

    private static void setAllFilters(SkillCriteria skillCriteria) {
        skillCriteria.id();
        skillCriteria.title();
        skillCriteria.description();
        skillCriteria.icon();
        skillCriteria.color();
        skillCriteria.lessonsId();
        skillCriteria.courseId();
        skillCriteria.distinct();
    }

    private static Condition<SkillCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTitle()) &&
                condition.apply(criteria.getDescription()) &&
                condition.apply(criteria.getIcon()) &&
                condition.apply(criteria.getColor()) &&
                condition.apply(criteria.getLessonsId()) &&
                condition.apply(criteria.getCourseId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<SkillCriteria> copyFiltersAre(SkillCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTitle(), copy.getTitle()) &&
                condition.apply(criteria.getDescription(), copy.getDescription()) &&
                condition.apply(criteria.getIcon(), copy.getIcon()) &&
                condition.apply(criteria.getColor(), copy.getColor()) &&
                condition.apply(criteria.getLessonsId(), copy.getLessonsId()) &&
                condition.apply(criteria.getCourseId(), copy.getCourseId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
