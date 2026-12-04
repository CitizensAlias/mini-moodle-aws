package com.example.mini_moodle_aws;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

// TODO - Remove datasource autoconfiguration exclusion when Data Source is configurable.
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class MiniMoodleAwsApplication {

	static void main(String[] args) {
		SpringApplication.run(MiniMoodleAwsApplication.class, args);
	}
}
