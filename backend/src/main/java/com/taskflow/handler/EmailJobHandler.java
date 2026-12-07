
package com.taskflow.handler;

import org.springframework.stereotype.Component;

import com.taskflow.entity.Job;

@Component
public class EmailJobHandler implements JobHandler {

    @Override
    public String getJobType() {
        return "EMAIL";
    }

    @Override
    public void execute(Job job) {

        System.out.println("--------------------------------");
        System.out.println("Executing EMAIL Job");
        System.out.println("Job ID: " + job.getId());
        System.out.println("Email Payload: " + job.getPayload());

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Email job interrupted", e);
        }

        System.out.println("Email job executed successfully!");
        System.out.println("--------------------------------");
    }
}
