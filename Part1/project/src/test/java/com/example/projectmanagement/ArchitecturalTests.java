package com.example.projectmanagement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import com.example.projectmanagement.service.AuthService;
import com.example.projectmanagement.service.ProjectService;
import com.example.projectmanagement.service.ReportService;
import com.example.projectmanagement.service.TaskService;
import com.example.projectmanagement.service.UserService;
import com.example.projectmanagement.service.WorkLogService;
import static com.tngtech.archunit.core.domain.properties.CanBeAnnotated.Predicates.annotatedWith;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import com.tngtech.archunit.library.Architectures;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import jakarta.persistence.Entity;

@AnalyzeClasses(packages = {
                "com.example.projectmanagement.service",
                "com.example.projectmanagement.repository",
                "com.example.projectmanagement.controller",
                "com.example.projectmanagement.model",
                "com.example.projectmanagement.mapper"
}, importOptions = { ImportOption.DoNotIncludeTests.class })
public class ArchitecturalTests {

        // Naming and annotation conventions
        
        @ArchTest
        public static final ArchRule SERVICES_IMPL_NAMING_AND_ANNOTATION = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..service.impl..")
                        .should().beAnnotatedWith(Service.class)
                        .andShould().haveSimpleNameEndingWith("ServiceImpl");
                       
        @ArchTest
        public static final ArchRule CONTROLLERS_MUST_BE_ANNOTATED_AND_NAMED = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..controller..")
                        .should().beAnnotatedWith(RestController.class)
                        .orShould().beAnnotatedWith(Controller.class)
                        .andShould().haveSimpleNameEndingWith("Controller");

        @ArchTest
        public static final ArchRule NO_DEPENDENCY_CYCLES_BETWEEN_PACKAGES_OR_CLASSES = slices()
                .matching("com.example.projectmanagement.(*)..")
                .namingSlices("$1")
                .should().beFreeOfCycles()
                .because(
                        "There should be no dependency cycles between packages or classes to maintain clean architecture, inspected via static code analysis.");

        @ArchTest
        public static final ArchRule ENTITIES_SHOULD_BE_IN_MODEL_PACKAGE = ArchRuleDefinition.classes()
                .that().areAnnotatedWith(Entity.class)
                .should().resideInAPackage("..model..")
                .because("JPA entities should be in the model package for proper organization.");


        @ArchTest
        public static final ArchRule MAPPERS_MUST_BE_ANNOTATED_AND_NAMED = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..mapper..")
                        .should().beAnnotatedWith(Component.class)
                        .andShould().haveSimpleNameEndingWith("Mapper");

        // Layered architecture rules
        @ArchTest
        public static final ArchRule LAYERED_ARCHITECTURE = Architectures.layeredArchitecture()
                        .consideringOnlyDependenciesInLayers()
                        .layer("Controller").definedBy(annotatedWith(RestController.class))
                        .layer("Service").definedBy(annotatedWith(Service.class))
                        .layer("Repository").definedBy("..repository..")
                        .layer("Model").definedBy(annotatedWith(Entity.class))
                        .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
                        .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller")
                        .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service")
                        .whereLayer("Model").mayOnlyBeAccessedByLayers("Service", "Repository");

        // Class and package containment rules
        @ArchTest
        public static final ArchRule ONLY_CONTROLLERS_IN_CONTROLLER_PACKAGE = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..controller..")
                        .should().beAnnotatedWith(RestController.class).orShould().beAnnotatedWith(Controller.class)
                        .because("Only controller classes should reside in the controller package.");

        @ArchTest
        public static final ArchRule ONLY_REPOSITORIES_IN_REPOSITORY_PACKAGE = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..repository..")
                        .should().haveSimpleNameEndingWith("Repository").andShould().beAssignableTo(JpaRepository.class)
                        .because("Only repository classes should reside in the repository package.");

        @ArchTest
        public static final ArchRule ONLY_SERVICES_IN_SERVICE_PACKAGE = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..service..")
                        .should().haveSimpleNameContaining("Service")
                        .because("Only service classes should reside in the service package.");

        @ArchTest
        public static final ArchRule ONLY_SERVICES_IMPL_IN_SERVICE_IMPL_PACKAGE = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..service.impl..")
                        .should().haveSimpleNameEndingWith("ServiceImpl")
                        .because("Only service implementation classes should reside in the service.impl package.");

        // Inheritance rules
        @ArchTest
        public static final ArchRule REPOSITORIES_EXTEND_JPA_REPOSITORY = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..repository..")
                        .should().beAssignableTo(JpaRepository.class)
                        .because("Repository classes should extend JpaRepository to provide CRUD operations and Spring Data integration.");

        @ArchTest
        public static final ArchRule AUTHSERVICEIMPL_IMPLEMENTS_AUTHSERVICE = ArchRuleDefinition.classes()
                        .that().haveSimpleName("AuthServiceImpl")
                        .should().implement(AuthService.class)
                        .because("AuthServiceImpl must implement AuthService interface.");

        @ArchTest
        public static final ArchRule PROJECTSERVICEIMPL_IMPLEMENTS_PROJECTSERVICE = ArchRuleDefinition.classes()
                        .that().haveSimpleName("ProjectServiceImpl")
                        .should().implement(ProjectService.class)
                        .because("ProjectServiceImpl must implement ProjectService interface.");

