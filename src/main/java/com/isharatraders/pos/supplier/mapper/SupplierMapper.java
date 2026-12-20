package com.isharatraders.pos.supplier.mapper;

import com.isharatraders.pos.supplier.dto.CreateSupplierRequest;
import com.isharatraders.pos.supplier.dto.SupplierResponse;
import com.isharatraders.pos.supplier.dto.UpdateSupplierRequest;
import com.isharatraders.pos.supplier.entity.Supplier;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper {

    public Supplier toEntity(CreateSupplierRequest request) {

        Supplier supplier = new Supplier();

        supplier.setSupplierCode(request.supplierCode());
        supplier.setName(request.name());
        supplier.setContactPerson(request.contactPerson());
        supplier.setPhone(request.phone());
        supplier.setEmail(request.email());
        supplier.setAddress(request.address());

        return supplier;

    }

    public SupplierResponse toResponse(Supplier supplier) {

        return new SupplierResponse(
                supplier.getId(),
                supplier.getBusiness().getId(),
                supplier.getSupplierCode(),
                supplier.getName(),
                supplier.getContactPerson(),
                supplier.getPhone(),
                supplier.getEmail(),
                supplier.getAddress(),
                supplier.isActive(),
                supplier.getCreatedAt(),
                supplier.getUpdatedAt()
        );
    }

    public void updateEntity(
            Supplier supplier,
            UpdateSupplierRequest request
    ) {
        supplier.setName(request.name().trim());
        supplier.setContactPerson(request.contactPerson());
        supplier.setPhone(request.phone());
        supplier.setEmail(request.email());
        supplier.setAddress(request.address());
    }
}
