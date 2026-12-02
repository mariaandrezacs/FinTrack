package com.fintrack.web;

import com.fintrack.account.dto.AccountRequest;
import com.fintrack.account.enums.AccountType;
import com.fintrack.account.service.AccountService;
import com.fintrack.budget.dto.BudgetRequest;
import com.fintrack.budget.service.BudgetService;
import com.fintrack.category.dto.CategoryRequest;
import com.fintrack.category.service.CategoryService;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.common.exception.BusinessException;
import com.fintrack.common.exception.ResourceNotFoundException;
import com.fintrack.goal.dto.GoalContributionRequest;
import com.fintrack.goal.dto.GoalRequest;
import com.fintrack.goal.service.GoalService;
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.service.TransactionService;
import com.fintrack.user.dto.UserRequest;
import com.fintrack.user.dto.UserResponse;
import com.fintrack.user.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class PageController {

    private final UserService userService;
    private final AccountService accountService;
    private final CategoryService categoryService;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final GoalService goalService;

    public PageController(UserService userService,
                          AccountService accountService,
                          CategoryService categoryService,
                          TransactionService transactionService,
                          BudgetService budgetService,
                          GoalService goalService) {
        this.userService = userService;
        this.accountService = accountService;
        this.categoryService = categoryService;
        this.transactionService = transactionService;
        this.budgetService = budgetService;
        this.goalService = goalService;
    }

    // ---------- Dashboard ----------

    @GetMapping("/")
    public String dashboard(Model model) {
        UserResponse user = currentUser();
        if (user == null) {
            return "redirect:/users";
        }

        var accounts = accountService.findByUserId(user.id());
        var transactions = transactionService.search(null, null, null, null, null);
        var userTransactions = transactions.stream()
                .filter(t -> accounts.stream().anyMatch(a -> a.id().equals(t.accountId())))
                .toList();

        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        BigDecimal income = userTransactions.stream()
                .filter(t -> t.type() == TransactionType.INCOME && !t.date().isBefore(monthStart))
                .map(TransactionResponse::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expense = userTransactions.stream()
                .filter(t -> t.type() == TransactionType.EXPENSE && !t.date().isBefore(monthStart))
                .map(TransactionResponse::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("user", user);
        model.addAttribute("accounts", accounts);
        model.addAttribute("transactions", userTransactions.stream().limit(10).toList());
        model.addAttribute("totalBalance", accounts.stream()
                .map(a -> a.currentBalance())
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("monthIncome", income);
        model.addAttribute("monthExpense", expense);
        return "dashboard";
    }

    // ---------- Transactions ----------

    @GetMapping("/transactions")
    public String transactions(@RequestParam(required = false) TransactionType type,
                               @RequestParam(required = false) Long accountId,
                               Model model) {
        UserResponse user = currentUser();
        if (user == null) {
            return "redirect:/users";
        }

        var accounts = accountService.findByUserId(user.id());
        var accountIds = accounts.stream().map(a -> a.id()).toList();

        List<com.fintrack.transaction.dto.TransactionResponse> transactions;
        if (accountId != null && accountIds.contains(accountId)) {
            transactions = transactionService.search(accountId, null, type, null, null);
        } else {
            transactions = transactionService.search(null, null, type, null, null)
                    .stream()
                    .filter(t -> accountIds.contains(t.accountId()))
                    .toList();
        }

        model.addAttribute("user", user);
        model.addAttribute("transactions", transactions);
        model.addAttribute("accounts", accounts);
        model.addAttribute("categories", categoryService.findByUserId(user.id()));
        model.addAttribute("filterType", type);
        model.addAttribute("filterAccountId", accountId);
        model.addAttribute("transactionTypes", TransactionType.values());
        return "transactions";
    }

    @PostMapping("/transactions")
    public String createTransaction(@RequestParam String description,
                                    @RequestParam BigDecimal amount,
                                    @RequestParam TransactionType type,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                    @RequestParam Long accountId,
                                    @RequestParam Long categoryId,
                                    RedirectAttributes redirectAttributes) {
        try {
            transactionService.create(new TransactionRequest(
                    description, amount, type, date, accountId, categoryId));
            redirectAttributes.addFlashAttribute("success", "Transação registrada com sucesso");
        } catch (BusinessException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/transactions";
    }

    @PostMapping("/transactions/{id}/delete")
    public String deleteTransaction(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transactionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Transação excluída");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/transactions";
    }

    // ---------- Accounts ----------

    @GetMapping("/accounts")
    public String accounts(Model model) {
        UserResponse user = currentUser();
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("accounts", accountService.findByUserId(user.id()));
        model.addAttribute("accountTypes", AccountType.values());
        return "accounts";
    }

    @PostMapping("/accounts")
    public String createAccount(@RequestParam String name,
                                @RequestParam AccountType type,
                                @RequestParam BigDecimal initialBalance,
                                RedirectAttributes redirectAttributes) {
        try {
            accountService.create(new AccountRequest(name, type, initialBalance, currentUser().id()));
            redirectAttributes.addFlashAttribute("success", "Conta criada com sucesso");
        } catch (BusinessException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/{id}/delete")
    public String deleteAccount(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            accountService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Conta excluída");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/accounts";
    }

    // ---------- Categories ----------

    @GetMapping("/categories")
    public String categories(Model model) {
        UserResponse user = currentUser();
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("categories", categoryService.findByUserId(user.id()));
        model.addAttribute("transactionTypes", TransactionType.values());
        return "categories";
    }

    @PostMapping("/categories")
    public String createCategory(@RequestParam String name,
                                 @RequestParam TransactionType type,
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.create(new CategoryRequest(name, type, currentUser().id()));
            redirectAttributes.addFlashAttribute("success", "Categoria criada com sucesso");
        } catch (BusinessException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Categoria excluída");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categories";
    }

    // ---------- Budgets ----------

    @GetMapping("/budgets")
    public String budgets(Model model) {
        UserResponse user = currentUser();
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("budgets", budgetService.findByUserId(user.id()));
        model.addAttribute("expenseCategories",
                categoryService.findByUserIdAndType(user.id(), TransactionType.EXPENSE));
        return "budgets";
    }

    @PostMapping("/budgets")
    public String createBudget(@RequestParam BigDecimal monthlyLimit,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate referenceMonth,
                               @RequestParam Long categoryId,
                               RedirectAttributes redirectAttributes) {
        try {
            budgetService.create(new BudgetRequest(monthlyLimit, referenceMonth, categoryId, currentUser().id()));
            redirectAttributes.addFlashAttribute("success", "Orçamento criado com sucesso");
        } catch (BusinessException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/budgets";
    }

    @PostMapping("/budgets/{id}/delete")
    public String deleteBudget(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            budgetService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Orçamento excluído");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/budgets";
    }

    // ---------- Goals ----------

    @GetMapping("/goals")
    public String goals(Model model) {
        UserResponse user = currentUser();
        if (user == null) {
            return "redirect:/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("goals", goalService.findByUserId(user.id()));
        return "goals";
    }

    @PostMapping("/goals")
    public String createGoal(@RequestParam String name,
                             @RequestParam BigDecimal targetAmount,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                             RedirectAttributes redirectAttributes) {
        try {
            goalService.create(new GoalRequest(name, targetAmount, deadline, currentUser().id()));
            redirectAttributes.addFlashAttribute("success", "Meta criada com sucesso");
        } catch (BusinessException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/goals";
    }

    @PostMapping("/goals/{id}/contribute")
    public String contributeGoal(@PathVariable Long id,
                                 @RequestParam BigDecimal amount,
                                 RedirectAttributes redirectAttributes) {
        try {
            goalService.contribute(id, new GoalContributionRequest(amount));
            redirectAttributes.addFlashAttribute("success", "Contribuição registrada");
        } catch (BusinessException | ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/goals";
    }

    @PostMapping("/goals/{id}/delete")
    public String deleteGoal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            goalService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Meta excluída");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/goals";
    }

    // ---------- Users ----------

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users";
    }

    @PostMapping("/users")
    public String createUser(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String password,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.create(new UserRequest(name, email, password));
            redirectAttributes.addFlashAttribute("success", "Usuário criado com sucesso");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Usuário excluído");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    private UserResponse currentUser() {
        List<UserResponse> users = userService.findAll();
        return users.isEmpty() ? null : users.get(0);
    }
}
