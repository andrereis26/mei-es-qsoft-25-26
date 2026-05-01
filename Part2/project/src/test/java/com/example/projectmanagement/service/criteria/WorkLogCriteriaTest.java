package com.example.projectmanagement.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class WorkLogCriteriaTest {

    @Test
    void newWorkLogCriteriaHasAllFiltersNullTest() {
        var workLogCriteria = new WorkLogCriteria();
        assertThat(workLogCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void workLogCriteriaFluentMethodsCreatesFiltersTest() {
        var workLogCriteria = new WorkLogCriteria();

        setAllFilters(workLogCriteria);

        assertThat(workLogCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void workLogCriteriaCopyCreatesNullFilterTest() {
        var workLogCriteria = new WorkLogCriteria();
        var copy = workLogCriteria.copy();

        assertThat(workLogCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(workLogCriteria)
        );
    }

    @Test
    void workLogCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var workLogCriteria = new WorkLogCriteria();
        setAllFilters(workLogCriteria);

        var copy = workLogCriteria.copy();

        assertThat(workLogCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(workLogCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var workLogCriteria = new WorkLogCriteria();

        assertThat(workLogCriteria).hasToString("WorkLogCriteria{}");
    }

    private static void setAllFilters(WorkLogCriteria workLogCriteria) {
        workLogCriteria.id();
        workLogCriteria.publicId();
        workLogCriteria.date();
        workLogCriteria.hoursWorked();
        workLogCriteria.employeeId();
        workLogCriteria.taskId();
        workLogCriteria.distinct();
    }

    private static Condition<WorkLogCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getPublicId()) &&
                condition.apply(criteria.getDate()) &&
                condition.apply(criteria.getHoursWorked()) &&
                condition.apply(criteria.getEmployeeId()) &&
                condition.apply(criteria.getTaskId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<WorkLogCriteria> copyFiltersAre(WorkLogCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getPublicId(), copy.getPublicId()) &&
                condition.apply(criteria.getDate(), copy.getDate()) &&
                condition.apply(criteria.getHoursWorked(), copy.getHoursWorked()) &&
                condition.apply(criteria.getEmployeeId(), copy.getEmployeeId()) &&
                condition.apply(criteria.getTaskId(), copy.getTaskId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
