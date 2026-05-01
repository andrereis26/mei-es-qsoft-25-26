package com.example.projectmanagement.domain;

import static com.example.projectmanagement.domain.TaskTestSamples.*;
import static com.example.projectmanagement.domain.WorkLogTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.projectmanagement.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class WorkLogTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(WorkLog.class);
        WorkLog workLog1 = getWorkLogSample1();
        WorkLog workLog2 = new WorkLog();
        assertThat(workLog1).isNotEqualTo(workLog2);

        workLog2.setId(workLog1.getId());
        assertThat(workLog1).isEqualTo(workLog2);

        workLog2 = getWorkLogSample2();
        assertThat(workLog1).isNotEqualTo(workLog2);
    }

    @Test
    void taskTest() {
        WorkLog workLog = getWorkLogRandomSampleGenerator();
        Task taskBack = getTaskRandomSampleGenerator();

        workLog.setTask(taskBack);
        assertThat(workLog.getTask()).isEqualTo(taskBack);

        workLog.task(null);
        assertThat(workLog.getTask()).isNull();
    }
}
