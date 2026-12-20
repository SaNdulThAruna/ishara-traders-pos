package com.isharatraders.pos.business.mapper;

import com.isharatraders.pos.business.dto.BusinessResponse;
import com.isharatraders.pos.business.dto.CreateBusinessRequest;
import com.isharatraders.pos.business.entity.Business;

public final class BusinessMapper {

    private BusinessMapper() {
    }

    public static Business toEntity(CreateBusinessRequest request) {

        Business business = new Business();

        business.setName(request.getName());
        business.setRegistrationNumber(request.getRegistrationNumber());
        business.setPhone(request.getPhone());
        business.setEmail(request.getEmail());
        business.setAddress(request.getAddress());
        business.setCurrency(request.getCurrency());

        return business;
    }

    public static BusinessResponse toResponse(Business business) {
        BusinessResponse response = new BusinessResponse();

        response.setId(business.getId());
        response.setName(business.getName());
        response.setRegistrationNumber(business.getRegistrationNumber());
        response.setPhone(business.getPhone());
        response.setEmail(business.getEmail());
        response.setAddress(business.getAddress());
        response.setCurrency(business.getCurrency());
        response.setActive(business.isActive());
        response.setCreatedAt(business.getCreatedAt());
        response.setUpdatedAt(business.getUpdatedAt());

        return response;
    }

}
