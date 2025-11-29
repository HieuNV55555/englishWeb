package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.LessonTestSamples.*;
import static com.mycompany.myapp.domain.StudentProgressTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class StudentProgressTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(StudentProgress.class);
        StudentProgress studentProgress1 = getStudentProgressSample1();
        StudentProgress studentProgress2 = new StudentProgress();
        assertThat(studentProgress1).isNotEqualTo(studentProgress2);

        studentProgress2.setId(studentProgress1.getId());
        assertThat(studentProgress1).isEqualTo(studentProgress2);

        studentProgress2 = getStudentProgressSample2();
        assertThat(studentProgress1).isNotEqualTo(studentProgress2);
    }

    @Test
    void lessonTest() {
        StudentProgress studentProgress = getStudentProgressRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        studentProgress.setLesson(lessonBack);
        assertThat(studentProgress.getLesson()).isEqualTo(lessonBack);

        studentProgress.lesson(null);
        assertThat(studentProgress.getLesson()).isNull();
    }
}
