package com.banking.transaction.config;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(TransactionRepository transactionRepository) {
        return args -> {
            // Transactions for ACC001
            transactionRepository.save(new Transaction("ACC001", "DEPOSIT", new BigDecimal("1000.00"), 
                    LocalDateTime.now().minusDays(5), "Salary Deposit"));
            transactionRepository.save(new Transaction("ACC001", "WITHDRAWAL", new BigDecimal("200.00"), 
                    LocalDateTime.now().minusDays(3), "ATM Withdrawal"));
            transactionRepository.save(new Transaction("ACC001", "DEPOSIT", new BigDecimal("500.00"), 
                    LocalDateTime.now().minusDays(1), "Cash Deposit"));

            // Transactions for ACC002
            transactionRepository.save(new Transaction("ACC002", "DEPOSIT", new BigDecimal("5000.00"), 
                    LocalDateTime.now().minusDays(10), "Initial Deposit"));
            transactionRepository.save(new Transaction("ACC002", "WITHDRAWAL", new BigDecimal("1500.00"), 
                    LocalDateTime.now().minusDays(7), "Online Transfer"));
            transactionRepository.save(new Transaction("ACC002", "DEPOSIT", new BigDecimal("2000.00"), 
                    LocalDateTime.now().minusDays(4), "Bonus Payment"));
            transactionRepository.save(new Transaction("ACC002", "WITHDRAWAL", new BigDecimal("300.00"), 
                    LocalDateTime.now().minusDays(2), "Bill Payment"));

            // Transactions for ACC003
            transactionRepository.save(new Transaction("ACC003", "DEPOSIT", new BigDecimal("3000.00"), 
                    LocalDateTime.now().minusDays(8), "Transfer from Savings"));
            transactionRepository.save(new Transaction("ACC003", "WITHDRAWAL", new BigDecimal("500.00"), 
                    LocalDateTime.now().minusDays(6), "Shopping"));

            System.out.println("Sample transactions initialized!");
        };
    }
}
