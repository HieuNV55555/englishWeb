package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.OptionTestSamples.*;
import static com.mycompany.myapp.domain.QuestionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class OptionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Option.class);
        Option option1 = getOptionSample1();
        Option option2 = new Option();
        assertThat(option1).isNotEqualTo(option2);

        option2.setId(option1.getId());
        assertThat(option1).isEqualTo(option2);

        option2 = getOptionSample2();
        assertThat(option1).isNotEqualTo(option2);
    }

    @Test
    void questionTest() {
        Option option = getOptionRandomSampleGenerator();
        Question questionBack = getQuestionRandomSampleGenerator();

        option.setQuestion(questionBack);
        assertThat(option.getQuestion()).isEqualTo(questionBack);

        option.question(null);
        assertThat(option.getQuestion()).isNull();
    }
}
