package com.inventory.management.service;

import com.inventory.management.dto.CategoryDto;

import java.util.List;

public interface CategoryService {
    CategoryDto.Response create(CategoryDto.Request request);
    CategoryDto.Response getById(Long id);
    List<CategoryDto.Response> getAll();
    CategoryDto.Response update(Long id, CategoryDto.Request request);
    void delete(Long id);
}
