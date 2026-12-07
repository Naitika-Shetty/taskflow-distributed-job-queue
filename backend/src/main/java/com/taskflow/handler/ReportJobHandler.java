
package com.taskflow.handler;

import org.springframework.stereotype.Component;

import com.taskflow.entity.Job;

@Component
public class ReportJobHandler implements JobHandler {

    @Override
    public String getJobType() {
        return "REPORT";
    }

    @Override
    public void execute(Job job) {

        System.out.println("--------------------------------");
        System.out.println("Executing REPORT Job");
        System.out.println("Job ID: " + job.getId());
        System.out.println("Report Payload: " + job.getPayload());

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Report job interrupted", e);
        }

        System.out.println("Report generated successfully!");
        System.out.println("--------------------------------");
    }
}
