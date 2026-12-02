package com.fintrack.transaction.service;

import com.fintrack.account.entity.Account;
import com.fintrack.account.enums.AccountType;
import com.fintrack.account.service.AccountService;
import com.fintrack.category.entity.Category;
import com.fintrack.category.service.CategoryService;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.common.exception.BusinessException;
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.entity.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import com.fintrack.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountService accountService;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private TransactionService transactionService;

    private Account account;
    private Category incomeCategory;
    private Category expenseCategory;

    @BeforeEach
    void setUp() {
        User user = new User("Maria", "maria@test.com", "secret");
        account = new Account("Conta Corrente", AccountType.CHECKING,
                new BigDecimal("1000.00"), user);
        incomeCategory = new Category("Salário", TransactionType.INCOME, user);
        expenseCategory = new Category("Alimentação", TransactionType.EXPENSE, user);
    }

    @Test
    void create_income_shouldIncreaseAccountBalance() {
        TransactionRequest request = new TransactionRequest(
                "Salário", new BigDecimal("500.00"), TransactionType.INCOME,
                LocalDate.now(), 1L, 1L);

        when(accountService.findEntity(1L)).thenReturn(account);
        when(categoryService.findEntity(1L)).thenReturn(incomeCategory);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.create(request);

        assertEquals(new BigDecimal("1500.00"), account.getCurrentBalance());
        assertEquals(TransactionType.INCOME, response.type());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void create_expense_shouldDecreaseAccountBalance() {
        TransactionRequest request = new TransactionRequest(
                "Mercado", new BigDecimal("200.00"), TransactionType.EXPENSE,
                LocalDate.now(), 1L, 2L);

        when(accountService.findEntity(1L)).thenReturn(account);
        when(categoryService.findEntity(2L)).thenReturn(expenseCategory);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        transactionService.create(request);

        assertEquals(new BigDecimal("800.00"), account.getCurrentBalance());
    }

    @Test
    void create_withMismatchedCategoryType_shouldThrowBusinessException() {
        TransactionRequest request = new TransactionRequest(
                "Salário", new BigDecimal("500.00"), TransactionType.INCOME,
                LocalDate.now(), 1L, 2L);

        when(accountService.findEntity(1L)).thenReturn(account);
        when(categoryService.findEntity(2L)).thenReturn(expenseCategory);

        assertThrows(BusinessException.class, () -> transactionService.create(request));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void delete_income_shouldRevertBalance() throws Exception {
        Transaction transaction = new Transaction(
                "Salário", new BigDecimal("500.00"), TransactionType.INCOME,
                LocalDate.now(), account, incomeCategory);
        setId(transaction, 10L);
        account.setCurrentBalance(new BigDecimal("1500.00"));

        when(transactionRepository.findById(10L)).thenReturn(Optional.of(transaction));

        transactionService.delete(10L);

        assertEquals(new BigDecimal("1000.00"), account.getCurrentBalance());
        verify(transactionRepository).delete(transaction);
    }

    @Test
    void update_shouldRevertOldAndApplyNewBalance() throws Exception {
        Transaction transaction = new Transaction(
                "Salário", new BigDecimal("500.00"), TransactionType.INCOME,
                LocalDate.now(), account, incomeCategory);
        setId(transaction, 10L);
        account.setCurrentBalance(new BigDecimal("1500.00"));

        TransactionRequest request = new TransactionRequest(
                "Salário ajustado", new BigDecimal("400.00"), TransactionType.INCOME,
                LocalDate.now(), 1L, 1L);

        when(transactionRepository.findById(10L)).thenReturn(Optional.of(transaction));
        when(accountService.findEntity(1L)).thenReturn(account);
        when(categoryService.findEntity(1L)).thenReturn(incomeCategory);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        transactionService.update(10L, request);

        // 1500 - 500 (reverte antigo) + 400 (aplica novo) = 1400
        assertEquals(new BigDecimal("1400.00"), account.getCurrentBalance());
    }

    private void setId(Transaction transaction, Long id) throws Exception {
        var field = Transaction.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(transaction, id);
    }
}
