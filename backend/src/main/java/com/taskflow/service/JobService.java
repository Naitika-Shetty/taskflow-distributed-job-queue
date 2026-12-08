package com.taskflow.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskflow.entity.Job;
import com.taskflow.entity.JobPriority;
import com.taskflow.entity.JobStatus;
import com.taskflow.repository.JobRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public Job createJob(String jobType, String payload, JobPriority priority) {

        Job job = new Job();

        job.setJobType(jobType);
        job.setPayload(payload);

        job.setPriority(
                priority != null ? priority : JobPriority.MEDIUM);

        return jobRepository.save(job);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    // Retrieve a job by its ID
    public Optional<Job> getJobById(Long id) {
        return jobRepository.findById(id);
    }

    // Claim the next available job
    @Transactional
    public Optional<Job> claimNextJob() {

        Optional<Job> job = jobRepository.findNextPendingJobForUpdate();

        job.ifPresent(j -> j.setStatus(JobStatus.PROCESSING));

        return job;
    }

    // Mark a job as completed
    @Transactional
    public void markJobCompleted(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        job.setStatus(JobStatus.COMPLETED);

        jobRepository.save(job);
    }

    // Mark a job as failed

    @Transactional
    public void markJobFailed(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        job.setRetryCount(job.getRetryCount() + 1);

        if (job.getRetryCount() <= 3) {

            long delaySeconds = 5L * (long) Math.pow(2, job.getRetryCount() - 1);

            job.setStatus(JobStatus.PENDING);
            job.setNextRetryAt(LocalDateTime.now().plusSeconds(delaySeconds));

            System.out.println(
                    "Job ID " + jobId + " will be retried after "
                            + delaySeconds + " seconds.");

        } else {

            job.setStatus(JobStatus.DEAD);
            job.setNextRetryAt(null);

            System.out.println(
                    "Job ID " + jobId + " moved to Dead Letter Queue after maximum retries.");
        }

        jobRepository.save(job);
    }

    public List<Job> getDeadJobs() {
        return jobRepository.findByStatus(JobStatus.DEAD);
    }

    @Transactional
    public void reprocessDeadJob(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (job.getStatus() != JobStatus.DEAD) {
            throw new IllegalStateException(
                    "Only dead-letter jobs can be reprocessed");
        }

        job.setStatus(JobStatus.PENDING);
        job.setRetryCount(0);
        job.setNextRetryAt(null);

        jobRepository.save(job);
    }

}
