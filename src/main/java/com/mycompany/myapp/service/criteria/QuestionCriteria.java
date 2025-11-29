package com.mycompany.myapp.service.criteria;

import com.mycompany.myapp.domain.enumeration.QuestionType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.mycompany.myapp.domain.Question} entity. This class is used
 * in {@link com.mycompany.myapp.web.rest.QuestionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /questions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class QuestionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering QuestionType
     */
    public static class QuestionTypeFilter extends Filter<QuestionType> {

        public QuestionTypeFilter() {}

        public QuestionTypeFilter(QuestionTypeFilter filter) {
            super(filter);
        }

        @Override
        public QuestionTypeFilter copy() {
            return new QuestionTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter text;

    private QuestionTypeFilter type;

    private StringFilter audioUrl;

    private StringFilter correctAnswer;

    private LongFilter optionsId;

    private LongFilter lessonId;

    private Boolean distinct;

    public QuestionCriteria() {}

    public QuestionCriteria(QuestionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.text = other.optionalText().map(StringFilter::copy).orElse(null);
        this.type = other.optionalType().map(QuestionTypeFilter::copy).orElse(null);
        this.audioUrl = other.optionalAudioUrl().map(StringFilter::copy).orElse(null);
        this.correctAnswer = other.optionalCorrectAnswer().map(StringFilter::copy).orElse(null);
        this.optionsId = other.optionalOptionsId().map(LongFilter::copy).orElse(null);
        this.lessonId = other.optionalLessonId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public QuestionCriteria copy() {
        return new QuestionCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getText() {
        return text;
    }

    public Optional<StringFilter> optionalText() {
        return Optional.ofNullable(text);
    }

    public StringFilter text() {
        if (text == null) {
            setText(new StringFilter());
        }
        return text;
    }

    public void setText(StringFilter text) {
        this.text = text;
    }

    public QuestionTypeFilter getType() {
        return type;
    }

    public Optional<QuestionTypeFilter> optionalType() {
        return Optional.ofNullable(type);
    }

    public QuestionTypeFilter type() {
        if (type == null) {
            setType(new QuestionTypeFilter());
        }
        return type;
    }

    public void setType(QuestionTypeFilter type) {
        this.type = type;
    }

    public StringFilter getAudioUrl() {
        return audioUrl;
    }

    public Optional<StringFilter> optionalAudioUrl() {
        return Optional.ofNullable(audioUrl);
    }

    public StringFilter audioUrl() {
        if (audioUrl == null) {
            setAudioUrl(new StringFilter());
        }
        return audioUrl;
    }

    public void setAudioUrl(StringFilter audioUrl) {
        this.audioUrl = audioUrl;
    }

    public StringFilter getCorrectAnswer() {
        return correctAnswer;
    }

    public Optional<StringFilter> optionalCorrectAnswer() {
        return Optional.ofNullable(correctAnswer);
    }

    public StringFilter correctAnswer() {
        if (correctAnswer == null) {
            setCorrectAnswer(new StringFilter());
        }
        return correctAnswer;
    }

    public void setCorrectAnswer(StringFilter correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public LongFilter getOptionsId() {
        return optionsId;
    }

    public Optional<LongFilter> optionalOptionsId() {
        return Optional.ofNullable(optionsId);
    }

    public LongFilter optionsId() {
        if (optionsId == null) {
            setOptionsId(new LongFilter());
        }
        return optionsId;
    }

    public void setOptionsId(LongFilter optionsId) {
        this.optionsId = optionsId;
    }

    public LongFilter getLessonId() {
        return lessonId;
    }

    public Optional<LongFilter> optionalLessonId() {
        return Optional.ofNullable(lessonId);
    }

    public LongFilter lessonId() {
        if (lessonId == null) {
            setLessonId(new LongFilter());
        }
        return lessonId;
    }

    public void setLessonId(LongFilter lessonId) {
        this.lessonId = lessonId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final QuestionCriteria that = (QuestionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(text, that.text) &&
            Objects.equals(type, that.type) &&
            Objects.equals(audioUrl, that.audioUrl) &&
            Objects.equals(correctAnswer, that.correctAnswer) &&
            Objects.equals(optionsId, that.optionsId) &&
            Objects.equals(lessonId, that.lessonId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, text, type, audioUrl, correctAnswer, optionsId, lessonId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "QuestionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalText().map(f -> "text=" + f + ", ").orElse("") +
            optionalType().map(f -> "type=" + f + ", ").orElse("") +
            optionalAudioUrl().map(f -> "audioUrl=" + f + ", ").orElse("") +
            optionalCorrectAnswer().map(f -> "correctAnswer=" + f + ", ").orElse("") +
            optionalOptionsId().map(f -> "optionsId=" + f + ", ").orElse("") +
            optionalLessonId().map(f -> "lessonId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
