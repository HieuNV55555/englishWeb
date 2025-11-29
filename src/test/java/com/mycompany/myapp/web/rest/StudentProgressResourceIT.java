package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.StudentProgressAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.StudentProgress;
import com.mycompany.myapp.repository.StudentProgressRepository;
import com.mycompany.myapp.repository.UserRepository;
import com.mycompany.myapp.service.StudentProgressService;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link StudentProgressResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class StudentProgressResourceIT {

    private static final Boolean DEFAULT_IS_COMPLETED = false;
    private static final Boolean UPDATED_IS_COMPLETED = true;

    private static final Integer DEFAULT_SCORE = 1;
    private static final Integer UPDATED_SCORE = 2;

    private static final Instant DEFAULT_COMPLETED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_COMPLETED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/student-progresses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private StudentProgressRepository studentProgressRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private StudentProgressRepository studentProgressRepositoryMock;

    @Mock
    private StudentProgressService studentProgressServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restStudentProgressMockMvc;

    private StudentProgress studentProgress;

    private StudentProgress insertedStudentProgress;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StudentProgress createEntity() {
        return new StudentProgress().isCompleted(DEFAULT_IS_COMPLETED).score(DEFAULT_SCORE).completedAt(DEFAULT_COMPLETED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static StudentProgress createUpdatedEntity() {
        return new StudentProgress().isCompleted(UPDATED_IS_COMPLETED).score(UPDATED_SCORE).completedAt(UPDATED_COMPLETED_AT);
    }

    @BeforeEach
    void initTest() {
        studentProgress = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedStudentProgress != null) {
            studentProgressRepository.delete(insertedStudentProgress);
            insertedStudentProgress = null;
        }
    }

    @Test
    @Transactional
    void createStudentProgress() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the StudentProgress
        var returnedStudentProgress = om.readValue(
            restStudentProgressMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(studentProgress)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            StudentProgress.class
        );

        // Validate the StudentProgress in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertStudentProgressUpdatableFieldsEquals(returnedStudentProgress, getPersistedStudentProgress(returnedStudentProgress));

        insertedStudentProgress = returnedStudentProgress;
    }

    @Test
    @Transactional
    void createStudentProgressWithExistingId() throws Exception {
        // Create the StudentProgress with an existing ID
        studentProgress.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restStudentProgressMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(studentProgress)))
            .andExpect(status().isBadRequest());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllStudentProgresses() throws Exception {
        // Initialize the database
        insertedStudentProgress = studentProgressRepository.saveAndFlush(studentProgress);

        // Get all the studentProgressList
        restStudentProgressMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(studentProgress.getId().intValue())))
            .andExpect(jsonPath("$.[*].isCompleted").value(hasItem(DEFAULT_IS_COMPLETED)))
            .andExpect(jsonPath("$.[*].score").value(hasItem(DEFAULT_SCORE)))
            .andExpect(jsonPath("$.[*].completedAt").value(hasItem(DEFAULT_COMPLETED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllStudentProgressesWithEagerRelationshipsIsEnabled() throws Exception {
        when(studentProgressServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restStudentProgressMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(studentProgressServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllStudentProgressesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(studentProgressServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restStudentProgressMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(studentProgressRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getStudentProgress() throws Exception {
        // Initialize the database
        insertedStudentProgress = studentProgressRepository.saveAndFlush(studentProgress);

        // Get the studentProgress
        restStudentProgressMockMvc
            .perform(get(ENTITY_API_URL_ID, studentProgress.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(studentProgress.getId().intValue()))
            .andExpect(jsonPath("$.isCompleted").value(DEFAULT_IS_COMPLETED))
            .andExpect(jsonPath("$.score").value(DEFAULT_SCORE))
            .andExpect(jsonPath("$.completedAt").value(DEFAULT_COMPLETED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingStudentProgress() throws Exception {
        // Get the studentProgress
        restStudentProgressMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingStudentProgress() throws Exception {
        // Initialize the database
        insertedStudentProgress = studentProgressRepository.saveAndFlush(studentProgress);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the studentProgress
        StudentProgress updatedStudentProgress = studentProgressRepository.findById(studentProgress.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedStudentProgress are not directly saved in db
        em.detach(updatedStudentProgress);
        updatedStudentProgress.isCompleted(UPDATED_IS_COMPLETED).score(UPDATED_SCORE).completedAt(UPDATED_COMPLETED_AT);

        restStudentProgressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedStudentProgress.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedStudentProgress))
            )
            .andExpect(status().isOk());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedStudentProgressToMatchAllProperties(updatedStudentProgress);
    }

    @Test
    @Transactional
    void putNonExistingStudentProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studentProgress.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStudentProgressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, studentProgress.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(studentProgress))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchStudentProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studentProgress.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudentProgressMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(studentProgress))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamStudentProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studentProgress.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudentProgressMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(studentProgress)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateStudentProgressWithPatch() throws Exception {
        // Initialize the database
        insertedStudentProgress = studentProgressRepository.saveAndFlush(studentProgress);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the studentProgress using partial update
        StudentProgress partialUpdatedStudentProgress = new StudentProgress();
        partialUpdatedStudentProgress.setId(studentProgress.getId());

        partialUpdatedStudentProgress.isCompleted(UPDATED_IS_COMPLETED).completedAt(UPDATED_COMPLETED_AT);

        restStudentProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStudentProgress.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStudentProgress))
            )
            .andExpect(status().isOk());

        // Validate the StudentProgress in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStudentProgressUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedStudentProgress, studentProgress),
            getPersistedStudentProgress(studentProgress)
        );
    }

    @Test
    @Transactional
    void fullUpdateStudentProgressWithPatch() throws Exception {
        // Initialize the database
        insertedStudentProgress = studentProgressRepository.saveAndFlush(studentProgress);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the studentProgress using partial update
        StudentProgress partialUpdatedStudentProgress = new StudentProgress();
        partialUpdatedStudentProgress.setId(studentProgress.getId());

        partialUpdatedStudentProgress.isCompleted(UPDATED_IS_COMPLETED).score(UPDATED_SCORE).completedAt(UPDATED_COMPLETED_AT);

        restStudentProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedStudentProgress.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedStudentProgress))
            )
            .andExpect(status().isOk());

        // Validate the StudentProgress in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertStudentProgressUpdatableFieldsEquals(
            partialUpdatedStudentProgress,
            getPersistedStudentProgress(partialUpdatedStudentProgress)
        );
    }

    @Test
    @Transactional
    void patchNonExistingStudentProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studentProgress.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restStudentProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, studentProgress.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(studentProgress))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchStudentProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studentProgress.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudentProgressMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(studentProgress))
            )
            .andExpect(status().isBadRequest());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamStudentProgress() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        studentProgress.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restStudentProgressMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(studentProgress)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the StudentProgress in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteStudentProgress() throws Exception {
        // Initialize the database
        insertedStudentProgress = studentProgressRepository.saveAndFlush(studentProgress);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the studentProgress
        restStudentProgressMockMvc
            .perform(delete(ENTITY_API_URL_ID, studentProgress.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return studentProgressRepository.count();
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

    protected StudentProgress getPersistedStudentProgress(StudentProgress studentProgress) {
        return studentProgressRepository.findById(studentProgress.getId()).orElseThrow();
    }

    protected void assertPersistedStudentProgressToMatchAllProperties(StudentProgress expectedStudentProgress) {
        assertStudentProgressAllPropertiesEquals(expectedStudentProgress, getPersistedStudentProgress(expectedStudentProgress));
    }

    protected void assertPersistedStudentProgressToMatchUpdatableProperties(StudentProgress expectedStudentProgress) {
        assertStudentProgressAllUpdatablePropertiesEquals(expectedStudentProgress, getPersistedStudentProgress(expectedStudentProgress));
    }
}
