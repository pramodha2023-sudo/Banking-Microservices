package com.banking.account.service;

import com.banking.account.dto.AccountDetailsDTO;
import com.banking.account.dto.TransactionDTO;
import com.banking.account.entity.Account;
import com.banking.account.repository.AccountRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${transaction.service.url}")
    private String transactionServiceUrl;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id).orElse(null);
    }

    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber).orElse(null);
    }

    public Account createAccount(Account account) {
        return accountRepository.save(account);
    }

    @CircuitBreaker(name = "transactionService", fallbackMethod = "getAccountDetailsFallback")
    public AccountDetailsDTO getAccountDetailsWithTransactions(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        AccountDetailsDTO dto = new AccountDetailsDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getAccountType()
        );

        // Call Transaction Service
        String url = transactionServiceUrl + "/api/transactions/account/" + accountNumber;
        ResponseEntity<List<TransactionDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TransactionDTO>>() {}
        );

        dto.setTransactions(response.getBody());
        dto.setTransactionStatus("AVAILABLE");

        return dto;
    }

    // Fallback method when Transaction Service is down or circuit is open
    public AccountDetailsDTO getAccountDetailsFallback(String accountNumber, Exception ex) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        AccountDetailsDTO dto = new AccountDetailsDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getAccountType()
        );

        dto.setTransactions(new ArrayList<>());
        dto.setTransactionStatus("UNAVAILABLE - Circuit Breaker Active: " + ex.getMessage());

        return dto;
    }
}
