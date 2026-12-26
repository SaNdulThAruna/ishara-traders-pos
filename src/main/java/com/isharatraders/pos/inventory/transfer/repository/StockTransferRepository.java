package com.isharatraders.pos.inventory.transfer.repository;

import com.isharatraders.pos.inventory.transfer.entity.StockTransfer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface StockTransferRepository extends JpaRepository<StockTransfer, UUID> {

    boolean existsByBusinessIdAndTransferNumber(
            UUID businessId,
            String transferNumber
    );

    Optional<StockTransfer> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT transfer
            FROM StockTransfer transfer
            WHERE transfer.id = :transferId
              AND transfer.business.id = :businessId
            """)
    Optional<StockTransfer> findByIdAndBusinessIdForUpdate(
            @Param("transferId") UUID transferId,
            @Param("businessId") UUID businessId
    );

}
