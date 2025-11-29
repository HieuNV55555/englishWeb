package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.CourseTestSamples.*;
import static com.mycompany.myapp.domain.SkillTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CourseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Course.class);
        Course course1 = getCourseSample1();
        Course course2 = new Course();
        assertThat(course1).isNotEqualTo(course2);

        course2.setId(course1.getId());
        assertThat(course1).isEqualTo(course2);

        course2 = getCourseSample2();
        assertThat(course1).isNotEqualTo(course2);
    }

    @Test
    void skillsTest() {
        Course course = getCourseRandomSampleGenerator();
        Skill skillBack = getSkillRandomSampleGenerator();

        course.addSkills(skillBack);
        assertThat(course.getSkills()).containsOnly(skillBack);
        assertThat(skillBack.getCourse()).isEqualTo(course);

        course.removeSkills(skillBack);
        assertThat(course.getSkills()).doesNotContain(skillBack);
        assertThat(skillBack.getCourse()).isNull();

        course.skills(new HashSet<>(Set.of(skillBack)));
        assertThat(course.getSkills()).containsOnly(skillBack);
        assertThat(skillBack.getCourse()).isEqualTo(course);

        course.setSkills(new HashSet<>());
        assertThat(course.getSkills()).doesNotContain(skillBack);
        assertThat(skillBack.getCourse()).isNull();
    }
}
