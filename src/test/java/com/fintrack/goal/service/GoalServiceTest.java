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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalServiceTest {

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private GoalService goalService;

    private Goal goal;

    @BeforeEach
    void setUp() throws Exception {
        User user = new User("Maria", "maria@test.com", "secret");
        goal = new Goal("Reserva de emergência", new BigDecimal("10000.00"), null, user);
        var field = Goal.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(goal, 1L);
    }

    @Test
    void contribute_withinTarget_shouldIncreaseCurrentAmount() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));
        when(goalRepository.save(any(Goal.class))).thenAnswer(inv -> inv.getArgument(0));

        GoalResponse response = goalService.contribute(1L,
                new GoalContributionRequest(new BigDecimal("2500.00")));

        assertEquals(new BigDecimal("2500.00"), response.currentAmount());
    }

    @Test
    void contribute_exceedingTarget_shouldThrowBusinessException() {
        goal.setCurrentAmount(new BigDecimal("9000.00"));
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));

        assertThrows(BusinessException.class, () -> goalService.contribute(1L,
                new GoalContributionRequest(new BigDecimal("2000.00"))));
    }

    @Test
    void findById_notFound_shouldThrowResourceNotFoundException() {
        when(goalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> goalService.findById(99L));
    }

    @Test
    void create_shouldPersistGoalWithZeroCurrentAmount() {
        User user = goal.getUser();
        GoalRequest request = new GoalRequest(
                "Viagem", new BigDecimal("5000.00"), null, user.getId());

        when(userService.findEntity(user.getId())).thenReturn(user);
        when(goalRepository.save(any(Goal.class))).thenAnswer(inv -> inv.getArgument(0));

        GoalResponse response = goalService.create(request);

        assertEquals(0, response.currentAmount().compareTo(BigDecimal.ZERO));
        verify(goalRepository).save(any(Goal.class));
    }
}
