package edu.handong.sugang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(considerNestedRepositories = true)
public class SugangApplication {
    public static void main(String[] args) {
        SpringApplication.run(SugangApplication.class, args);
    }
}
