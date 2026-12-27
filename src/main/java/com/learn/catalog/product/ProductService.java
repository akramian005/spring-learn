package com.learn.catalog.product;

import com.learn.catalog.category.Category;
import com.learn.catalog.category.CategoryRepository;
import com.learn.catalog.common.exception.ConflictException;
import com.learn.catalog.common.exception.NotFoundException;
import com.learn.catalog.common.web.PageResponse;
import com.learn.catalog.product.dto.ProductRequest;
import com.learn.catalog.product.dto.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public PageResponse<ProductResponse> getAll(Long categoryId, Pageable pageable) {
        Page<Product> products = categoryId == null
                ? productRepository.findAll(pageable)
                : productRepository.findAllByCategoryId(categoryId, pageable);
        return PageResponse.from(products.map(ProductResponse::from));
    }

    public ProductResponse getById(Long id) {
        return ProductResponse.from(findProductOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new ConflictException("Product with sku '%s' already exists".formatted(request.sku()));
        }
        Category category = findCategoryOrThrow(request.categoryId());
        Product product = new Product(request.sku(), request.name(), request.price(), category);
        product.setDescription(request.description());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProductOrThrow(id);
        if (productRepository.existsBySkuAndIdNot(request.sku(), id)) {
            throw new ConflictException("Product with sku '%s' already exists".formatted(request.sku()));
        }
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(findCategoryOrThrow(request.categoryId()));
        // UPDATE уходит в базу сейчас, а не при commit — и Hibernate успевает проставить updatedAt до маппинга
        productRepository.flush();
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findProductOrThrow(id);
        productRepository.delete(product);
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product", id));
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
    }
}
