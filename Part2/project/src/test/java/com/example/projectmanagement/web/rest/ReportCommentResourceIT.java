package com.example.projectmanagement.web.rest;

import static com.example.projectmanagement.domain.ReportCommentAsserts.*;
import static com.example.projectmanagement.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.projectmanagement.IntegrationTest;
import com.example.projectmanagement.domain.ReportComment;
import com.example.projectmanagement.repository.ReportCommentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link ReportCommentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ReportCommentResourceIT {

    private static final Instant DEFAULT_TIMESTAMP = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_TIMESTAMP = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_TEXT = "AAAAAAAAAA";
    private static final String UPDATED_TEXT = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/report-comments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ReportCommentRepository reportCommentRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReportCommentMockMvc;

    private ReportComment reportComment;

    private ReportComment insertedReportComment;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReportComment createEntity() {
        return new ReportComment().timestamp(DEFAULT_TIMESTAMP).text(DEFAULT_TEXT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ReportComment createUpdatedEntity() {
        return new ReportComment().timestamp(UPDATED_TIMESTAMP).text(UPDATED_TEXT);
    }

    @BeforeEach
    void initTest() {
        reportComment = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedReportComment != null) {
            reportCommentRepository.delete(insertedReportComment);
            insertedReportComment = null;
        }
    }

    @Test
    @Transactional
    void createReportComment() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ReportComment
        var returnedReportComment = om.readValue(
            restReportCommentMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportComment)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ReportComment.class
        );

        // Validate the ReportComment in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertReportCommentUpdatableFieldsEquals(returnedReportComment, getPersistedReportComment(returnedReportComment));

        insertedReportComment = returnedReportComment;
    }

    @Test
    @Transactional
    void createReportCommentWithExistingId() throws Exception {
        // Create the ReportComment with an existing ID
        reportComment.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restReportCommentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportComment)))
            .andExpect(status().isBadRequest());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTimestampIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reportComment.setTimestamp(null);

        // Create the ReportComment, which fails.

        restReportCommentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportComment)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTextIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        reportComment.setText(null);

        // Create the ReportComment, which fails.

        restReportCommentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportComment)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllReportComments() throws Exception {
        // Initialize the database
        insertedReportComment = reportCommentRepository.saveAndFlush(reportComment);

        // Get all the reportCommentList
        restReportCommentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(reportComment.getId().intValue())))
            .andExpect(jsonPath("$.[*].timestamp").value(hasItem(DEFAULT_TIMESTAMP.toString())))
            .andExpect(jsonPath("$.[*].text").value(hasItem(DEFAULT_TEXT)));
    }

    @Test
    @Transactional
    void getReportComment() throws Exception {
        // Initialize the database
        insertedReportComment = reportCommentRepository.saveAndFlush(reportComment);

        // Get the reportComment
        restReportCommentMockMvc
            .perform(get(ENTITY_API_URL_ID, reportComment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(reportComment.getId().intValue()))
            .andExpect(jsonPath("$.timestamp").value(DEFAULT_TIMESTAMP.toString()))
            .andExpect(jsonPath("$.text").value(DEFAULT_TEXT));
    }

    @Test
    @Transactional
    void getNonExistingReportComment() throws Exception {
        // Get the reportComment
        restReportCommentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReportComment() throws Exception {
        // Initialize the database
        insertedReportComment = reportCommentRepository.saveAndFlush(reportComment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reportComment
        ReportComment updatedReportComment = reportCommentRepository.findById(reportComment.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedReportComment are not directly saved in db
        em.detach(updatedReportComment);
        updatedReportComment.timestamp(UPDATED_TIMESTAMP).text(UPDATED_TEXT);

        restReportCommentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedReportComment.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedReportComment))
            )
            .andExpect(status().isOk());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedReportCommentToMatchAllProperties(updatedReportComment);
    }

    @Test
    @Transactional
    void putNonExistingReportComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reportComment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReportCommentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reportComment.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reportComment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchReportComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reportComment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportCommentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reportComment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReportComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reportComment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportCommentMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportComment)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateReportCommentWithPatch() throws Exception {
        // Initialize the database
        insertedReportComment = reportCommentRepository.saveAndFlush(reportComment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reportComment using partial update
        ReportComment partialUpdatedReportComment = new ReportComment();
        partialUpdatedReportComment.setId(reportComment.getId());

        partialUpdatedReportComment.text(UPDATED_TEXT);

        restReportCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReportComment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReportComment))
            )
            .andExpect(status().isOk());

        // Validate the ReportComment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReportCommentUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedReportComment, reportComment),
            getPersistedReportComment(reportComment)
        );
    }

    @Test
    @Transactional
    void fullUpdateReportCommentWithPatch() throws Exception {
        // Initialize the database
        insertedReportComment = reportCommentRepository.saveAndFlush(reportComment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the reportComment using partial update
        ReportComment partialUpdatedReportComment = new ReportComment();
        partialUpdatedReportComment.setId(reportComment.getId());

        partialUpdatedReportComment.timestamp(UPDATED_TIMESTAMP).text(UPDATED_TEXT);

        restReportCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReportComment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReportComment))
            )
            .andExpect(status().isOk());

        // Validate the ReportComment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReportCommentUpdatableFieldsEquals(partialUpdatedReportComment, getPersistedReportComment(partialUpdatedReportComment));
    }

    @Test
    @Transactional
    void patchNonExistingReportComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reportComment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReportCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, reportComment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reportComment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReportComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reportComment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportCommentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reportComment))
            )
            .andExpect(status().isBadRequest());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReportComment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        reportComment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportCommentMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(reportComment)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ReportComment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteReportComment() throws Exception {
        // Initialize the database
        insertedReportComment = reportCommentRepository.saveAndFlush(reportComment);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the reportComment
        restReportCommentMockMvc
            .perform(delete(ENTITY_API_URL_ID, reportComment.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return reportCommentRepository.count();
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

    protected ReportComment getPersistedReportComment(ReportComment reportComment) {
        return reportCommentRepository.findById(reportComment.getId()).orElseThrow();
    }

    protected void assertPersistedReportCommentToMatchAllProperties(ReportComment expectedReportComment) {
        assertReportCommentAllPropertiesEquals(expectedReportComment, getPersistedReportComment(expectedReportComment));
    }

    protected void assertPersistedReportCommentToMatchUpdatableProperties(ReportComment expectedReportComment) {
        assertReportCommentAllUpdatablePropertiesEquals(expectedReportComment, getPersistedReportComment(expectedReportComment));
    }
}
