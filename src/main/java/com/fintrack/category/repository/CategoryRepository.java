package com.fintrack.category.repository;

import com.fintrack.category.entity.Category;
import com.fintrack.common.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUserId(Long userId);

    List<Category> findByUserIdAndType(Long userId, TransactionType type);

    boolean existsByUserIdAndName(Long userId, String name);

    Optional<Category> findByUserIdAndName(Long userId, String name);
}
