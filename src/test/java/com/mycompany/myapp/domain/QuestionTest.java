package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.LessonTestSamples.*;
import static com.mycompany.myapp.domain.OptionTestSamples.*;
import static com.mycompany.myapp.domain.QuestionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class QuestionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Question.class);
        Question question1 = getQuestionSample1();
        Question question2 = new Question();
        assertThat(question1).isNotEqualTo(question2);

        question2.setId(question1.getId());
        assertThat(question1).isEqualTo(question2);

        question2 = getQuestionSample2();
        assertThat(question1).isNotEqualTo(question2);
    }

    @Test
    void optionsTest() {
        Question question = getQuestionRandomSampleGenerator();
        Option optionBack = getOptionRandomSampleGenerator();

        question.addOptions(optionBack);
        assertThat(question.getOptions()).containsOnly(optionBack);
        assertThat(optionBack.getQuestion()).isEqualTo(question);

        question.removeOptions(optionBack);
        assertThat(question.getOptions()).doesNotContain(optionBack);
        assertThat(optionBack.getQuestion()).isNull();

        question.options(new HashSet<>(Set.of(optionBack)));
        assertThat(question.getOptions()).containsOnly(optionBack);
        assertThat(optionBack.getQuestion()).isEqualTo(question);

        question.setOptions(new HashSet<>());
        assertThat(question.getOptions()).doesNotContain(optionBack);
        assertThat(optionBack.getQuestion()).isNull();
    }

    @Test
    void lessonTest() {
        Question question = getQuestionRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        question.setLesson(lessonBack);
        assertThat(question.getLesson()).isEqualTo(lessonBack);

        question.lesson(null);
        assertThat(question.getLesson()).isNull();
    }
}
