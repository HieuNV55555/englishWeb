package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.CourseTestSamples.*;
import static com.mycompany.myapp.domain.LessonTestSamples.*;
import static com.mycompany.myapp.domain.SkillTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SkillTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Skill.class);
        Skill skill1 = getSkillSample1();
        Skill skill2 = new Skill();
        assertThat(skill1).isNotEqualTo(skill2);

        skill2.setId(skill1.getId());
        assertThat(skill1).isEqualTo(skill2);

        skill2 = getSkillSample2();
        assertThat(skill1).isNotEqualTo(skill2);
    }

    @Test
    void lessonsTest() {
        Skill skill = getSkillRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        skill.addLessons(lessonBack);
        assertThat(skill.getLessons()).containsOnly(lessonBack);
        assertThat(lessonBack.getSkill()).isEqualTo(skill);

        skill.removeLessons(lessonBack);
        assertThat(skill.getLessons()).doesNotContain(lessonBack);
        assertThat(lessonBack.getSkill()).isNull();

        skill.lessons(new HashSet<>(Set.of(lessonBack)));
        assertThat(skill.getLessons()).containsOnly(lessonBack);
        assertThat(lessonBack.getSkill()).isEqualTo(skill);

        skill.setLessons(new HashSet<>());
        assertThat(skill.getLessons()).doesNotContain(lessonBack);
        assertThat(lessonBack.getSkill()).isNull();
    }

    @Test
    void courseTest() {
        Skill skill = getSkillRandomSampleGenerator();
        Course courseBack = getCourseRandomSampleGenerator();

        skill.setCourse(courseBack);
        assertThat(skill.getCourse()).isEqualTo(courseBack);

        skill.course(null);
        assertThat(skill.getCourse()).isNull();
    }
}
