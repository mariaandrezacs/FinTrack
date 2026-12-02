package com.fintrack.transaction.service;

import com.fintrack.account.entity.Account;
import com.fintrack.account.service.AccountService;
import com.fintrack.category.entity.Category;
import com.fintrack.category.service.CategoryService;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.common.exception.BusinessException;
import com.fintrack.common.exception.ResourceNotFoundException;
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.entity.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final CategoryService categoryService;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountService accountService,
                              CategoryService categoryService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.categoryService = categoryService;
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Account account = accountService.findEntity(request.accountId());
        Category category = categoryService.findEntity(request.categoryId());

        validateConsistency(request.type(), category);

        Transaction transaction = new Transaction(
                request.description(), request.amount(), request.type(),
                request.date(), account, category);

        Transaction saved = transactionRepository.save(transaction);
        applyBalanceEffect(account, saved.getType(), saved.getAmount());

        return toResponse(saved);
    }

    public TransactionResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    public List<TransactionResponse> search(Long accountId, Long categoryId,
                                            TransactionType type,
                                            LocalDate startDate, LocalDate endDate) {
        return transactionRepository.search(accountId, categoryId, type, startDate, endDate)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction transaction = findEntity(id);
        Account newAccount = accountService.findEntity(request.accountId());
        Category newCategory = categoryService.findEntity(request.categoryId());

        validateConsistency(request.type(), newCategory);

        // Reverte o efeito do saldo antigo antes de aplicar o novo
        applyBalanceEffect(transaction.getAccount(),
                invert(transaction.getType()), transaction.getAmount());

        transaction.setDescription(request.description());
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setDate(request.date());
        transaction.setAccount(newAccount);
        transaction.setCategory(newCategory);

        Transaction saved = transactionRepository.save(transaction);
        applyBalanceEffect(saved.getAccount(), saved.getType(), saved.getAmount());

        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Transaction transaction = findEntity(id);
        applyBalanceEffect(transaction.getAccount(),
                invert(transaction.getType()), transaction.getAmount());
        transactionRepository.delete(transaction);
    }

    public Transaction findEntity(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada: " + id));
    }

    private void validateConsistency(TransactionType type, Category category) {
        if (category.getType() != type) {
            throw new BusinessException(
                    "O tipo da transação (" + type + ") não corresponde ao tipo da categoria ("
                            + category.getType() + ")");
        }
    }

    private TransactionType invert(TransactionType type) {
        return type == TransactionType.INCOME ? TransactionType.EXPENSE : TransactionType.INCOME;
    }

    private void applyBalanceEffect(Account account, TransactionType type, BigDecimal amount) {
        BigDecimal balance = account.getCurrentBalance();
        account.setCurrentBalance(
                type == TransactionType.INCOME ? balance.add(amount) : balance.subtract(amount));
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getDate(),
                transaction.getAccount().getId(),
                transaction.getAccount().getName(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                transaction.getCreatedAt());
    }
}
