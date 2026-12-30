package com.isharatraders.pos.customer.credit.entity;


import com.isharatraders.pos.sale.entity.Sale;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "customer_credit_payment_allocations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_credit_payment_allocations_payment_sale",
                        columnNames = {"credit_payment_id", "sale_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_credit_payment_allocations_sale",
                        columnList = "sale_id"
                )
        }
)
public class CustomerCreditPaymentAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "credit_payment_id", nullable = false)
    private CustomerCreditPayment creditPayment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @Column(name = "allocated_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal allocatedAmount = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

}
