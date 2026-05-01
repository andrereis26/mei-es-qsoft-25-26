package com.example.projectmanagement.repository;

import com.example.projectmanagement.domain.WorkLog;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the WorkLog entity.
 */
@Repository
public interface WorkLogRepository extends JpaRepository<WorkLog, Long>, JpaSpecificationExecutor<WorkLog> {
    @Query("select workLog from WorkLog workLog where workLog.employee.login = ?#{authentication.name}")
    List<WorkLog> findByEmployeeIsCurrentUser();

    default Optional<WorkLog> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<WorkLog> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<WorkLog> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select workLog from WorkLog workLog left join fetch workLog.employee left join fetch workLog.task",
        countQuery = "select count(workLog) from WorkLog workLog"
    )
    Page<WorkLog> findAllWithToOneRelationships(Pageable pageable);

    @Query("select workLog from WorkLog workLog left join fetch workLog.employee left join fetch workLog.task")
    List<WorkLog> findAllWithToOneRelationships();

    @Query("select workLog from WorkLog workLog left join fetch workLog.employee left join fetch workLog.task where workLog.id =:id")
    Optional<WorkLog> findOneWithToOneRelationships(@Param("id") Long id);
}
