package edu.handong.sugang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import edu.handong.sugang.service.SugangService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableJpaRepositories(considerNestedRepositories = true)
public class SugangApplication {
    public static void main(String[] args) {
        SpringApplication.run(SugangApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(SugangService service) {
        return args -> service.seed();
    }
}
