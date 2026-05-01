package com.example.projectmanagement.service.impl;

import com.example.projectmanagement.domain.WorkLog;
import com.example.projectmanagement.repository.WorkLogRepository;
import com.example.projectmanagement.service.WorkLogService;
import com.example.projectmanagement.service.dto.WorkLogDTO;
import com.example.projectmanagement.service.mapper.WorkLogMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.example.projectmanagement.domain.WorkLog}.
 */
@Service
@Transactional
public class WorkLogServiceImpl implements WorkLogService {

    private static final Logger LOG = LoggerFactory.getLogger(WorkLogServiceImpl.class);

    private final WorkLogRepository workLogRepository;

    private final WorkLogMapper workLogMapper;

    public WorkLogServiceImpl(WorkLogRepository workLogRepository, WorkLogMapper workLogMapper) {
        this.workLogRepository = workLogRepository;
        this.workLogMapper = workLogMapper;
    }

    @Override
    public WorkLogDTO save(WorkLogDTO workLogDTO) {
        LOG.debug("Request to save WorkLog : {}", workLogDTO);
        WorkLog workLog = workLogMapper.toEntity(workLogDTO);
        workLog = workLogRepository.save(workLog);
        return workLogMapper.toDto(workLog);
    }

    @Override
    public WorkLogDTO update(WorkLogDTO workLogDTO) {
        LOG.debug("Request to update WorkLog : {}", workLogDTO);
        WorkLog workLog = workLogMapper.toEntity(workLogDTO);
        workLog = workLogRepository.save(workLog);
        return workLogMapper.toDto(workLog);
    }

    @Override
    public Optional<WorkLogDTO> partialUpdate(WorkLogDTO workLogDTO) {
        LOG.debug("Request to partially update WorkLog : {}", workLogDTO);

        return workLogRepository
            .findById(workLogDTO.getId())
            .map(existingWorkLog -> {
                workLogMapper.partialUpdate(existingWorkLog, workLogDTO);

                return existingWorkLog;
            })
            .map(workLogRepository::save)
            .map(workLogMapper::toDto);
    }

    public Page<WorkLogDTO> findAllWithEagerRelationships(Pageable pageable) {
        return workLogRepository.findAllWithEagerRelationships(pageable).map(workLogMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<WorkLogDTO> findOne(Long id) {
        LOG.debug("Request to get WorkLog : {}", id);
        return workLogRepository.findOneWithEagerRelationships(id).map(workLogMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete WorkLog : {}", id);
        workLogRepository.deleteById(id);
    }
}
