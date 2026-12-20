package com.isharatraders.pos.supplier.service;

import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.supplier.dto.CreateSupplierRequest;
import com.isharatraders.pos.supplier.dto.SupplierResponse;
import com.isharatraders.pos.supplier.dto.UpdateSupplierRequest;
import com.isharatraders.pos.supplier.entity.Supplier;
import com.isharatraders.pos.supplier.mapper.SupplierMapper;
import com.isharatraders.pos.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final BusinessRepository businessRepository;
    private final SupplierMapper supplierMapper;

    public SupplierResponse createSupplier(
            UUID businessId,
            CreateSupplierRequest request
    ) {

        Business business = businessRepository.findById(businessId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Business with id " + businessId + " not found")
                );

        String supplierCode = request.supplierCode().trim().toUpperCase();

        if (supplierRepository.existsByBusinessIdAndSupplierCode(
                businessId,
                supplierCode
        )) {
            throw new BusinessException("Supplier code already exists for this business: " + supplierCode);
        }

        Supplier supplier = supplierMapper.toEntity(request);
        supplier.setSupplierCode(supplierCode);
        supplier.setBusiness(business);

        return supplierMapper.toResponse(supplierRepository.saveAndFlush(supplier));
    }

    @Transactional(readOnly = true)
    public SupplierResponse getSupplier(UUID id, UUID businessId) {
        Supplier supplier = supplierRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Supplier with id " + id + " not found")
                );

        return supplierMapper.toResponse(supplier);
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> getAllSuppliers(UUID businessId) {

        if (!businessRepository.existsById(businessId)) {
            throw new ResourceNotFoundException("Business with id " + businessId + " not found");
        }

        return supplierRepository
                .findAllByBusinessIdOrderByNameAsc(businessId)
                .stream()
                .map(supplierMapper::toResponse)
                .toList();
    }


    public SupplierResponse updateSupplier(
            UUID id,
            UUID businessId,
            UpdateSupplierRequest request
    ) {

        Supplier supplier = supplierRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Supplier with id " + id + " not found"
                        )
                );

        supplierMapper.updateEntity(supplier, request);

        Supplier updatedSupplier = supplierRepository.saveAndFlush(supplier);

        return supplierMapper.toResponse(updatedSupplier);

    }
}
