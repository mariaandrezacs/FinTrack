package com.fintrack.budget.service;

import com.fintrack.budget.dto.BudgetRequest;
import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.entity.Budget;
import com.fintrack.budget.repository.BudgetRepository;
import com.fintrack.category.entity.Category;
import com.fintrack.category.service.CategoryService;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.common.exception.BusinessException;
import com.fintrack.common.exception.ResourceNotFoundException;
import com.fintrack.user.entity.User;
import com.fintrack.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryService categoryService;
    private final UserService userService;

    public BudgetService(BudgetRepository budgetRepository,
                         CategoryService categoryService,
                         UserService userService) {
        this.budgetRepository = budgetRepository;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @Transactional
    public BudgetResponse create(BudgetRequest request) {
        Category category = categoryService.findEntity(request.categoryId());
        User user = userService.findEntity(request.userId());
        LocalDate month = normalizeMonth(request.referenceMonth());

        if (category.getType() != TransactionType.EXPENSE) {
            throw new BusinessException("Orçamentos só podem ser criados para categorias de despesa");
        }

        budgetRepository.findByCategoryIdAndReferenceMonth(category.getId(), month)
                .ifPresent(existing -> {
                    throw new BusinessException(
                            "Já existe um orçamento para esta categoria no mês de referência");
                });

        Budget budget = new Budget(request.monthlyLimit(), month, category, user);
        return toResponse(budgetRepository.save(budget));
    }

    public BudgetResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    public List<BudgetResponse> findAll() {
        return budgetRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BudgetResponse> findByUserId(Long userId) {
        return budgetRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BudgetResponse> findByUserIdAndMonth(Long userId, LocalDate referenceMonth) {
        return budgetRepository.findByUserIdAndReferenceMonth(userId, normalizeMonth(referenceMonth))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BudgetResponse update(Long id, BudgetRequest request) {
        Budget budget = findEntity(id);
        Category category = categoryService.findEntity(request.categoryId());
        User user = userService.findEntity(request.userId());
        LocalDate month = normalizeMonth(request.referenceMonth());

        budgetRepository.findByCategoryIdAndReferenceMonth(category.getId(), month)
                .stream()
                .filter(existing -> !existing.getId().equals(id))
                .findFirst()
                .ifPresent(existing -> {
                    throw new BusinessException(
                            "Já existe um orçamento para esta categoria no mês de referência");
                });

        budget.setMonthlyLimit(request.monthlyLimit());
        budget.setReferenceMonth(month);
        budget.setCategory(category);
        budget.setUser(user);

        return toResponse(budgetRepository.save(budget));
    }

    @Transactional
    public void delete(Long id) {
        budgetRepository.delete(findEntity(id));
    }

    public Budget findEntity(Long id) {
        return budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado: " + id));
    }

    private LocalDate normalizeMonth(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    private BudgetResponse toResponse(Budget budget) {
        return new BudgetResponse(
                budget.getId(),
                budget.getMonthlyLimit(),
                budget.getReferenceMonth(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getUser().getId());
    }
}
