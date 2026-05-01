package com.example.projectmanagement.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class WorkLogTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static WorkLog getWorkLogSample1() {
        return new WorkLog().id(1L).publicId("publicId1");
    }

    public static WorkLog getWorkLogSample2() {
        return new WorkLog().id(2L).publicId("publicId2");
    }

    public static WorkLog getWorkLogRandomSampleGenerator() {
        return new WorkLog().id(longCount.incrementAndGet()).publicId(UUID.randomUUID().toString());
    }
}
