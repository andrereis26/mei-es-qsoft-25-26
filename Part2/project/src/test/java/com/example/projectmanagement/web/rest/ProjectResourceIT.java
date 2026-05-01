package com.example.projectmanagement.web.rest;

import static com.example.projectmanagement.domain.ProjectAsserts.*;
import static com.example.projectmanagement.web.rest.TestUtil.createUpdateProxyForBean;
import static com.example.projectmanagement.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.projectmanagement.IntegrationTest;
import com.example.projectmanagement.domain.Project;
import com.example.projectmanagement.domain.User;
import com.example.projectmanagement.repository.ProjectRepository;
import com.example.projectmanagement.repository.UserRepository;
import com.example.projectmanagement.service.ProjectService;
import com.example.projectmanagement.service.dto.ProjectDTO;
import com.example.projectmanagement.service.mapper.ProjectMapper;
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
 * Integration tests for the {@link ProjectResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ProjectResourceIT {

    private static final String DEFAULT_PUBLIC_ID = "AAAAAAAAAA";
    private static final String UPDATED_PUBLIC_ID = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DEADLINE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DEADLINE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DEADLINE = LocalDate.ofEpochDay(-1L);

    private static final BigDecimal DEFAULT_BUDGET = new BigDecimal(0);
    private static final BigDecimal UPDATED_BUDGET = new BigDecimal(1);
    private static final BigDecimal SMALLER_BUDGET = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_HOURLY_RATE = new BigDecimal(0);
    private static final BigDecimal UPDATED_HOURLY_RATE = new BigDecimal(1);
    private static final BigDecimal SMALLER_HOURLY_RATE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_TOTAL_ESTIMATED_HOURS = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_ESTIMATED_HOURS = new BigDecimal(1);
    private static final BigDecimal SMALLER_TOTAL_ESTIMATED_HOURS = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_TOTAL_WORKED_HOURS = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_WORKED_HOURS = new BigDecimal(1);
    private static final BigDecimal SMALLER_TOTAL_WORKED_HOURS = new BigDecimal(0 - 1);

    private static final String ENTITY_API_URL = "/api/projects";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ProjectRepository projectRepositoryMock;

    @Autowired
    private ProjectMapper projectMapper;

    @Mock
    private ProjectService projectServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProjectMockMvc;

    private Project project;

    private Project insertedProject;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Project createEntity(EntityManager em) {
        Project project = new Project()
            .publicId(DEFAULT_PUBLIC_ID)
            .name(DEFAULT_NAME)
            .deadline(DEFAULT_DEADLINE)
            .budget(DEFAULT_BUDGET)
            .hourlyRate(DEFAULT_HOURLY_RATE)
            .totalEstimatedHours(DEFAULT_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(DEFAULT_TOTAL_WORKED_HOURS);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        project.setManager(user);
        return project;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Project createUpdatedEntity(EntityManager em) {
        Project updatedProject = new Project()
            .publicId(UPDATED_PUBLIC_ID)
            .name(UPDATED_NAME)
            .deadline(UPDATED_DEADLINE)
            .budget(UPDATED_BUDGET)
            .hourlyRate(UPDATED_HOURLY_RATE)
            .totalEstimatedHours(UPDATED_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(UPDATED_TOTAL_WORKED_HOURS);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedProject.setManager(user);
        return updatedProject;
    }

    @BeforeEach
    void initTest() {
        project = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedProject != null) {
            projectRepository.delete(insertedProject);
            insertedProject = null;
        }
    }

    @Test
    @Transactional
    void createProject() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Project
        ProjectDTO projectDTO = projectMapper.toDto(project);
        var returnedProjectDTO = om.readValue(
            restProjectMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ProjectDTO.class
        );

        // Validate the Project in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedProject = projectMapper.toEntity(returnedProjectDTO);
        assertProjectUpdatableFieldsEquals(returnedProject, getPersistedProject(returnedProject));

        insertedProject = returnedProject;
    }

    @Test
    @Transactional
    void createProjectWithExistingId() throws Exception {
        // Create the Project with an existing ID
        project.setId(1L);
        ProjectDTO projectDTO = projectMapper.toDto(project);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPublicIdIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        project.setPublicId(null);

        // Create the Project, which fails.
        ProjectDTO projectDTO = projectMapper.toDto(project);

        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        project.setName(null);

        // Create the Project, which fails.
        ProjectDTO projectDTO = projectMapper.toDto(project);

        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDeadlineIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        project.setDeadline(null);

        // Create the Project, which fails.
        ProjectDTO projectDTO = projectMapper.toDto(project);

        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkBudgetIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        project.setBudget(null);

        // Create the Project, which fails.
        ProjectDTO projectDTO = projectMapper.toDto(project);

        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkHourlyRateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        project.setHourlyRate(null);

        // Create the Project, which fails.
        ProjectDTO projectDTO = projectMapper.toDto(project);

        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTotalEstimatedHoursIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        project.setTotalEstimatedHours(null);

        // Create the Project, which fails.
        ProjectDTO projectDTO = projectMapper.toDto(project);

        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTotalWorkedHoursIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        project.setTotalWorkedHours(null);

        // Create the Project, which fails.
        ProjectDTO projectDTO = projectMapper.toDto(project);

        restProjectMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllProjects() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList
        restProjectMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(project.getId().intValue())))
            .andExpect(jsonPath("$.[*].publicId").value(hasItem(DEFAULT_PUBLIC_ID)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].deadline").value(hasItem(DEFAULT_DEADLINE.toString())))
            .andExpect(jsonPath("$.[*].budget").value(hasItem(sameNumber(DEFAULT_BUDGET))))
            .andExpect(jsonPath("$.[*].hourlyRate").value(hasItem(sameNumber(DEFAULT_HOURLY_RATE))))
            .andExpect(jsonPath("$.[*].totalEstimatedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_ESTIMATED_HOURS))))
            .andExpect(jsonPath("$.[*].totalWorkedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_WORKED_HOURS))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProjectsWithEagerRelationshipsIsEnabled() throws Exception {
        when(projectServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restProjectMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(projectServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProjectsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(projectServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restProjectMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(projectRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getProject() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get the project
        restProjectMockMvc
            .perform(get(ENTITY_API_URL_ID, project.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(project.getId().intValue()))
            .andExpect(jsonPath("$.publicId").value(DEFAULT_PUBLIC_ID))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.deadline").value(DEFAULT_DEADLINE.toString()))
            .andExpect(jsonPath("$.budget").value(sameNumber(DEFAULT_BUDGET)))
            .andExpect(jsonPath("$.hourlyRate").value(sameNumber(DEFAULT_HOURLY_RATE)))
            .andExpect(jsonPath("$.totalEstimatedHours").value(sameNumber(DEFAULT_TOTAL_ESTIMATED_HOURS)))
            .andExpect(jsonPath("$.totalWorkedHours").value(sameNumber(DEFAULT_TOTAL_WORKED_HOURS)));
    }

    @Test
    @Transactional
    void getProjectsByIdFiltering() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        Long id = project.getId();

        defaultProjectFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultProjectFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultProjectFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllProjectsByPublicIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where publicId equals to
        defaultProjectFiltering("publicId.equals=" + DEFAULT_PUBLIC_ID, "publicId.equals=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllProjectsByPublicIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where publicId in
        defaultProjectFiltering("publicId.in=" + DEFAULT_PUBLIC_ID + "," + UPDATED_PUBLIC_ID, "publicId.in=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllProjectsByPublicIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where publicId is not null
        defaultProjectFiltering("publicId.specified=true", "publicId.specified=false");
    }

    @Test
    @Transactional
    void getAllProjectsByPublicIdContainsSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where publicId contains
        defaultProjectFiltering("publicId.contains=" + DEFAULT_PUBLIC_ID, "publicId.contains=" + UPDATED_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllProjectsByPublicIdNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where publicId does not contain
        defaultProjectFiltering("publicId.doesNotContain=" + UPDATED_PUBLIC_ID, "publicId.doesNotContain=" + DEFAULT_PUBLIC_ID);
    }

    @Test
    @Transactional
    void getAllProjectsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where name equals to
        defaultProjectFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProjectsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where name in
        defaultProjectFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProjectsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where name is not null
        defaultProjectFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllProjectsByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where name contains
        defaultProjectFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProjectsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where name does not contain
        defaultProjectFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllProjectsByDeadlineIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where deadline equals to
        defaultProjectFiltering("deadline.equals=" + DEFAULT_DEADLINE, "deadline.equals=" + UPDATED_DEADLINE);
    }

    @Test
    @Transactional
    void getAllProjectsByDeadlineIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where deadline in
        defaultProjectFiltering("deadline.in=" + DEFAULT_DEADLINE + "," + UPDATED_DEADLINE, "deadline.in=" + UPDATED_DEADLINE);
    }

    @Test
    @Transactional
    void getAllProjectsByDeadlineIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where deadline is not null
        defaultProjectFiltering("deadline.specified=true", "deadline.specified=false");
    }

    @Test
    @Transactional
    void getAllProjectsByDeadlineIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where deadline is greater than or equal to
        defaultProjectFiltering("deadline.greaterThanOrEqual=" + DEFAULT_DEADLINE, "deadline.greaterThanOrEqual=" + UPDATED_DEADLINE);
    }

    @Test
    @Transactional
    void getAllProjectsByDeadlineIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where deadline is less than or equal to
        defaultProjectFiltering("deadline.lessThanOrEqual=" + DEFAULT_DEADLINE, "deadline.lessThanOrEqual=" + SMALLER_DEADLINE);
    }

    @Test
    @Transactional
    void getAllProjectsByDeadlineIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where deadline is less than
        defaultProjectFiltering("deadline.lessThan=" + UPDATED_DEADLINE, "deadline.lessThan=" + DEFAULT_DEADLINE);
    }

    @Test
    @Transactional
    void getAllProjectsByDeadlineIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where deadline is greater than
        defaultProjectFiltering("deadline.greaterThan=" + SMALLER_DEADLINE, "deadline.greaterThan=" + DEFAULT_DEADLINE);
    }

    @Test
    @Transactional
    void getAllProjectsByBudgetIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where budget equals to
        defaultProjectFiltering("budget.equals=" + DEFAULT_BUDGET, "budget.equals=" + UPDATED_BUDGET);
    }

    @Test
    @Transactional
    void getAllProjectsByBudgetIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where budget in
        defaultProjectFiltering("budget.in=" + DEFAULT_BUDGET + "," + UPDATED_BUDGET, "budget.in=" + UPDATED_BUDGET);
    }

    @Test
    @Transactional
    void getAllProjectsByBudgetIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where budget is not null
        defaultProjectFiltering("budget.specified=true", "budget.specified=false");
    }

    @Test
    @Transactional
    void getAllProjectsByBudgetIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where budget is greater than or equal to
        defaultProjectFiltering("budget.greaterThanOrEqual=" + DEFAULT_BUDGET, "budget.greaterThanOrEqual=" + UPDATED_BUDGET);
    }

    @Test
    @Transactional
    void getAllProjectsByBudgetIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where budget is less than or equal to
        defaultProjectFiltering("budget.lessThanOrEqual=" + DEFAULT_BUDGET, "budget.lessThanOrEqual=" + SMALLER_BUDGET);
    }

    @Test
    @Transactional
    void getAllProjectsByBudgetIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where budget is less than
        defaultProjectFiltering("budget.lessThan=" + UPDATED_BUDGET, "budget.lessThan=" + DEFAULT_BUDGET);
    }

    @Test
    @Transactional
    void getAllProjectsByBudgetIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where budget is greater than
        defaultProjectFiltering("budget.greaterThan=" + SMALLER_BUDGET, "budget.greaterThan=" + DEFAULT_BUDGET);
    }

    @Test
    @Transactional
    void getAllProjectsByHourlyRateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where hourlyRate equals to
        defaultProjectFiltering("hourlyRate.equals=" + DEFAULT_HOURLY_RATE, "hourlyRate.equals=" + UPDATED_HOURLY_RATE);
    }

    @Test
    @Transactional
    void getAllProjectsByHourlyRateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where hourlyRate in
        defaultProjectFiltering("hourlyRate.in=" + DEFAULT_HOURLY_RATE + "," + UPDATED_HOURLY_RATE, "hourlyRate.in=" + UPDATED_HOURLY_RATE);
    }

    @Test
    @Transactional
    void getAllProjectsByHourlyRateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where hourlyRate is not null
        defaultProjectFiltering("hourlyRate.specified=true", "hourlyRate.specified=false");
    }

    @Test
    @Transactional
    void getAllProjectsByHourlyRateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where hourlyRate is greater than or equal to
        defaultProjectFiltering(
            "hourlyRate.greaterThanOrEqual=" + DEFAULT_HOURLY_RATE,
            "hourlyRate.greaterThanOrEqual=" + UPDATED_HOURLY_RATE
        );
    }

    @Test
    @Transactional
    void getAllProjectsByHourlyRateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where hourlyRate is less than or equal to
        defaultProjectFiltering("hourlyRate.lessThanOrEqual=" + DEFAULT_HOURLY_RATE, "hourlyRate.lessThanOrEqual=" + SMALLER_HOURLY_RATE);
    }

    @Test
    @Transactional
    void getAllProjectsByHourlyRateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where hourlyRate is less than
        defaultProjectFiltering("hourlyRate.lessThan=" + UPDATED_HOURLY_RATE, "hourlyRate.lessThan=" + DEFAULT_HOURLY_RATE);
    }

    @Test
    @Transactional
    void getAllProjectsByHourlyRateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where hourlyRate is greater than
        defaultProjectFiltering("hourlyRate.greaterThan=" + SMALLER_HOURLY_RATE, "hourlyRate.greaterThan=" + DEFAULT_HOURLY_RATE);
    }

    @Test
    @Transactional
    void getAllProjectsByTotalEstimatedHoursIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalEstimatedHours equals to
        defaultProjectFiltering(
            "totalEstimatedHours.equals=" + DEFAULT_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.equals=" + UPDATED_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalEstimatedHoursIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalEstimatedHours in
        defaultProjectFiltering(
            "totalEstimatedHours.in=" + DEFAULT_TOTAL_ESTIMATED_HOURS + "," + UPDATED_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.in=" + UPDATED_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalEstimatedHoursIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalEstimatedHours is not null
        defaultProjectFiltering("totalEstimatedHours.specified=true", "totalEstimatedHours.specified=false");
    }

    @Test
    @Transactional
    void getAllProjectsByTotalEstimatedHoursIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalEstimatedHours is greater than or equal to
        defaultProjectFiltering(
            "totalEstimatedHours.greaterThanOrEqual=" + DEFAULT_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.greaterThanOrEqual=" + UPDATED_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalEstimatedHoursIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalEstimatedHours is less than or equal to
        defaultProjectFiltering(
            "totalEstimatedHours.lessThanOrEqual=" + DEFAULT_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.lessThanOrEqual=" + SMALLER_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalEstimatedHoursIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalEstimatedHours is less than
        defaultProjectFiltering(
            "totalEstimatedHours.lessThan=" + UPDATED_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.lessThan=" + DEFAULT_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalEstimatedHoursIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalEstimatedHours is greater than
        defaultProjectFiltering(
            "totalEstimatedHours.greaterThan=" + SMALLER_TOTAL_ESTIMATED_HOURS,
            "totalEstimatedHours.greaterThan=" + DEFAULT_TOTAL_ESTIMATED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalWorkedHoursIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalWorkedHours equals to
        defaultProjectFiltering(
            "totalWorkedHours.equals=" + DEFAULT_TOTAL_WORKED_HOURS,
            "totalWorkedHours.equals=" + UPDATED_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalWorkedHoursIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalWorkedHours in
        defaultProjectFiltering(
            "totalWorkedHours.in=" + DEFAULT_TOTAL_WORKED_HOURS + "," + UPDATED_TOTAL_WORKED_HOURS,
            "totalWorkedHours.in=" + UPDATED_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalWorkedHoursIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalWorkedHours is not null
        defaultProjectFiltering("totalWorkedHours.specified=true", "totalWorkedHours.specified=false");
    }

    @Test
    @Transactional
    void getAllProjectsByTotalWorkedHoursIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalWorkedHours is greater than or equal to
        defaultProjectFiltering(
            "totalWorkedHours.greaterThanOrEqual=" + DEFAULT_TOTAL_WORKED_HOURS,
            "totalWorkedHours.greaterThanOrEqual=" + UPDATED_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalWorkedHoursIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalWorkedHours is less than or equal to
        defaultProjectFiltering(
            "totalWorkedHours.lessThanOrEqual=" + DEFAULT_TOTAL_WORKED_HOURS,
            "totalWorkedHours.lessThanOrEqual=" + SMALLER_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalWorkedHoursIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalWorkedHours is less than
        defaultProjectFiltering(
            "totalWorkedHours.lessThan=" + UPDATED_TOTAL_WORKED_HOURS,
            "totalWorkedHours.lessThan=" + DEFAULT_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByTotalWorkedHoursIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        // Get all the projectList where totalWorkedHours is greater than
        defaultProjectFiltering(
            "totalWorkedHours.greaterThan=" + SMALLER_TOTAL_WORKED_HOURS,
            "totalWorkedHours.greaterThan=" + DEFAULT_TOTAL_WORKED_HOURS
        );
    }

    @Test
    @Transactional
    void getAllProjectsByManagerIsEqualToSomething() throws Exception {
        User manager;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            projectRepository.saveAndFlush(project);
            manager = UserResourceIT.createEntity();
        } else {
            manager = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(manager);
        em.flush();
        project.setManager(manager);
        projectRepository.saveAndFlush(project);
        Long managerId = manager.getId();
        // Get all the projectList where manager equals to managerId
        defaultProjectShouldBeFound("managerId.equals=" + managerId);

        // Get all the projectList where manager equals to (managerId + 1)
        defaultProjectShouldNotBeFound("managerId.equals=" + (managerId + 1));
    }

    private void defaultProjectFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultProjectShouldBeFound(shouldBeFound);
        defaultProjectShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultProjectShouldBeFound(String filter) throws Exception {
        restProjectMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(project.getId().intValue())))
            .andExpect(jsonPath("$.[*].publicId").value(hasItem(DEFAULT_PUBLIC_ID)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].deadline").value(hasItem(DEFAULT_DEADLINE.toString())))
            .andExpect(jsonPath("$.[*].budget").value(hasItem(sameNumber(DEFAULT_BUDGET))))
            .andExpect(jsonPath("$.[*].hourlyRate").value(hasItem(sameNumber(DEFAULT_HOURLY_RATE))))
            .andExpect(jsonPath("$.[*].totalEstimatedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_ESTIMATED_HOURS))))
            .andExpect(jsonPath("$.[*].totalWorkedHours").value(hasItem(sameNumber(DEFAULT_TOTAL_WORKED_HOURS))));

        // Check, that the count call also returns 1
        restProjectMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultProjectShouldNotBeFound(String filter) throws Exception {
        restProjectMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restProjectMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingProject() throws Exception {
        // Get the project
        restProjectMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProject() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the project
        Project updatedProject = projectRepository.findById(project.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedProject are not directly saved in db
        em.detach(updatedProject);
        updatedProject
            .publicId(UPDATED_PUBLIC_ID)
            .name(UPDATED_NAME)
            .deadline(UPDATED_DEADLINE)
            .budget(UPDATED_BUDGET)
            .hourlyRate(UPDATED_HOURLY_RATE)
            .totalEstimatedHours(UPDATED_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(UPDATED_TOTAL_WORKED_HOURS);
        ProjectDTO projectDTO = projectMapper.toDto(updatedProject);

        restProjectMockMvc
            .perform(
                put(ENTITY_API_URL_ID, projectDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO))
            )
            .andExpect(status().isOk());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedProjectToMatchAllProperties(updatedProject);
    }

    @Test
    @Transactional
    void putNonExistingProject() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        project.setId(longCount.incrementAndGet());

        // Create the Project
        ProjectDTO projectDTO = projectMapper.toDto(project);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProjectMockMvc
            .perform(
                put(ENTITY_API_URL_ID, projectDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchProject() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        project.setId(longCount.incrementAndGet());

        // Create the Project
        ProjectDTO projectDTO = projectMapper.toDto(project);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjectMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(projectDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProject() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        project.setId(longCount.incrementAndGet());

        // Create the Project
        ProjectDTO projectDTO = projectMapper.toDto(project);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjectMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateProjectWithPatch() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the project using partial update
        Project partialUpdatedProject = new Project();
        partialUpdatedProject.setId(project.getId());

        partialUpdatedProject.publicId(UPDATED_PUBLIC_ID).deadline(UPDATED_DEADLINE);

        restProjectMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProject.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProject))
            )
            .andExpect(status().isOk());

        // Validate the Project in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProjectUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedProject, project), getPersistedProject(project));
    }

    @Test
    @Transactional
    void fullUpdateProjectWithPatch() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the project using partial update
        Project partialUpdatedProject = new Project();
        partialUpdatedProject.setId(project.getId());

        partialUpdatedProject
            .publicId(UPDATED_PUBLIC_ID)
            .name(UPDATED_NAME)
            .deadline(UPDATED_DEADLINE)
            .budget(UPDATED_BUDGET)
            .hourlyRate(UPDATED_HOURLY_RATE)
            .totalEstimatedHours(UPDATED_TOTAL_ESTIMATED_HOURS)
            .totalWorkedHours(UPDATED_TOTAL_WORKED_HOURS);

        restProjectMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProject.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProject))
            )
            .andExpect(status().isOk());

        // Validate the Project in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProjectUpdatableFieldsEquals(partialUpdatedProject, getPersistedProject(partialUpdatedProject));
    }

    @Test
    @Transactional
    void patchNonExistingProject() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        project.setId(longCount.incrementAndGet());

        // Create the Project
        ProjectDTO projectDTO = projectMapper.toDto(project);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProjectMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, projectDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(projectDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProject() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        project.setId(longCount.incrementAndGet());

        // Create the Project
        ProjectDTO projectDTO = projectMapper.toDto(project);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjectMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(projectDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProject() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        project.setId(longCount.incrementAndGet());

        // Create the Project
        ProjectDTO projectDTO = projectMapper.toDto(project);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjectMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(projectDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Project in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteProject() throws Exception {
        // Initialize the database
        insertedProject = projectRepository.saveAndFlush(project);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the project
        restProjectMockMvc
            .perform(delete(ENTITY_API_URL_ID, project.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return projectRepository.count();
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

    protected Project getPersistedProject(Project project) {
        return projectRepository.findById(project.getId()).orElseThrow();
    }

    protected void assertPersistedProjectToMatchAllProperties(Project expectedProject) {
        assertProjectAllPropertiesEquals(expectedProject, getPersistedProject(expectedProject));
    }

    protected void assertPersistedProjectToMatchUpdatableProperties(Project expectedProject) {
        assertProjectAllUpdatablePropertiesEquals(expectedProject, getPersistedProject(expectedProject));
    }
}
