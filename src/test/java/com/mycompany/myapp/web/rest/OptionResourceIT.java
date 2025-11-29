package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.OptionAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Option;
import com.mycompany.myapp.domain.Question;
import com.mycompany.myapp.repository.OptionRepository;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link OptionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OptionResourceIT {

    private static final String DEFAULT_TEXT = "AAAAAAAAAA";
    private static final String UPDATED_TEXT = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_CORRECT = false;
    private static final Boolean UPDATED_IS_CORRECT = true;

    private static final String ENTITY_API_URL = "/api/options";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private OptionRepository optionRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOptionMockMvc;

    private Option option;

    private Option insertedOption;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Option createEntity() {
        return new Option().text(DEFAULT_TEXT).isCorrect(DEFAULT_IS_CORRECT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Option createUpdatedEntity() {
        return new Option().text(UPDATED_TEXT).isCorrect(UPDATED_IS_CORRECT);
    }

    @BeforeEach
    void initTest() {
        option = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedOption != null) {
            optionRepository.delete(insertedOption);
            insertedOption = null;
        }
    }

    @Test
    @Transactional
    void createOption() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Option
        var returnedOption = om.readValue(
            restOptionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(option)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Option.class
        );

        // Validate the Option in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertOptionUpdatableFieldsEquals(returnedOption, getPersistedOption(returnedOption));

        insertedOption = returnedOption;
    }

    @Test
    @Transactional
    void createOptionWithExistingId() throws Exception {
        // Create the Option with an existing ID
        option.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restOptionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(option)))
            .andExpect(status().isBadRequest());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTextIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        option.setText(null);

        // Create the Option, which fails.

        restOptionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(option)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkIsCorrectIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        option.setIsCorrect(null);

        // Create the Option, which fails.

        restOptionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(option)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllOptions() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList
        restOptionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(option.getId().intValue())))
            .andExpect(jsonPath("$.[*].text").value(hasItem(DEFAULT_TEXT)))
            .andExpect(jsonPath("$.[*].isCorrect").value(hasItem(DEFAULT_IS_CORRECT)));
    }

    @Test
    @Transactional
    void getOption() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get the option
        restOptionMockMvc
            .perform(get(ENTITY_API_URL_ID, option.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(option.getId().intValue()))
            .andExpect(jsonPath("$.text").value(DEFAULT_TEXT))
            .andExpect(jsonPath("$.isCorrect").value(DEFAULT_IS_CORRECT));
    }

    @Test
    @Transactional
    void getOptionsByIdFiltering() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        Long id = option.getId();

        defaultOptionFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultOptionFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultOptionFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllOptionsByTextIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where text equals to
        defaultOptionFiltering("text.equals=" + DEFAULT_TEXT, "text.equals=" + UPDATED_TEXT);
    }

    @Test
    @Transactional
    void getAllOptionsByTextIsInShouldWork() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where text in
        defaultOptionFiltering("text.in=" + DEFAULT_TEXT + "," + UPDATED_TEXT, "text.in=" + UPDATED_TEXT);
    }

    @Test
    @Transactional
    void getAllOptionsByTextIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where text is not null
        defaultOptionFiltering("text.specified=true", "text.specified=false");
    }

    @Test
    @Transactional
    void getAllOptionsByTextContainsSomething() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where text contains
        defaultOptionFiltering("text.contains=" + DEFAULT_TEXT, "text.contains=" + UPDATED_TEXT);
    }

    @Test
    @Transactional
    void getAllOptionsByTextNotContainsSomething() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where text does not contain
        defaultOptionFiltering("text.doesNotContain=" + UPDATED_TEXT, "text.doesNotContain=" + DEFAULT_TEXT);
    }

    @Test
    @Transactional
    void getAllOptionsByIsCorrectIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where isCorrect equals to
        defaultOptionFiltering("isCorrect.equals=" + DEFAULT_IS_CORRECT, "isCorrect.equals=" + UPDATED_IS_CORRECT);
    }

    @Test
    @Transactional
    void getAllOptionsByIsCorrectIsInShouldWork() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where isCorrect in
        defaultOptionFiltering("isCorrect.in=" + DEFAULT_IS_CORRECT + "," + UPDATED_IS_CORRECT, "isCorrect.in=" + UPDATED_IS_CORRECT);
    }

    @Test
    @Transactional
    void getAllOptionsByIsCorrectIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        // Get all the optionList where isCorrect is not null
        defaultOptionFiltering("isCorrect.specified=true", "isCorrect.specified=false");
    }

    @Test
    @Transactional
    void getAllOptionsByQuestionIsEqualToSomething() throws Exception {
        Question question;
        if (TestUtil.findAll(em, Question.class).isEmpty()) {
            optionRepository.saveAndFlush(option);
            question = QuestionResourceIT.createEntity();
        } else {
            question = TestUtil.findAll(em, Question.class).get(0);
        }
        em.persist(question);
        em.flush();
        option.setQuestion(question);
        optionRepository.saveAndFlush(option);
        Long questionId = question.getId();
        // Get all the optionList where question equals to questionId
        defaultOptionShouldBeFound("questionId.equals=" + questionId);

        // Get all the optionList where question equals to (questionId + 1)
        defaultOptionShouldNotBeFound("questionId.equals=" + (questionId + 1));
    }

    private void defaultOptionFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultOptionShouldBeFound(shouldBeFound);
        defaultOptionShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultOptionShouldBeFound(String filter) throws Exception {
        restOptionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(option.getId().intValue())))
            .andExpect(jsonPath("$.[*].text").value(hasItem(DEFAULT_TEXT)))
            .andExpect(jsonPath("$.[*].isCorrect").value(hasItem(DEFAULT_IS_CORRECT)));

        // Check, that the count call also returns 1
        restOptionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultOptionShouldNotBeFound(String filter) throws Exception {
        restOptionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restOptionMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingOption() throws Exception {
        // Get the option
        restOptionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOption() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the option
        Option updatedOption = optionRepository.findById(option.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedOption are not directly saved in db
        em.detach(updatedOption);
        updatedOption.text(UPDATED_TEXT).isCorrect(UPDATED_IS_CORRECT);

        restOptionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedOption.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedOption))
            )
            .andExpect(status().isOk());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedOptionToMatchAllProperties(updatedOption);
    }

    @Test
    @Transactional
    void putNonExistingOption() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        option.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOptionMockMvc
            .perform(put(ENTITY_API_URL_ID, option.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(option)))
            .andExpect(status().isBadRequest());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchOption() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        option.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOptionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(option))
            )
            .andExpect(status().isBadRequest());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOption() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        option.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOptionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(option)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateOptionWithPatch() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the option using partial update
        Option partialUpdatedOption = new Option();
        partialUpdatedOption.setId(option.getId());

        restOptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOption.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOption))
            )
            .andExpect(status().isOk());

        // Validate the Option in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOptionUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedOption, option), getPersistedOption(option));
    }

    @Test
    @Transactional
    void fullUpdateOptionWithPatch() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the option using partial update
        Option partialUpdatedOption = new Option();
        partialUpdatedOption.setId(option.getId());

        partialUpdatedOption.text(UPDATED_TEXT).isCorrect(UPDATED_IS_CORRECT);

        restOptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOption.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOption))
            )
            .andExpect(status().isOk());

        // Validate the Option in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOptionUpdatableFieldsEquals(partialUpdatedOption, getPersistedOption(partialUpdatedOption));
    }

    @Test
    @Transactional
    void patchNonExistingOption() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        option.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, option.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(option))
            )
            .andExpect(status().isBadRequest());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOption() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        option.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(option))
            )
            .andExpect(status().isBadRequest());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOption() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        option.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOptionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(option)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Option in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteOption() throws Exception {
        // Initialize the database
        insertedOption = optionRepository.saveAndFlush(option);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the option
        restOptionMockMvc
            .perform(delete(ENTITY_API_URL_ID, option.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return optionRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Option getPersistedOption(Option option) {
        return optionRepository.findById(option.getId()).orElseThrow();
    }

    protected void assertPersistedOptionToMatchAllProperties(Option expectedOption) {
        assertOptionAllPropertiesEquals(expectedOption, getPersistedOption(expectedOption));
    }

    protected void assertPersistedOptionToMatchUpdatableProperties(Option expectedOption) {
        assertOptionAllUpdatablePropertiesEquals(expectedOption, getPersistedOption(expectedOption));
    }
}
