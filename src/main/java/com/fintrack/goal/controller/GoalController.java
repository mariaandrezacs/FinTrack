package com.fintrack.goal.controller;

import com.fintrack.goal.dto.GoalContributionRequest;
import com.fintrack.goal.dto.GoalRequest;
import com.fintrack.goal.dto.GoalResponse;
import com.fintrack.goal.service.GoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@Tag(name = "Goals", description = "Gestão de metas financeiras")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @PostMapping
    @Operation(summary = "Criar meta")
    public ResponseEntity<GoalResponse> create(@Valid @RequestBody GoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goalService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar metas (filtro opcional: userId)")
    public List<GoalResponse> findAll(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return goalService.findByUserId(userId);
        }
        return goalService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar meta por ID")
    public GoalResponse findById(@PathVariable Long id) {
        return goalService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar meta")
    public GoalResponse update(@PathVariable Long id, @Valid @RequestBody GoalRequest request) {
        return goalService.update(id, request);
    }

    @PatchMapping("/{id}/contributions")
    @Operation(summary = "Adicionar contribuição à meta")
    public GoalResponse contribute(@PathVariable Long id,
                                   @Valid @RequestBody GoalContributionRequest request) {
        return goalService.contribute(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir meta")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        goalService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
