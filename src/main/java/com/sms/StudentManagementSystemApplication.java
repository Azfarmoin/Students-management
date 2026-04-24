package com.sms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 🚀 Entry point of the Student Management System.
 *
 * @SpringBootApplication is a shortcut that combines:
 *   - @Configuration       → marks this as a Spring config class
 *   - @EnableAutoConfiguration → lets Spring auto-configure beans
 *   - @ComponentScan       → scans all sub-packages for beans
 *
 * When you run this class, Spring Boot:
 *  1. Starts an embedded Tomcat server on port 8080
 *  2. Scans all packages under com.sms for components
 *  3. Connects to the MySQL database
 *  4. Creates/updates tables based on your entities
 *  5. Registers all your REST endpoints
 */
@SpringBootApplication
public class StudentManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementSystemApplication.class, args);
        System.out.println("\n==========================================");
        System.out.println("  Student Management System is RUNNING!");
        System.out.println("  API Base URL: http://localhost:8080/api");
        System.out.println("==========================================\n");
    }
}
