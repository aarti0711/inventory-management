package com.inventory.management.service;

import com.inventory.management.dto.SupplierDto;

import java.util.List;

public interface SupplierService {
    SupplierDto.Response create(SupplierDto.Request request);
    SupplierDto.Response getById(Long id);
    List<SupplierDto.Response> getAll();
    SupplierDto.Response update(Long id, SupplierDto.Request request);
    void delete(Long id);
}
