package com.financeapp.category;

import com.financeapp.transaction.TransactionRepository;
import com.financeapp.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public List<CategoryResponse> findAll(User user, CategoryMapper mapper) {
        return mapper.toResponseList(categoryRepository.findAllByUser(user));
    }

    public CategoryResponse findById(UUID id, User user, CategoryMapper mapper) {
        return mapper.toResponse(findByIdAndUser(id, user));
    }

    public CategoryResponse create(CategoryRequest request, User user, CategoryMapper mapper) {
        Category category = new Category();
        category.setName(request.name());
        category.setUser(user);
        return mapper.toResponse(categoryRepository.save(category));
    }

    public CategoryResponse update(UUID id, CategoryRequest request, User user, CategoryMapper mapper) {
        Category category = findByIdAndUser(id, user);
        category.setName(request.name());
        return mapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(UUID id, User user) {
        Category category = findByIdAndUser(id, user);

        if (category.isDefault()) {
            throw new IllegalArgumentException("Default category cannot be deleted");
        }

        Category defaultCategory = categoryRepository.findByUserAndIsDefaultTrue(user)
                .orElseThrow(() -> new EntityNotFoundException("Default category not found"));

        transactionRepository.updateCategory(category, defaultCategory);
        categoryRepository.delete(category);
    }

    public void createDefaultCategory(User user) {
        Category category = new Category();
        category.setName("Uncategorized");
        category.setDefault(true);
        category.setUser(user);
        categoryRepository.save(category);
    }

    private Category findByIdAndUser(UUID id, User user) {
        return categoryRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
    }
}