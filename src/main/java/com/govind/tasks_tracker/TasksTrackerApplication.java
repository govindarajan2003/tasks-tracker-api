package com.govind.tasks_tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Application entry point.
 * Sets the default JVM timezone so timestamps are consistent across environments.
 */
@SpringBootApplication
public class TasksTrackerApplication {

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(TasksTrackerApplication.class, args);
	}
}
