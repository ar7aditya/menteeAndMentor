package com.company.menteeportal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MenteePortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(MenteePortalApplication.class, args);
    }
}
