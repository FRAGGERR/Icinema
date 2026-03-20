package com.icinema;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        logger.info("Initializing iCinema Spring Boot Application...");
        SpringApplication.run(App.class, args);
        logger.info("iCinema Application has successfully started!");
        logger.debug("This is a debug message for iCinema App.");
    }
}