package com.fintrack.goal.service;

import com.fintrack.common.exception.BusinessException;
import com.fintrack.common.exception.ResourceNotFoundException;
import com.fintrack.goal.dto.GoalContributionRequest;
import com.fintrack.goal.dto.GoalRequest;
import com.fintrack.goal.dto.GoalResponse;
import com.fintrack.goal.entity.Goal;
import com.fintrack.goal.repository.GoalRepository;
import com.fintrack.user.entity.User;
import com.fintrack.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserService userService;

    public GoalService(GoalRepository goalRepository, UserService userService) {
        this.goalRepository = goalRepository;
        this.userService = userService;
    }

    @Transactional
    public GoalResponse create(GoalRequest request) {
        User user = userService.findEntity(request.userId());
        Goal goal = new Goal(request.name(), request.targetAmount(), request.deadline(), user);
        return toResponse(goalRepository.save(goal));
    }

    public GoalResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    public List<GoalResponse> findAll() {
        return goalRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<GoalResponse> findByUserId(Long userId) {
        return goalRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public GoalResponse update(Long id, GoalRequest request) {
        Goal goal = findEntity(id);
        User user = userService.findEntity(request.userId());

        goal.setName(request.name());
        goal.setTargetAmount(request.targetAmount());
        goal.setDeadline(request.deadline());
        goal.setUser(user);

        return toResponse(goalRepository.save(goal));
    }

    @Transactional
    public GoalResponse contribute(Long id, GoalContributionRequest request) {
        Goal goal = findEntity(id);
        BigDecimal newAmount = goal.getCurrentAmount().add(request.amount());

        if (newAmount.compareTo(goal.getTargetAmount()) > 0) {
            throw new BusinessException(
                    "A contribuição excede o valor alvo da meta ("
                            + goal.getTargetAmount() + ")");
        }

        goal.setCurrentAmount(newAmount);
        return toResponse(goalRepository.save(goal));
    }

    @Transactional
    public void delete(Long id) {
        goalRepository.delete(findEntity(id));
    }

    public Goal findEntity(Long id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Meta não encontrada: " + id));
    }

    private GoalResponse toResponse(Goal goal) {
        return new GoalResponse(
                goal.getId(),
                goal.getName(),
                goal.getTargetAmount(),
                goal.getCurrentAmount(),
                goal.getDeadline(),
                goal.getUser().getId(),
                goal.getCreatedAt());
    }
}
