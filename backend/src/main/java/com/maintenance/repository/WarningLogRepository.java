package com.maintenance.repository;

import com.maintenance.model.HealthStatus;
import com.maintenance.model.WarningLog;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WarningLogRepository extends JpaRepository<WarningLog, Long> {

    @Query(value = """
            SELECT
                m.id AS machineId,
                m.name AS machineName,
                COALESCE(SUM(CASE WHEN w.health_status = 'CRITICAL' THEN 1 ELSE 0 END), 0) AS criticalCount,
                COALESCE(SUM(CASE WHEN w.health_status = 'WARNING' THEN 1 ELSE 0 END), 0) AS warningCount
            FROM machines m
            LEFT JOIN warning_log w
                ON w.machine_id = m.id
               AND w.logged_at >= :since
            GROUP BY m.id, m.name
            ORDER BY m.id
            """, nativeQuery = true)
    List<WarningTrendProjection> findFailureTrendsSince(@Param("since") LocalDateTime since);

    @Query(value = """
            SELECT
                m.id AS machineId,
                m.name AS machineName,
                COALESCE(COUNT(w.id), 0) AS criticalCount
            FROM machines m
            LEFT JOIN warning_log w
                ON w.machine_id = m.id
               AND w.health_status = 'CRITICAL'
            GROUP BY m.id, m.name
            ORDER BY criticalCount DESC, m.id
            """, nativeQuery = true)
    List<FailureRankProjection> findFailureRank();

    long countByMachine_IdAndHealthStatusAndLoggedAtAfter(
            String machineId,
            HealthStatus healthStatus,
            LocalDateTime loggedAt
    );
}
