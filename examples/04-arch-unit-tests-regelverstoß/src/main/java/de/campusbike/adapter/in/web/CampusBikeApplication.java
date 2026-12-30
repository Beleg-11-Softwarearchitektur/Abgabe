package de.campusbike.adapter.in.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "de.campusbike.adapter")
@ImportResource("classpath:campusbike-context.xml")
@EnableScheduling
public class CampusBikeApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusBikeApplication.class, args);
    }
}
