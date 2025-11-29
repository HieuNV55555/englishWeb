package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.LessonTestSamples.*;
import static com.mycompany.myapp.domain.QuestionTestSamples.*;
import static com.mycompany.myapp.domain.SkillTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LessonTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Lesson.class);
        Lesson lesson1 = getLessonSample1();
        Lesson lesson2 = new Lesson();
        assertThat(lesson1).isNotEqualTo(lesson2);

        lesson2.setId(lesson1.getId());
        assertThat(lesson1).isEqualTo(lesson2);

        lesson2 = getLessonSample2();
        assertThat(lesson1).isNotEqualTo(lesson2);
    }

    @Test
    void questionsTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        Question questionBack = getQuestionRandomSampleGenerator();

        lesson.addQuestions(questionBack);
        assertThat(lesson.getQuestions()).containsOnly(questionBack);
        assertThat(questionBack.getLesson()).isEqualTo(lesson);

        lesson.removeQuestions(questionBack);
        assertThat(lesson.getQuestions()).doesNotContain(questionBack);
        assertThat(questionBack.getLesson()).isNull();

        lesson.questions(new HashSet<>(Set.of(questionBack)));
        assertThat(lesson.getQuestions()).containsOnly(questionBack);
        assertThat(questionBack.getLesson()).isEqualTo(lesson);

        lesson.setQuestions(new HashSet<>());
        assertThat(lesson.getQuestions()).doesNotContain(questionBack);
        assertThat(questionBack.getLesson()).isNull();
    }

    @Test
    void skillTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        Skill skillBack = getSkillRandomSampleGenerator();

        lesson.setSkill(skillBack);
        assertThat(lesson.getSkill()).isEqualTo(skillBack);

        lesson.skill(null);
        assertThat(lesson.getSkill()).isNull();
    }
}
