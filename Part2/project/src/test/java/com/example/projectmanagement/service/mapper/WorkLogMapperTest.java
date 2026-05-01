package com.example.projectmanagement.service.mapper;

import static com.example.projectmanagement.domain.WorkLogAsserts.*;
import static com.example.projectmanagement.domain.WorkLogTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WorkLogMapperTest {

    private WorkLogMapper workLogMapper;

    @BeforeEach
    void setUp() {
        workLogMapper = new WorkLogMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getWorkLogSample1();
        var actual = workLogMapper.toEntity(workLogMapper.toDto(expected));
        assertWorkLogAllPropertiesEquals(expected, actual);
    }
}
