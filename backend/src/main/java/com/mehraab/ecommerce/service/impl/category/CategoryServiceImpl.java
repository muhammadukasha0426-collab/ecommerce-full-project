package com.mehraab.ecommerce.service.impl.category;

import com.mehraab.ecommerce.dto.request.category.CategoryRequest;
import com.mehraab.ecommerce.dto.response.category.CategoryResponse;
import com.mehraab.ecommerce.entity.category.Category;
import com.mehraab.ecommerce.exception.ConflictException;
import com.mehraab.ecommerce.exception.ResourceNotFoundException;
import com.mehraab.ecommerce.repository.category.CategoryRepository;
import com.mehraab.ecommerce.service.category.CategoryService;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categoryRepository.findAllByDeletedAtIsNullOrderBySortOrderAscNameAsc()
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String slug = toSlug(request.slug() != null && !request.slug().isBlank() ? request.slug() : request.name());
        if (categoryRepository.existsBySlugIgnoreCaseAndDeletedAtIsNull(slug)) {
            throw new ConflictException("Category slug already exists: " + slug);
        }
        Category category = new Category();
        apply(category, request, slug);
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        String slug = toSlug(request.slug() != null && !request.slug().isBlank() ? request.slug() : request.name());
        if (!category.getSlug().equalsIgnoreCase(slug) && categoryRepository.existsBySlugIgnoreCaseAndDeletedAtIsNull(slug)) {
            throw new ConflictException("Category slug already exists: " + slug);
        }
        apply(category, request, slug);
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        category.markDeleted(clock.instant());
        categoryRepository.save(category);
    }

    private void apply(Category c, CategoryRequest r, String slug) {
        c.setParent(r.parentId() == null ? null : categoryRepository.findByIdAndDeletedAtIsNull(r.parentId())
                .orElseThrow(() -> new ResourceNotFoundException("Parent category", r.parentId())));
        c.setName(r.name().trim());
        c.setSlug(slug);
        c.setDescription(r.description());
        c.setSeoTitle(r.seoTitle());
        c.setSeoDescription(r.seoDescription());
        c.setSortOrder(r.sortOrder() == null ? 0 : r.sortOrder());
        c.setActive(r.active() == null || r.active());
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getParent() == null ? null : c.getParent().getId(),
                c.getName(), c.getSlug(), c.getDescription(), c.getSeoTitle(), c.getSeoDescription(),
                c.getSortOrder(), c.isActive());
    }

    private static String toSlug(String input) {
        return input.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
