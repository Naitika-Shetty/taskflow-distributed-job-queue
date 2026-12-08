
package com.taskflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.taskflow.entity.Job;
import com.taskflow.entity.JobStatus;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query(value = """
                    SELECT * FROM jobs
                    WHERE status = 'PENDING'
                    AND (next_retry_at IS NULL OR next_retry_at <= CURRENT_TIMESTAMP)
                    ORDER BY
            CASE priority
                WHEN 'HIGH' THEN 1
                WHEN 'MEDIUM' THEN 2
                WHEN 'LOW' THEN 3
            END ASC,
            created_at ASC
                    LIMIT 1
                    FOR UPDATE SKIP LOCKED
                    """, nativeQuery = true)
    Optional<Job> findNextPendingJobForUpdate();

    List<Job> findByStatus(JobStatus status);
}
