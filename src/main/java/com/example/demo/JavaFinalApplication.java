package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot application class for Family League Platform.
 * 
 * Enables:
 * - Component scanning
 * - Auto-configuration
 * - Async processing (@EnableAsync)
 * - Scheduled tasks (@EnableScheduling)
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class JavaFinalApplication {

	/**
	 * Application entry point.
	 * 
	 * @param args Command line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(JavaFinalApplication.class, args);
		System.out.println("==========================================");
		System.out.println("Family League Platform Started Successfully!");
		System.out.println("Swagger UI: http://localhost:8080/swagger-ui.html");
		System.out.println("API Docs: http://localhost:8080/api-docs");
		System.out.println("==========================================");
	}

}
