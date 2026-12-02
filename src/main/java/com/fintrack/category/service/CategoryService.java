package com.fintrack.category.service;

import com.fintrack.category.dto.CategoryRequest;
import com.fintrack.category.dto.CategoryResponse;
import com.fintrack.category.entity.Category;
import com.fintrack.category.repository.CategoryRepository;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.common.exception.BusinessException;
import com.fintrack.common.exception.ResourceNotFoundException;
import com.fintrack.user.entity.User;
import com.fintrack.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public CategoryService(CategoryRepository categoryRepository, UserService userService) {
        this.categoryRepository = categoryRepository;
        this.userService = userService;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        User user = userService.findEntity(request.userId());

        if (categoryRepository.existsByUserIdAndName(request.userId(), request.name())) {
            throw new BusinessException("Já existe uma categoria com este nome para o usuário");
        }

        Category category = new Category(request.name(), request.type(), user);
        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CategoryResponse> findByUserId(Long userId) {
        return categoryRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CategoryResponse> findByUserIdAndType(Long userId, TransactionType type) {
        return categoryRepository.findByUserIdAndType(userId, type).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findEntity(id);
        User user = userService.findEntity(request.userId());

        categoryRepository.findByUserIdAndName(request.userId(), request.name())
                .stream()
                .filter(existing -> !existing.getId().equals(id))
                .findFirst()
                .ifPresent(existing -> {
                    throw new BusinessException("Já existe uma categoria com este nome para o usuário");
                });

        category.setName(request.name());
        category.setType(request.type());
        category.setUser(user);

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        categoryRepository.delete(findEntity(id));
    }

    public Category findEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada: " + id));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType(),
                category.getUser().getId());
    }
}
