package com.example.projectmanagement.domain;

import static com.example.projectmanagement.domain.ReportCommentTestSamples.*;
import static com.example.projectmanagement.domain.ReportTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.projectmanagement.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ReportCommentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ReportComment.class);
        ReportComment reportComment1 = getReportCommentSample1();
        ReportComment reportComment2 = new ReportComment();
        assertThat(reportComment1).isNotEqualTo(reportComment2);

        reportComment2.setId(reportComment1.getId());
        assertThat(reportComment1).isEqualTo(reportComment2);

        reportComment2 = getReportCommentSample2();
        assertThat(reportComment1).isNotEqualTo(reportComment2);
    }

    @Test
    void reportTest() {
        ReportComment reportComment = getReportCommentRandomSampleGenerator();
        Report reportBack = getReportRandomSampleGenerator();

        reportComment.setReport(reportBack);
        assertThat(reportComment.getReport()).isEqualTo(reportBack);

        reportComment.report(null);
        assertThat(reportComment.getReport()).isNull();
    }
}
