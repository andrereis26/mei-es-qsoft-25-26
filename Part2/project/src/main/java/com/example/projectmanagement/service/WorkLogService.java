package com.example.projectmanagement.service;

import com.example.projectmanagement.service.dto.WorkLogDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.example.projectmanagement.domain.WorkLog}.
 */
public interface WorkLogService {
    /**
     * Save a workLog.
     *
     * @param workLogDTO the entity to save.
     * @return the persisted entity.
     */
    WorkLogDTO save(WorkLogDTO workLogDTO);

    /**
     * Updates a workLog.
     *
     * @param workLogDTO the entity to update.
     * @return the persisted entity.
     */
    WorkLogDTO update(WorkLogDTO workLogDTO);

    /**
     * Partially updates a workLog.
     *
     * @param workLogDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<WorkLogDTO> partialUpdate(WorkLogDTO workLogDTO);

    /**
     * Get all the workLogs with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<WorkLogDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" workLog.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<WorkLogDTO> findOne(Long id);

    /**
     * Delete the "id" workLog.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
