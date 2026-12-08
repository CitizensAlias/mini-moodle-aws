package com.example.mini.moodle.aws;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point for the Spring Boot application. */
@SpringBootApplication
public class MiniMoodleAwsApplication {

  /**
   * Starts the Spring application.
   *
   * @param args command-line arguments passed to the application
   */
  static void main(String[] args) {
    SpringApplication.run(MiniMoodleAwsApplication.class, args);
  }
}
