package com.isharatraders.pos.business.repository;

import com.isharatraders.pos.business.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BusinessRepository extends JpaRepository<Business, UUID> {

}
