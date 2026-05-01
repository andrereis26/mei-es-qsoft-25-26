package com.example.projectmanagement.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TaskTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Task getTaskSample1() {
        return new Task().id(1L).publicId("publicId1").title("title1");
    }

    public static Task getTaskSample2() {
        return new Task().id(2L).publicId("publicId2").title("title2");
    }

    public static Task getTaskRandomSampleGenerator() {
        return new Task().id(longCount.incrementAndGet()).publicId(UUID.randomUUID().toString()).title(UUID.randomUUID().toString());
    }
}
