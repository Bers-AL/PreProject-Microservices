package ru.example.app;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.example.service.UserCodeService;

@Configuration
public class StartupRunnerConfig {

    @Bean
    public CommandLineRunner runScenario(UserCodeService userCodeService) {
        return args -> {
            String finalCode = userCodeService.executeScenario();
            System.out.println("Итоговый код: " + finalCode);
            System.out.println(finalCode.length());
        };
    }
}