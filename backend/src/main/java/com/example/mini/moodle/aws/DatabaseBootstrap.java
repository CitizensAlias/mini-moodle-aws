package com.example.mini.moodle.aws;

import javax.sql.DataSource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates the necessary tables in the database. */
@Component
@Order(1)
public class DatabaseBootstrap implements ApplicationRunner {

  private final DataSource dataSource;

  public DatabaseBootstrap(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
    populator.addScript(new ClassPathResource("sql/01-init.sql"));
    populator.setContinueOnError(false);
    populator.execute(dataSource);
  }
}
