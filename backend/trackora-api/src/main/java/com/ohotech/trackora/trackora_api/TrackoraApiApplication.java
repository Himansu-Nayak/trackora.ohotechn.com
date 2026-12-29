package com.ohotech.trackora.trackora_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrackoraApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrackoraApiApplication.class, args);
	}

}
