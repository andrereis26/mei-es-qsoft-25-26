package com.example.projectmanagement.web.rest;

import static com.example.projectmanagement.domain.WorkLogAsserts.*;
import static com.example.projectmanagement.web.rest.TestUtil.createUpdateProxyForBean;
import static com.example.projectmanagement.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.projectmanagement.IntegrationTest;
import com.example.projectmanagement.domain.Task;
import com.example.projectmanagement.domain.User;
import com.example.projectmanagement.domain.WorkLog;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.repository.WorkLogRepository;
import com.example.projectmanagement.service.WorkLogService;
import com.example.projectmanagement.service.dto.WorkLogDTO;
import com.example.projectmanagement.service.mapper.WorkLogMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link WorkLogResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class WorkLogResourceIT {

    private static final String DEFAULT_PUBLIC_ID = "AAAAAAAAAA";
    private static final String UPDATED_PUBLIC_ID = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE = LocalDate.ofEpochDay(-1L);

    private static final BigDecimal DEFAULT_HOURS_WORKED = new BigDecimal(0);
    private static final BigDecimal UPDATED_HOURS_WORKED = new BigDecimal(1);
    private static final BigDecimal SMALLER_HOURS_WORKED = new BigDecimal(0 - 1);

    private static final String ENTITY_API_URL = "/api/work-logs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private WorkLogRepository workLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private WorkLogRepository workLogRepositoryMock;

    @Autowired
    private WorkLogMapper workLogMapper;

    @Mock
    private WorkLogService workLogServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restWorkLogMockMvc;

    private WorkLog workLog;

    private WorkLog insertedWorkLog;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WorkLog createEntity(EntityManager em) {
        WorkLog workLog = new WorkLog().publicId(DEFAULT_PUBLIC_ID).date(DEFAULT_DATE).hoursWorked(DEFAULT_HOURS_WORKED);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        workLog.setEmployee(user);
        // Add required entity
        Task task;
        if (TestUtil.findAll(em, Task.class).isEmpty()) {
            task = TaskResourceIT.createEntity(em);
            em.persist(task);
            em.flush();
        } else {
            task = TestUtil.findAll(em, Task.class).get(0);
        }
        workLog.setTask(task);
        return workLog;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static WorkLog createUpdatedEntity(EntityManager em) {
        WorkLog updatedWorkLog = new WorkLog().publicId(UPDATED_PUBLIC_ID).date(UPDATED_DATE).hoursWorked(UPDATED_HOURS_WORKED);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedWorkLog.setEmployee(user);
        // Add required entity
        Task task;
        if (TestUtil.findAll(em, Task.class).isEmpty()) {
            task = TaskResourceIT.createUpdatedEntity(em);
            em.persist(task);
            em.flush();
        } else {
            task = TestUtil.findAll(em, Task.class).get(0);
        }
        updatedWorkLog.setTask(task);
        return updatedWorkLog;
    }

    @BeforeEach
    void initTest() {
        workLog = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedWorkLog != null) {
            workLogRepository.delete(insertedWorkLog);
            insertedWorkLog = null;
        }
    }

    @Test
    @Transactional
    void createWorkLog() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the WorkLog
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);
        var returnedWorkLogDTO = om.readValue(
            restWorkLogMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            WorkLogDTO.class
        );

        // Validate the WorkLog in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedWorkLog = workLogMapper.toEntity(returnedWorkLogDTO);
        assertWorkLogUpdatableFieldsEquals(returnedWorkLog, getPersistedWorkLog(returnedWorkLog));

        insertedWorkLog = returnedWorkLog;
    }

    @Test
    @Transactional
    void createWorkLogWithExistingId() throws Exception {
        // Create the WorkLog with an existing ID
        workLog.setId(1L);
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restWorkLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO)))
            .andExpect(status().isBadRequest());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPublicIdIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        workLog.setPublicId(null);

        // Create the WorkLog, which fails.
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        restWorkLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        workLog.setDate(null);

        // Create the WorkLog, which fails.
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        restWorkLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkHoursWorkedIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        workLog.setHoursWorked(null);

        // Create the WorkLog, which fails.
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        restWorkLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllWorkLogs() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList
        restWorkLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(workLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].publicId").value(hasItem(DEFAULT_PUBLIC_ID)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].hoursWorked").value(hasItem(sameNumber(DEFAULT_HOURS_WORKED))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllWorkLogsWithEagerRelationshipsIsEnabled() throws Exception {
        when(workLogServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restWorkLogMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(workLogServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllWorkLogsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(workLogServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restWorkLogMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(workLogRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getWorkLog() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get the workLog
        restWorkLogMockMvc
            .perform(get(ENTITY_API_URL_ID, workLog.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(workLog.getId().intValue()))
            .andExpect(jsonPath("$.publicId").value(DEFAULT_PUBLIC_ID))
            .andExpect(jsonPath("$.date").value(DEFAULT_DATE.toString()))
            .andExpect(jsonPath("$.hoursWorked").value(sameNumber(DEFAULT_HOURS_WORKED)));
    }

    @Test
    @Transactional
    void getWorkLogsByIdFiltering() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        Long id = workLog.getId();

        defaultWorkLogFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultWorkLogFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultWorkLogFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllWorkLogsByPublicIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where publicId equals to
        defaultWorkLogFiltering("publicId.equals=" + DEFAULT_PUBLIC_ID, "publicId.equals=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllWorkLogsByPublicIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where publicId in
        defaultWorkLogFiltering("publicId.in=" + DEFAULT_PUBLIC_ID + "," + UPDATED_PUBLIC_ID, "publicId.in=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllWorkLogsByPublicIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where publicId is not null
        defaultWorkLogFiltering("publicId.specified=true", "publicId.specified=false");
    }

    @Test
    @Transactional
    void getAllWorkLogsByPublicIdContainsSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where publicId contains
        defaultWorkLogFiltering("publicId.contains=" + DEFAULT_PUBLIC_ID, "publicId.contains=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllWorkLogsByPublicIdNotContainsSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where publicId does not contain
        defaultWorkLogFiltering("publicId.doesNotContain=" + UPDATED_PUBLIC_ID, "publicId.doesNotContain=" + DEFAULT_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllWorkLogsByDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where date equals to
        defaultWorkLogFiltering("date.equals=" + DEFAULT_DATE, "date.equals=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllWorkLogsByDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where date in
        defaultWorkLogFiltering("date.in=" + DEFAULT_DATE + "," + UPDATED_DATE, "date.in=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllWorkLogsByDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where date is not null
        defaultWorkLogFiltering("date.specified=true", "date.specified=false");
    }

    @Test
    @Transactional
    void getAllWorkLogsByDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where date is greater than or equal to
        defaultWorkLogFiltering("date.greaterThanOrEqual=" + DEFAULT_DATE, "date.greaterThanOrEqual=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllWorkLogsByDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where date is less than or equal to
        defaultWorkLogFiltering("date.lessThanOrEqual=" + DEFAULT_DATE, "date.lessThanOrEqual=" + SMALLER_DATE);
    }

    @Test
    @Transactional
    void getAllWorkLogsByDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where date is less than
        defaultWorkLogFiltering("date.lessThan=" + UPDATED_DATE, "date.lessThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllWorkLogsByDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where date is greater than
        defaultWorkLogFiltering("date.greaterThan=" + SMALLER_DATE, "date.greaterThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllWorkLogsByHoursWorkedIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where hoursWorked equals to
        defaultWorkLogFiltering("hoursWorked.equals=" + DEFAULT_HOURS_WORKED, "hoursWorked.equals=" + UPDATED_HOURS_WORKED);
    }

    @Test
    @Transactional
    void getAllWorkLogsByHoursWorkedIsInShouldWork() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where hoursWorked in
        defaultWorkLogFiltering(
            "hoursWorked.in=" + DEFAULT_HOURS_WORKED + "," + UPDATED_HOURS_WORKED,
            "hoursWorked.in=" + UPDATED_HOURS_WORKED
        );
    }

    @Test
    @Transactional
    void getAllWorkLogsByHoursWorkedIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where hoursWorked is not null
        defaultWorkLogFiltering("hoursWorked.specified=true", "hoursWorked.specified=false");
    }

    @Test
    @Transactional
    void getAllWorkLogsByHoursWorkedIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where hoursWorked is greater than or equal to
        defaultWorkLogFiltering(
            "hoursWorked.greaterThanOrEqual=" + DEFAULT_HOURS_WORKED,
            "hoursWorked.greaterThanOrEqual=" + UPDATED_HOURS_WORKED
        );
    }

    @Test
    @Transactional
    void getAllWorkLogsByHoursWorkedIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where hoursWorked is less than or equal to
        defaultWorkLogFiltering(
            "hoursWorked.lessThanOrEqual=" + DEFAULT_HOURS_WORKED,
            "hoursWorked.lessThanOrEqual=" + SMALLER_HOURS_WORKED
        );
    }

    @Test
    @Transactional
    void getAllWorkLogsByHoursWorkedIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where hoursWorked is less than
        defaultWorkLogFiltering("hoursWorked.lessThan=" + UPDATED_HOURS_WORKED, "hoursWorked.lessThan=" + DEFAULT_HOURS_WORKED);
    }

    @Test
    @Transactional
    void getAllWorkLogsByHoursWorkedIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        // Get all the workLogList where hoursWorked is greater than
        defaultWorkLogFiltering("hoursWorked.greaterThan=" + SMALLER_HOURS_WORKED, "hoursWorked.greaterThan=" + DEFAULT_HOURS_WORKED);
    }

    @Test
    @Transactional
    void getAllWorkLogsByEmployeeIsEqualToSomething() throws Exception {
        User employee;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            workLogRepository.saveAndFlush(workLog);
            employee = UserResourceIT.createEntity();
        } else {
            employee = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(employee);
        em.flush();
        workLog.setEmployee(employee);
        workLogRepository.saveAndFlush(workLog);
        Long employeeId = employee.getId();
        // Get all the workLogList where employee equals to employeeId
        defaultWorkLogShouldBeFound("employeeId.equals=" + employeeId);

        // Get all the workLogList where employee equals to (employeeId + 1)
        defaultWorkLogShouldNotBeFound("employeeId.equals=" + (employeeId + 1));
    }

    @Test
    @Transactional
    void getAllWorkLogsByTaskIsEqualToSomething() throws Exception {
        Task task;
        if (TestUtil.findAll(em, Task.class).isEmpty()) {
            workLogRepository.saveAndFlush(workLog);
            task = TaskResourceIT.createEntity(em);
        } else {
            task = TestUtil.findAll(em, Task.class).get(0);
        }
        em.persist(task);
        em.flush();
        workLog.setTask(task);
        workLogRepository.saveAndFlush(workLog);
        Long taskId = task.getId();
        // Get all the workLogList where task equals to taskId
        defaultWorkLogShouldBeFound("taskId.equals=" + taskId);

        // Get all the workLogList where task equals to (taskId + 1)
        defaultWorkLogShouldNotBeFound("taskId.equals=" + (taskId + 1));
    }

    private void defaultWorkLogFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultWorkLogShouldBeFound(shouldBeFound);
        defaultWorkLogShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultWorkLogShouldBeFound(String filter) throws Exception {
        restWorkLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(workLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].publicId").value(hasItem(DEFAULT_PUBLIC_ID)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].hoursWorked").value(hasItem(sameNumber(DEFAULT_HOURS_WORKED))));

        // Check, that the count call also returns 1
        restWorkLogMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultWorkLogShouldNotBeFound(String filter) throws Exception {
        restWorkLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restWorkLogMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingWorkLog() throws Exception {
        // Get the workLog
        restWorkLogMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingWorkLog() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the workLog
        WorkLog updatedWorkLog = workLogRepository.findById(workLog.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedWorkLog are not directly saved in db
        em.detach(updatedWorkLog);
        updatedWorkLog.publicId(UPDATED_PUBLIC_ID).date(UPDATED_DATE).hoursWorked(UPDATED_HOURS_WORKED);
        WorkLogDTO workLogDTO = workLogMapper.toDto(updatedWorkLog);

        restWorkLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, workLogDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO))
            )
            .andExpect(status().isOk());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedWorkLogToMatchAllProperties(updatedWorkLog);
    }

    @Test
    @Transactional
    void putNonExistingWorkLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        workLog.setId(longCount.incrementAndGet());

        // Create the WorkLog
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWorkLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, workLogDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchWorkLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        workLog.setId(longCount.incrementAndGet());

        // Create the WorkLog
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWorkLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(workLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamWorkLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        workLog.setId(longCount.incrementAndGet());

        // Create the WorkLog
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWorkLogMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(workLogDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateWorkLogWithPatch() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the workLog using partial update
        WorkLog partialUpdatedWorkLog = new WorkLog();
        partialUpdatedWorkLog.setId(workLog.getId());

        partialUpdatedWorkLog.date(UPDATED_DATE).hoursWorked(UPDATED_HOURS_WORKED);

        restWorkLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWorkLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWorkLog))
            )
            .andExpect(status().isOk());

        // Validate the WorkLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWorkLogUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedWorkLog, workLog), getPersistedWorkLog(workLog));
    }

    @Test
    @Transactional
    void fullUpdateWorkLogWithPatch() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the workLog using partial update
        WorkLog partialUpdatedWorkLog = new WorkLog();
        partialUpdatedWorkLog.setId(workLog.getId());

        partialUpdatedWorkLog.publicId(UPDATED_PUBLIC_ID).date(UPDATED_DATE).hoursWorked(UPDATED_HOURS_WORKED);

        restWorkLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedWorkLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedWorkLog))
            )
            .andExpect(status().isOk());

        // Validate the WorkLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertWorkLogUpdatableFieldsEquals(partialUpdatedWorkLog, getPersistedWorkLog(partialUpdatedWorkLog));
    }

    @Test
    @Transactional
    void patchNonExistingWorkLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        workLog.setId(longCount.incrementAndGet());

        // Create the WorkLog
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restWorkLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, workLogDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(workLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchWorkLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        workLog.setId(longCount.incrementAndGet());

        // Create the WorkLog
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWorkLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(workLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamWorkLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        workLog.setId(longCount.incrementAndGet());

        // Create the WorkLog
        WorkLogDTO workLogDTO = workLogMapper.toDto(workLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restWorkLogMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(workLogDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the WorkLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteWorkLog() throws Exception {
        // Initialize the database
        insertedWorkLog = workLogRepository.saveAndFlush(workLog);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the workLog
        restWorkLogMockMvc
            .perform(delete(ENTITY_API_URL_ID, workLog.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return workLogRepository.count();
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

    protected WorkLog getPersistedWorkLog(WorkLog workLog) {
        return workLogRepository.findById(workLog.getId()).orElseThrow();
    }

    protected void assertPersistedWorkLogToMatchAllProperties(WorkLog expectedWorkLog) {
        assertWorkLogAllPropertiesEquals(expectedWorkLog, getPersistedWorkLog(expectedWorkLog));
    }

    protected void assertPersistedWorkLogToMatchUpdatableProperties(WorkLog expectedWorkLog) {
        assertWorkLogAllUpdatablePropertiesEquals(expectedWorkLog, getPersistedWorkLog(expectedWorkLog));
    }
}
