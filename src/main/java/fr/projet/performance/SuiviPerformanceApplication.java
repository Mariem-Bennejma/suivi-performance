package fr.projet.performance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SuiviPerformanceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SuiviPerformanceApplication.class, args);
    }
}
