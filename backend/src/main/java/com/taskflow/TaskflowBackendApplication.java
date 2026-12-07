package com.taskflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TaskflowBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(TaskflowBackendApplication.class, args);
	}

}
