package de.paus.banking.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BankingApplication {
	// Run with mvn spring-boot:run
	// HTTP server is available at http://localhost:8080
	// OpenAPI docs at http://localhost:8080/swagger-ui/index.html
	//
 	// Build with
	// > mvn package
	// Execute with
	// > java -jar .\target\demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=local

	// Profiles:
	// - dev: Runs with an in-memory H2 database
	// - local: Runs against a local PostgreSQL database on localhost:5432
	// - docker: Runs against a PostgreSQL database in Docker container
	public static void main(String[] args) {
		SpringApplication.run(BankingApplication.class, args);
	}

}
