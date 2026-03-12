package com.banking.account.config;

import com.banking.account.entity.Account;
import com.banking.account.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(AccountRepository accountRepository) {
        return args -> {
            accountRepository.save(new Account("ACC001", "John Doe", new BigDecimal("5000.00"), "SAVINGS"));
            accountRepository.save(new Account("ACC002", "Jane Smith", new BigDecimal("10000.00"), "CHECKING"));
            accountRepository.save(new Account("ACC003", "Bob Johnson", new BigDecimal("7500.50"), "SAVINGS"));
            
            System.out.println("Sample accounts initialized!");
        };
    }
}
