package com.example.projectmanagement.web.rest;

import static com.example.projectmanagement.domain.ReportAsserts.*;
import static com.example.projectmanagement.web.rest.TestUtil.createUpdateProxyForBean;
import static com.example.projectmanagement.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.projectmanagement.IntegrationTest;
import com.example.projectmanagement.domain.Project;
import com.example.projectmanagement.domain.Report;
import com.example.projectmanagement.repository.ReportRepository;
import com.example.projectmanagement.service.ReportService;
import com.example.projectmanagement.service.dto.ReportDTO;
import com.example.projectmanagement.service.mapper.ReportMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link ReportResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ReportResourceIT {

    private static final String DEFAULT_PUBLIC_ID = "AAAAAAAAAA";
    private static final String UPDATED_PUBLIC_ID = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_TOTAL_ESTIMATED_HOURS = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_ESTIMATED_HOURS = new BigDecimal(1);
    private static final BigDecimal SMALLER_TOTAL_ESTIMATED_HOURS = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_TOTAL_WORKED_HOURS = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_WORKED_HOURS = new BigDecimal(1);
    private static final BigDecimal SMALLER_TOTAL_WORKED_HOURS = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_REMAINING_BUDGET = new BigDecimal(1);
    private static final BigDecimal UPDATED_REMAINING_BUDGET = new BigDecimal(2);
    private static final BigDecimal SMALLER_REMAINING_BUDGET = new BigDecimal(1 - 1);

    private static final Boolean DEFAULT_OVER_BUDGET = false;
    private static final Boolean UPDATED_OVER_BUDGET = true;

    private static final String ENTITY_API_URL = "/api/reports";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ReportRepository reportRepository;

    @Mock
    private ReportRepository reportRepositoryMock;

    @Autowired
    private ReportMapper reportMapper;

    @Mock
    private ReportService reportServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restReportMockMvc;

    private Report report;

    private Report insertedReport;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Report createEntity(EntityManager em) {
        Report report = new Report()
            .publicId(DEFAULT_PUBLIC_ID)
            .totalEstimatedHours(DEFAULT_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(DEFAULT_TOTAL_WORKED_HOURS)
            .remainingBudget(DEFAULT_REMAINING_BUDGET)
            .overBudget(DEFAULT_OVER_BUDGET);
        // Add required entity
        Project project;
        if (TestUtil.findAll(em, Project.class).isEmpty()) {
            project = ProjectResourceIT.createEntity(em);
            em.persist(project);
            em.flush();
        } else {
            project = TestUtil.findAll(em, Project.class).get(0);
        }
        report.setProject(project);
        return report;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Report createUpdatedEntity(EntityManager em) {
        Report updatedReport = new Report()
            .publicId(UPDATED_PUBLIC_ID)
            .totalEstimatedHours(UPDATED_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(UPDATED_TOTAL_WORKED_HOURS)
            .remainingBudget(UPDATED_REMAINING_BUDGET)
            .overBudget(UPDATED_OVER_BUDGET);
        // Add required entity
        Project project;
        if (TestUtil.findAll(em, Project.class).isEmpty()) {
            project = ProjectResourceIT.createUpdatedEntity(em);
            em.persist(project);
            em.flush();
        } else {
            project = TestUtil.findAll(em, Project.class).get(0);
        }
        updatedReport.setProject(project);
        return updatedReport;
    }

    @BeforeEach
    void initTest() {
        report = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedReport != null) {
            reportRepository.delete(insertedReport);
            insertedReport = null;
        }
    }

    @Test
    @Transactional
    void createReport() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Report
        ReportDTO reportDTO = reportMapper.toDto(report);
        var returnedReportDTO = om.readValue(
            restReportMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ReportDTO.class
        );

        // Validate the Report in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedReport = reportMapper.toEntity(returnedReportDTO);
        assertReportUpdatableFieldsEquals(returnedReport, getPersistedReport(returnedReport));

        insertedReport = returnedReport;
    }

    @Test
    @Transactional
    void createReportWithExistingId() throws Exception {
        // Create the Report with an existing ID
        report.setId(1L);
        ReportDTO reportDTO = reportMapper.toDto(report);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restReportMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPublicIdIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        report.setPublicId(null);

        // Create the Report, which fails.
        ReportDTO reportDTO = reportMapper.toDto(report);

        restReportMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTotalEstimatedHoursIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        report.setTotalEstimatedHours(null);

        // Create the Report, which fails.
        ReportDTO reportDTO = reportMapper.toDto(report);

        restReportMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTotalWorkedHoursIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        report.setTotalWorkedHours(null);

        // Create the Report, which fails.
        ReportDTO reportDTO = reportMapper.toDto(report);

        restReportMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkRemainingBudgetIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        report.setRemainingBudget(null);

        // Create the Report, which fails.
        ReportDTO reportDTO = reportMapper.toDto(report);

        restReportMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkOverBudgetIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        report.setOverBudget(null);

        // Create the Report, which fails.
        ReportDTO reportDTO = reportMapper.toDto(report);

        restReportMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllReports() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList
        restReportMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(report.getId().intValue())))
            .andExpect(jsonPath("$.[*].publicId").value(hasItem(DEFAULT_PUBLIC_ID)))
            .andExpect(jsonPath("$.[*].totalEstimatedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_ESTIMATED_HOURS))))
            .andExpect(jsonPath("$.[*].totalWorkedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_WORKED_HOURS))))
            .andExpect(jsonPath("$.[*].remainingBudget").value(hasItem(sameNumber(DEFAULT_REMAINING_BUDGET))))
            .andExpect(jsonPath("$.[*].overBudget").value(hasItem(DEFAULT_OVER_BUDGET)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReportsWithEagerRelationshipsIsEnabled() throws Exception {
        when(reportServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReportMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(reportServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllReportsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(reportServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restReportMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(reportRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getReport() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get the report
        restReportMockMvc
            .perform(get(ENTITY_API_URL_ID, report.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(report.getId().intValue()))
            .andExpect(jsonPath("$.publicId").value(DEFAULT_PUBLIC_ID))
            .andExpect(jsonPath("$.totalEstimatedHours").value(sameNumber(DEFAULT_TOTAL_ESTIMATED_HOURS)))
            .andExpect(jsonPath("$.totalWorkedHours").value(sameNumber(DEFAULT_TOTAL_WORKED_HOURS)))
            .andExpect(jsonPath("$.remainingBudget").value(sameNumber(DEFAULT_REMAINING_BUDGET)))
            .andExpect(jsonPath("$.overBudget").value(DEFAULT_OVER_BUDGET));
    }

    @Test
    @Transactional
    void getReportsByIdFiltering() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        Long id = report.getId();

        defaultReportFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultReportFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultReportFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllReportsByPublicIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where publicId equals to
        defaultReportFiltering("publicId.equals=" + DEFAULT_PUBLIC_ID, "publicId.equals=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllReportsByPublicIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where publicId in
        defaultReportFiltering("publicId.in=" + DEFAULT_PUBLIC_ID + "," + UPDATED_PUBLIC_ID, "publicId.in=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllReportsByPublicIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where publicId is not null
        defaultReportFiltering("publicId.specified=true", "publicId.specified=false");
    }

    @Test
    @Transactional
    void getAllReportsByPublicIdContainsSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where publicId contains
        defaultReportFiltering("publicId.contains=" + DEFAULT_PUBLIC_ID, "publicId.contains=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllReportsByPublicIdNotContainsSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where publicId does not contain
        defaultReportFiltering("publicId.doesNotContain=" + UPDATED_PUBLIC_ID, "publicId.doesNotContain=" + DEFAULT_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllReportsByTotalEstimatedHoursIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalEstimatedHours equals to
        defaultReportFiltering(
            "totalEstimatedHours.equals=" + DEFAULT_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.equals=" + UPDATED_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalEstimatedHoursIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalEstimatedHours in
        defaultReportFiltering(
            "totalEstimatedHours.in=" + DEFAULT_TOTAL_ESTIMATED_HOURS + "," + UPDATED_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.in=" + UPDATED_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalEstimatedHoursIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalEstimatedHours is not null
        defaultReportFiltering("totalEstimatedHours.specified=true", "totalEstimatedHours.specified=false");
    }

    @Test
    @Transactional
    void getAllReportsByTotalEstimatedHoursIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalEstimatedHours is greater than or equal to
        defaultReportFiltering(
            "totalEstimatedHours.greaterThanOrEqual=" + DEFAULT_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.greaterThanOrEqual=" + UPDATED_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalEstimatedHoursIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalEstimatedHours is less than or equal to
        defaultReportFiltering(
            "totalEstimatedHours.lessThanOrEqual=" + DEFAULT_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.lessThanOrEqual=" + SMALLER_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalEstimatedHoursIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalEstimatedHours is less than
        defaultReportFiltering(
            "totalEstimatedHours.lessThan=" + UPDATED_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.lessThan=" + DEFAULT_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalEstimatedHoursIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalEstimatedHours is greater than
        defaultReportFiltering(
            "totalEstimatedHours.greaterThan=" + SMALLER_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.greaterThan=" + DEFAULT_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalWorkedHoursIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalWorkedHours equals to
        defaultReportFiltering(
            "totalWorkedHours.equals=" + DEFAULT_TOTAL_WORKED_HOURS,
            "totalWorkedHours.equals=" + UPDATED_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalWorkedHoursIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalWorkedHours in
        defaultReportFiltering(
            "totalWorkedHours.in=" + DEFAULT_TOTAL_WORKED_HOURS + "," + UPDATED_TOTAL_WORKED_HOURS,
            "totalWorkedHours.in=" + UPDATED_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalWorkedHoursIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalWorkedHours is not null
        defaultReportFiltering("totalWorkedHours.specified=true", "totalWorkedHours.specified=false");
    }

    @Test
    @Transactional
    void getAllReportsByTotalWorkedHoursIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalWorkedHours is greater than or equal to
        defaultReportFiltering(
            "totalWorkedHours.greaterThanOrEqual=" + DEFAULT_TOTAL_WORKED_HOURS,
            "totalWorkedHours.greaterThanOrEqual=" + UPDATED_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalWorkedHoursIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalWorkedHours is less than or equal to
        defaultReportFiltering(
            "totalWorkedHours.lessThanOrEqual=" + DEFAULT_TOTAL_WORKED_HOURS,
            "totalWorkedHours.lessThanOrEqual=" + SMALLER_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalWorkedHoursIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalWorkedHours is less than
        defaultReportFiltering(
            "totalWorkedHours.lessThan=" + UPDATED_TOTAL_WORKED_HOURS,
            "totalWorkedHours.lessThan=" + DEFAULT_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByTotalWorkedHoursIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where totalWorkedHours is greater than
        defaultReportFiltering(
            "totalWorkedHours.greaterThan=" + SMALLER_TOTAL_WORKED_HOURS,
            "totalWorkedHours.greaterThan=" + DEFAULT_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllReportsByRemainingBudgetIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where remainingBudget equals to
        defaultReportFiltering("remainingBudget.equals=" + DEFAULT_REMAINING_BUDGET, "remainingBudget.equals=" + UPDATED_REMAINING_BUDGET);
    }

    @Test
    @Transactional
    void getAllReportsByRemainingBudgetIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where remainingBudget in
        defaultReportFiltering(
            "remainingBudget.in=" + DEFAULT_REMAINING_BUDGET + "," + UPDATED_REMAINING_BUDGET,
            "remainingBudget.in=" + UPDATED_REMAINING_BUDGET
        );
    }

    @Test
    @Transactional
    void getAllReportsByRemainingBudgetIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where remainingBudget is not null
        defaultReportFiltering("remainingBudget.specified=true", "remainingBudget.specified=false");
    }

    @Test
    @Transactional
    void getAllReportsByRemainingBudgetIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where remainingBudget is greater than or equal to
        defaultReportFiltering(
            "remainingBudget.greaterThanOrEqual=" + DEFAULT_REMAINING_BUDGET,
            "remainingBudget.greaterThanOrEqual=" + UPDATED_REMAINING_BUDGET
        );
    }

    @Test
    @Transactional
    void getAllReportsByRemainingBudgetIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where remainingBudget is less than or equal to
        defaultReportFiltering(
            "remainingBudget.lessThanOrEqual=" + DEFAULT_REMAINING_BUDGET,
            "remainingBudget.lessThanOrEqual=" + SMALLER_REMAINING_BUDGET
        );
    }

    @Test
    @Transactional
    void getAllReportsByRemainingBudgetIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where remainingBudget is less than
        defaultReportFiltering(
            "remainingBudget.lessThan=" + UPDATED_REMAINING_BUDGET,
            "remainingBudget.lessThan=" + DEFAULT_REMAINING_BUDGET
        );
    }

    @Test
    @Transactional
    void getAllReportsByRemainingBudgetIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where remainingBudget is greater than
        defaultReportFiltering(
            "remainingBudget.greaterThan=" + SMALLER_REMAINING_BUDGET,
            "remainingBudget.greaterThan=" + DEFAULT_REMAINING_BUDGET
        );
    }

    @Test
    @Transactional
    void getAllReportsByOverBudgetIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where overBudget equals to
        defaultReportFiltering("overBudget.equals=" + DEFAULT_OVER_BUDGET, "overBudget.equals=" + UPDATED_OVER_BUDGET);
    }

    @Test
    @Transactional
    void getAllReportsByOverBudgetIsInShouldWork() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where overBudget in
        defaultReportFiltering("overBudget.in=" + DEFAULT_OVER_BUDGET + "," + UPDATED_OVER_BUDGET, "overBudget.in=" + UPDATED_OVER_BUDGET);
    }

    @Test
    @Transactional
    void getAllReportsByOverBudgetIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        // Get all the reportList where overBudget is not null
        defaultReportFiltering("overBudget.specified=true", "overBudget.specified=false");
    }

    @Test
    @Transactional
    void getAllReportsByProjectIsEqualToSomething() throws Exception {
        // Get already existing entity
        Project project = report.getProject();
        reportRepository.saveAndFlush(report);
        Long projectId = project.getId();
        // Get all the reportList where project equals to projectId
        defaultReportShouldBeFound("projectId.equals=" + projectId);

        // Get all the reportList where project equals to (projectId + 1)
        defaultReportShouldNotBeFound("projectId.equals=" + (projectId + 1));
    }

    private void defaultReportFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultReportShouldBeFound(shouldBeFound);
        defaultReportShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultReportShouldBeFound(String filter) throws Exception {
        restReportMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(report.getId().intValue())))
            .andExpect(jsonPath("$.[*].publicId").value(hasItem(DEFAULT_PUBLIC_ID)))
            .andExpect(jsonPath("$.[*].totalEstimatedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_ESTIMATED_HOURS))))
            .andExpect(jsonPath("$.[*].totalWorkedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_WORKED_HOURS))))
            .andExpect(jsonPath("$.[*].remainingBudget").value(hasItem(sameNumber(DEFAULT_REMAINING_BUDGET))))
            .andExpect(jsonPath("$.[*].overBudget").value(hasItem(DEFAULT_OVER_BUDGET)));

        // Check, that the count call also returns 1
        restReportMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultReportShouldNotBeFound(String filter) throws Exception {
        restReportMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restReportMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingReport() throws Exception {
        // Get the report
        restReportMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingReport() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the report
        Report updatedReport = reportRepository.findById(report.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedReport are not directly saved in db
        em.detach(updatedReport);
        updatedReport
            .publicId(UPDATED_PUBLIC_ID)
            .totalEstimatedHours(UPDATED_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(UPDATED_TOTAL_WORKED_HOURS)
            .remainingBudget(UPDATED_REMAINING_BUDGET)
            .overBudget(UPDATED_OVER_BUDGET);
        ReportDTO reportDTO = reportMapper.toDto(updatedReport);

        restReportMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reportDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO))
            )
            .andExpect(status().isOk());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedReportToMatchAllProperties(updatedReport);
    }

    @Test
    @Transactional
    void putNonExistingReport() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        report.setId(longCount.incrementAndGet());

        // Create the Report
        ReportDTO reportDTO = reportMapper.toDto(report);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReportMockMvc
            .perform(
                put(ENTITY_API_URL_ID, reportDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchReport() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        report.setId(longCount.incrementAndGet());

        // Create the Report
        ReportDTO reportDTO = reportMapper.toDto(report);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(reportDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamReport() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        report.setId(longCount.incrementAndGet());

        // Create the Report
        ReportDTO reportDTO = reportMapper.toDto(report);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateReportWithPatch() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the report using partial update
        Report partialUpdatedReport = new Report();
        partialUpdatedReport.setId(report.getId());

        partialUpdatedReport
            .publicId(UPDATED_PUBLIC_ID)
            .totalEstimatedHours(UPDATED_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(UPDATED_TOTAL_WORKED_HOURS);

        restReportMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReport.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReport))
            )
            .andExpect(status().isOk());

        // Validate the Report in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReportUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedReport, report), getPersistedReport(report));
    }

    @Test
    @Transactional
    void fullUpdateReportWithPatch() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the report using partial update
        Report partialUpdatedReport = new Report();
        partialUpdatedReport.setId(report.getId());

        partialUpdatedReport
            .publicId(UPDATED_PUBLIC_ID)
            .totalEstimatedHours(UPDATED_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(UPDATED_TOTAL_WORKED_HOURS)
            .remainingBudget(UPDATED_REMAINING_BUDGET)
            .overBudget(UPDATED_OVER_BUDGET);

        restReportMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedReport.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedReport))
            )
            .andExpect(status().isOk());

        // Validate the Report in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertReportUpdatableFieldsEquals(partialUpdatedReport, getPersistedReport(partialUpdatedReport));
    }

    @Test
    @Transactional
    void patchNonExistingReport() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        report.setId(longCount.incrementAndGet());

        // Create the Report
        ReportDTO reportDTO = reportMapper.toDto(report);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restReportMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, reportDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reportDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchReport() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        report.setId(longCount.incrementAndGet());

        // Create the Report
        ReportDTO reportDTO = reportMapper.toDto(report);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(reportDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamReport() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        report.setId(longCount.incrementAndGet());

        // Create the Report
        ReportDTO reportDTO = reportMapper.toDto(report);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restReportMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(reportDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Report in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteReport() throws Exception {
        // Initialize the database
        insertedReport = reportRepository.saveAndFlush(report);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the report
        restReportMockMvc
            .perform(delete(ENTITY_API_URL_ID, report.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return reportRepository.count();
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

    protected Report getPersistedReport(Report report) {
        return reportRepository.findById(report.getId()).orElseThrow();
    }

    protected void assertPersistedReportToMatchAllProperties(Report expectedReport) {
        assertReportAllPropertiesEquals(expectedReport, getPersistedReport(expectedReport));
    }

    protected void assertPersistedReportToMatchUpdatableProperties(Report expectedReport) {
        assertReportAllUpdatablePropertiesEquals(expectedReport, getPersistedReport(expectedReport));
    }
}
