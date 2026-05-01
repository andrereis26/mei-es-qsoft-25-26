package com.example.projectmanagement.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ReportCommentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static ReportComment getReportCommentSample1() {
        return new ReportComment().id(1L).text("text1");
    }

    public static ReportComment getReportCommentSample2() {
        return new ReportComment().id(2L).text("text2");
    }

    public static ReportComment getReportCommentRandomSampleGenerator() {
        return new ReportComment().id(longCount.incrementAndGet()).text(UUID.randomUUID().toString());
    }
}
