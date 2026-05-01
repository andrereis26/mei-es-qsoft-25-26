package com.example.projectmanagement.domain;

import static com.example.projectmanagement.domain.ProjectTestSamples.*;
import static com.example.projectmanagement.domain.ReportCommentTestSamples.*;
import static com.example.projectmanagement.domain.ReportTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.projectmanagement.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ReportTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Report.class);
        Report report1 = getReportSample1();
        Report report2 = new Report();
        assertThat(report1).isNotEqualTo(report2);

        report2.setId(report1.getId());
        assertThat(report1).isEqualTo(report2);

        report2 = getReportSample2();
        assertThat(report1).isNotEqualTo(report2);
    }

    @Test
    void projectTest() {
        Report report = getReportRandomSampleGenerator();
        Project projectBack = getProjectRandomSampleGenerator();

        report.setProject(projectBack);
        assertThat(report.getProject()).isEqualTo(projectBack);

        report.project(null);
        assertThat(report.getProject()).isNull();
    }

    @Test
    void commentsTest() {
        Report report = getReportRandomSampleGenerator();
        ReportComment reportCommentBack = getReportCommentRandomSampleGenerator();

        report.addComments(reportCommentBack);
        assertThat(report.getComments()).containsOnly(reportCommentBack);
        assertThat(reportCommentBack.getReport()).isEqualTo(report);

        report.removeComments(reportCommentBack);
        assertThat(report.getComments()).doesNotContain(reportCommentBack);
        assertThat(reportCommentBack.getReport()).isNull();

        report.comments(new HashSet<>(Set.of(reportCommentBack)));
        assertThat(report.getComments()).containsOnly(reportCommentBack);
        assertThat(reportCommentBack.getReport()).isEqualTo(report);

        report.setComments(new HashSet<>());
        assertThat(report.getComments()).doesNotContain(reportCommentBack);
        assertThat(reportCommentBack.getReport()).isNull();
    }
}
