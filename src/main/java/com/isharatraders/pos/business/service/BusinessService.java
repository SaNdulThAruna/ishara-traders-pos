package com.isharatraders.pos.business.service;

import com.isharatraders.pos.business.dto.BusinessResponse;
import com.isharatraders.pos.business.dto.CreateBusinessRequest;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.mapper.BusinessMapper;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BusinessService {

    private final BusinessRepository businessRepository;

    public BusinessResponse createBusiness(CreateBusinessRequest request) {

        Business business = BusinessMapper.toEntity(request);
        Business savedBusiness = businessRepository.save(business);
        return BusinessMapper.toResponse(savedBusiness);

    }

    @Transactional(readOnly = true)
    public BusinessResponse getBusinessId(UUID id) {

        Business business = businessRepository.findById(id).
                orElseThrow(
                        () -> new ResourceNotFoundException("Business not found with ID: " + id)
                );

        return BusinessMapper.toResponse(business);
    }


    @Transactional(readOnly = true)
    public List<BusinessResponse> getAllBusinesses() {
        return businessRepository.findAll()
                .stream()
                .map(BusinessMapper::toResponse)
                .toList();
    }

}
