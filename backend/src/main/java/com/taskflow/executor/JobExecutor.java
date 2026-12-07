
package com.taskflow.executor;

import java.util.List;

import org.springframework.stereotype.Component;

import com.taskflow.entity.Job;
import com.taskflow.handler.JobHandler;

@Component
public class JobExecutor {

    private final List<JobHandler> handlers;

    public JobExecutor(List<JobHandler> handlers) {
        this.handlers = handlers;
    }

    public void execute(Job job) {

        JobHandler handler = handlers.stream()
                .filter(h -> h.getJobType().equalsIgnoreCase(job.getJobType()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                    "Unsupported job type: " + job.getJobType()
                ));

        handler.execute(job);
    }
}
