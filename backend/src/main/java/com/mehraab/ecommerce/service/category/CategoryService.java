package com.mehraab.ecommerce.service.category;

import com.mehraab.ecommerce.dto.request.category.CategoryRequest;
import com.mehraab.ecommerce.dto.response.category.CategoryResponse;
import java.util.List;

public interface CategoryService {
    List<CategoryResponse> list();
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(Long id, CategoryRequest request);
    void delete(Long id);
}
