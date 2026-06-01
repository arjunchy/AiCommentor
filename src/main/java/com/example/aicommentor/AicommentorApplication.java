package com.example.aicommentor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AicommentorApplication {

	public static void main(String[] args) {
		SpringApplication.run(AicommentorApplication.class, args);
	}

}
