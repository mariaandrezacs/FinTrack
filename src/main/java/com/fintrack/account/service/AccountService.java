package com.fintrack.account.service;

import com.fintrack.account.dto.AccountRequest;
import com.fintrack.account.dto.AccountResponse;
import com.fintrack.account.entity.Account;
import com.fintrack.account.repository.AccountRepository;
import com.fintrack.common.exception.ResourceNotFoundException;
import com.fintrack.user.entity.User;
import com.fintrack.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserService userService;

    public AccountService(AccountRepository accountRepository, UserService userService) {
        this.accountRepository = accountRepository;
        this.userService = userService;
    }

    @Transactional
    public AccountResponse create(AccountRequest request) {
        User user = userService.findEntity(request.userId());
        Account account = new Account(request.name(), request.type(),
                request.initialBalance(), user);
        return toResponse(accountRepository.save(account));
    }

    public AccountResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    public List<AccountResponse> findAll() {
        return accountRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<AccountResponse> findByUserId(Long userId) {
        return accountRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AccountResponse update(Long id, AccountRequest request) {
        Account account = findEntity(id);
        User user = userService.findEntity(request.userId());

        account.setName(request.name());
        account.setType(request.type());
        account.setInitialBalance(request.initialBalance());
        account.setUser(user);

        return toResponse(accountRepository.save(account));
    }

    @Transactional
    public void delete(Long id) {
        accountRepository.delete(findEntity(id));
    }

    public Account findEntity(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conta não encontrada: " + id));
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getInitialBalance(),
                account.getCurrentBalance(),
                account.getUser().getId(),
                account.getCreatedAt());
    }
}
