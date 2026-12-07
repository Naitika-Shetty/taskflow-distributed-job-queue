
package com.taskflow.handler;

import com.taskflow.entity.Job;

public interface JobHandler {

    void execute(Job job);

    String getJobType();

}
