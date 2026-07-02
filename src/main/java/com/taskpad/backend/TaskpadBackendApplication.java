package com.taskpad.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TaskpadBackendApplication {

	private static final Logger log = LoggerFactory.getLogger(TaskpadBackendApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(TaskpadBackendApplication.class, args);
		log.info("TaskPad starts handling requests");
	}

}
