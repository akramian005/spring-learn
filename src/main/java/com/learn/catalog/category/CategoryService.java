package com.learn.catalog.category;

import com.learn.catalog.category.dto.CategoryRequest;
import com.learn.catalog.category.dto.CategoryResponse;
import com.learn.catalog.common.exception.ConflictException;
import com.learn.catalog.common.exception.NotFoundException;
import com.learn.catalog.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse getById(Long id) {
        return CategoryResponse.from(findCategoryOrThrow(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        Category category = new Category(request.name());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findCategoryOrThrow(id);
        category.setName(request.name());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    public void delete(Long id) {
        Category category = findCategoryOrThrow(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new ConflictException("Category with id %d has products and cannot be deleted".formatted(id));
        }
        categoryRepository.delete(category);
    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category", id));
    }
}
