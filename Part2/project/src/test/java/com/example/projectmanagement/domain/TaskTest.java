package com.example.projectmanagement.domain;

import static com.example.projectmanagement.domain.ProjectTestSamples.*;
import static com.example.projectmanagement.domain.TaskTestSamples.*;
import static com.example.projectmanagement.domain.WorkLogTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.projectmanagement.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TaskTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Task.class);
        Task task1 = getTaskSample1();
        Task task2 = new Task();
        assertThat(task1).isNotEqualTo(task2);

        task2.setId(task1.getId());
        assertThat(task1).isEqualTo(task2);

        task2 = getTaskSample2();
        assertThat(task1).isNotEqualTo(task2);
    }

    @Test
    void workLogsTest() {
        Task task = getTaskRandomSampleGenerator();
        WorkLog workLogBack = getWorkLogRandomSampleGenerator();

        task.addWorkLogs(workLogBack);
        assertThat(task.getWorkLogs()).containsOnly(workLogBack);
        assertThat(workLogBack.getTask()).isEqualTo(task);

        task.removeWorkLogs(workLogBack);
        assertThat(task.getWorkLogs()).doesNotContain(workLogBack);
        assertThat(workLogBack.getTask()).isNull();

        task.workLogs(new HashSet<>(Set.of(workLogBack)));
        assertThat(task.getWorkLogs()).containsOnly(workLogBack);
        assertThat(workLogBack.getTask()).isEqualTo(task);

        task.setWorkLogs(new HashSet<>());
        assertThat(task.getWorkLogs()).doesNotContain(workLogBack);
        assertThat(workLogBack.getTask()).isNull();
    }

    @Test
    void projectTest() {
        Task task = getTaskRandomSampleGenerator();
        Project projectBack = getProjectRandomSampleGenerator();

        task.setProject(projectBack);
        assertThat(task.getProject()).isEqualTo(projectBack);

        task.project(null);
        assertThat(task.getProject()).isNull();
    }
}