        @ArchTest
        public static final ArchRule REPORTSERVICEIMPL_IMPLEMENTS_REPORTSERVICE = ArchRuleDefinition.classes()
                        .that().haveSimpleName("ReportServiceImpl")
                        .should().implement(ReportService.class)
                        .because("ReportServiceImpl must implement ReportService interface.");

        @ArchTest
        public static final ArchRule TASKSERVICEIMPL_IMPLEMENTS_TASKSERVICE = ArchRuleDefinition.classes()
                        .that().haveSimpleName("TaskServiceImpl")
                        .should().implement(TaskService.class)
                        .because("TaskServiceImpl must implement TaskService interface.");

        @ArchTest
        public static final ArchRule USERSERVICEIMPL_IMPLEMENTS_USERSERVICE = ArchRuleDefinition.classes()
                        .that().haveSimpleName("UserServiceImpl")
                        .should().implement(UserService.class)
                        .because("UserServiceImpl must implement UserService interface.");

        @ArchTest
        public static final ArchRule WORKLOGSERVICEIMPL_IMPLEMENTS_WORKLOGSERVICE = ArchRuleDefinition.classes()
                        .that().haveSimpleName("WorkLogServiceImpl")
                        .should().implement(WorkLogService.class)
                        .because("WorkLogServiceImpl must implement WorkLogService interface.");

        // package dependency
        @ArchTest
        public static final ArchRule CONTROLLER_SHOULD_DEPEND_ONLY_ON_SERVICE = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..controller..")
                        .should().onlyDependOnClassesThat()
                        .resideInAnyPackage(
                                        "java..",
                                        "javax..",
                                        "jakarta..",
                                        "org.springframework..",
                                        "..service..",
                                        "..controller..",
                                        "..swagger..",
                                        "..dto..")
                        .because("Controllers should depend only on services, models, and standard libraries.");

        @ArchTest
        public static final ArchRule REPOSITORY_SHOULD_DEPEND_ONLY_ON_MODEL = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..repository..")
                        .should().onlyDependOnClassesThat()
                        .resideInAnyPackage(
                                        "java..",
                                        "javax..",
                                        "jakarta..",
                                        "org.springframework..",
                                        "..model..",
                                        "..repository..")
                        .because("Repositories should depend only on model classes and persistence frameworks.");

        // class dependency
        @ArchTest
        public static final ArchRule PROJECT_CLASSES_SHOULD_ONLY_DEPEND_ON_PROJECT_CLASSES = ArchRuleDefinition
                        .classes()
                        .that().haveSimpleNameEndingWith("Project")
                        .should().onlyDependOnClassesThat()
                        .resideInAnyPackage(
                                        "java..",
                                        "javax..",
                                        "jakarta..",
                                        "..model..")
                        .because("Project classes should only depend on other Project classes, standard libraries, or model classes.");

        @ArchTest
        public static final ArchRule Task_CLASSES_SHOULD_ONLY_DEPEND_ON_PROJECT_CLASSES = ArchRuleDefinition.classes()
                        .that().haveSimpleNameEndingWith("Task")
                        .should().onlyDependOnClassesThat()
                        .resideInAnyPackage(
                                        "java..",
                                        "javax..",
                                        "jakarta..",
                                        "..model..")
                        .because("Task classes should only depend on other Task classes, standard libraries, or model classes.");

        // Cycles
        @ArchTest
        public static final ArchRule NO_CYCLES_IN_PACKAGE_STRUCTURE = slices()
                        .matching("com.example.projectmanagement.(*)..")
                        .should().beFreeOfCycles()
                        .because("Cyclic dependencies between packages should be avoided to maintain a clean architecture.");

        // Architecture Drift
        @ArchTest
        public static final ArchRule SERVICE_LAYER_NO_DRIFT = ArchRuleDefinition.classes()
                        .that().resideInAPackage("..service..")
                        .should().onlyDependOnClassesThat()
                        .resideInAnyPackage(
                                        "java..",
                                        "javax..",
                                        "jakarta..",
                                        "org.springframework..",
                                        "..service..",
                                        "..model..",
                                        "..repository..")
                        .because("Service layer should not drift into controller, DTO, or UI layers.");


        //Stateless Services
        @ArchTest
        public static final ArchRule SERVICES_SHOULD_BE_STATELESS = ArchRuleDefinition.fields()
                .that().areDeclaredInClassesThat().areAnnotatedWith(Service.class)
                .should().beFinal()
                .orShould().beStatic()
                .because("Servicos devem ser stateless; todos os campos devem ser imutaveis para evitar dependencia de estado entre chamadas.");

        // DTO Independence
        @ArchTest
        public static final ArchRule DTOS_SHOULD_NOT_DEPEND_ON_ENTITIES = ArchRuleDefinition.noClasses()
                .that().resideInAnyPackage("..dto..")
                .should().dependOnClassesThat().areAnnotatedWith(Entity.class)
                .because("DTOs devem ser independentes das entidades JPA para evitar o acoplamento entre camadas de apresentação e persistência.")
                .allowEmptyShould(true);
}
