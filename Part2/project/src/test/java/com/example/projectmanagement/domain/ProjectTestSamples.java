package com.example.projectmanagement.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ProjectTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Project getProjectSample1() {
        return new Project().id(1L).publicId("publicId1").name("name1");
    }

    public static Project getProjectSample2() {
        return new Project().id(2L).publicId("publicId2").name("name2");
    }

    public static Project getProjectRandomSampleGenerator() {
        return new Project().id(longCount.incrementAndGet()).publicId(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
