
package com.taskflow.worker;

import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.taskflow.entity.Job;
import com.taskflow.executor.JobExecutor;
import com.taskflow.service.JobService;

@Component
public class JobWorker {

    private final JobService jobService;
    private final JobExecutor jobExecutor;

    public JobWorker(JobService jobService, JobExecutor jobExecutor) {
        this.jobService = jobService;
        this.jobExecutor = jobExecutor;
    }

    @Scheduled(fixedDelay = 3000)
    public void processJobs() {

        Optional<Job> job = jobService.claimNextJob();

        if (job.isPresent()) {

            Job currentJob = job.get();

            System.out.println(
                    "Worker picked up Job ID: " + currentJob.getId());

            try {
                jobExecutor.execute(currentJob);

                jobService.markJobCompleted(currentJob.getId());

                System.out.println(
                        "Job ID " + currentJob.getId() + " marked as COMPLETED");

            } catch (Exception e) {

                System.err.println(
                        "Job ID " + currentJob.getId() +
                                " execution failed: " + e.getMessage());

                jobService.markJobFailed(currentJob.getId());
            }
        }
    }
}
