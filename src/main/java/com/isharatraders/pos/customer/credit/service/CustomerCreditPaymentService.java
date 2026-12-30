package com.isharatraders.pos.customer.credit.service;

import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.customer.credit.dto.CreateCustomerCreditPaymentRequest;
import com.isharatraders.pos.customer.credit.dto.CustomerCreditPaymentAllocationResponse;
import com.isharatraders.pos.customer.credit.dto.CustomerCreditPaymentResponse;
import com.isharatraders.pos.customer.credit.dto.CustomerCreditStatementEntryResponse;
import com.isharatraders.pos.customer.credit.entity.CustomerCreditPayment;
import com.isharatraders.pos.customer.credit.entity.CustomerCreditPaymentAllocation;
import com.isharatraders.pos.customer.credit.exception.CustomerCreditPaymentException;
import com.isharatraders.pos.customer.credit.mapper.CustomerCreditPaymentAllocationMapper;
import com.isharatraders.pos.customer.credit.mapper.CustomerCreditPaymentMapper;
import com.isharatraders.pos.customer.credit.repository.CustomerCreditPaymentAllocationRepository;
import com.isharatraders.pos.customer.credit.repository.CustomerCreditPaymentRepository;
import com.isharatraders.pos.customer.entity.Customer;
import com.isharatraders.pos.customer.repository.CustomerRepository;
import com.isharatraders.pos.sale.entity.Sale;
import com.isharatraders.pos.sale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerCreditPaymentService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final CustomerRepository customerRepository;
    private final SaleRepository saleRepository;
    private final CustomerCreditPaymentRepository customerCreditPaymentRepository;
    private final CustomerCreditPaymentAllocationRepository allocationRepository;
    private final CustomerCreditPaymentMapper paymentMapper;
    private final CustomerCreditPaymentAllocationMapper allocationMapper;

    @Transactional
    public CustomerCreditPaymentResponse createCreditPayment(
            CreateCustomerCreditPaymentRequest request
    ) {

        // 1. Validate payment amount
        BigDecimal amount = request.amount();

        if (amount == null || amount.compareTo(ZERO) <= 0) {
            throw new CustomerCreditPaymentException(
                    "Payment amount must be greater than zero"
            );
        }

        // 2. Validate business
        Business business = businessRepository.findById(request.businessId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Business not found with ID: " + request.businessId()
                ));

        // 3. Validate branch belongs to business
        Branch branch = branchRepository
                .findByIdAndBusiness_Id(
                        request.branchId(),
                        request.businessId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with ID: " + request.branchId()
                ));

        // 4. Lock customer row
        Customer customer = customerRepository
                .findByIdAndBusinessIdForUpdate(
                        request.customerId(),
                        request.businessId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + request.customerId()
                ));

        if (!customer.isCreditEnabled()) {
            throw new CustomerCreditPaymentException(
                    "Credit is not enabled for this customer"
            );
        }

        BigDecimal outstandingBalance =
                customer.getOutstandingBalance() == null
                        ? ZERO
                        : customer.getOutstandingBalance();

        if (outstandingBalance.compareTo(ZERO) <= 0) {
            throw new CustomerCreditPaymentException(
                    "Customer has no outstanding credit balance"
            );
        }

        if (amount.compareTo(outstandingBalance) > 0) {
            throw new CustomerCreditPaymentException(
                    "Payment amount cannot exceed customer outstanding balance"
            );
        }

        // 5. Validate payment method
        String paymentMethod = request.paymentMethod()
                .trim()
                .toUpperCase();

        if (!List.of("CASH", "CARD", "BANK_TRANSFER").contains(paymentMethod)) {
            throw new CustomerCreditPaymentException(
                    "Invalid payment method. Allowed values: CASH, CARD, BANK_TRANSFER"
            );
        }

        // 6. Retrieve unpaid credit sales in FIFO order
        List<Sale> unpaidSales = saleRepository.findUnpaidCreditSalesFifo(
                request.businessId(),
                request.branchId(),
                request.customerId()
        );

        BigDecimal availableBalance = unpaidSales.stream()
                .map(Sale::getBalanceDue)
                .reduce(ZERO, BigDecimal::add);

        if (availableBalance.compareTo(amount) < 0) {
            throw new CustomerCreditPaymentException(
                    "Insufficient unpaid credit sales in this branch to allocate payment"
            );
        }

        // 7. Create credit payment record
        CustomerCreditPayment payment = new CustomerCreditPayment();

        payment.setBusiness(business);
        payment.setBranch(branch);
        payment.setCustomer(customer);

        payment.setPaymentNumber(
                "CRP-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase()
        );

        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(amount);
        payment.setReferenceNumber(request.referenceNumber());
        payment.setNotes(request.notes());

        CustomerCreditPayment savedPayment =
                customerCreditPaymentRepository.saveAndFlush(payment);

        // 8. Allocate repayment to oldest unpaid sales first
        BigDecimal remainingAmount = amount;

        for (Sale sale : unpaidSales) {

            if (remainingAmount.compareTo(ZERO) <= 0) {
                break;
            }

            BigDecimal saleBalance = sale.getBalanceDue();

            BigDecimal allocatedAmount =
                    remainingAmount.compareTo(saleBalance) >= 0
                            ? saleBalance
                            : remainingAmount;

            // Update sale paid amount
            BigDecimal currentPaidAmount =
                    sale.getPaidAmount() == null
                            ? ZERO
                            : sale.getPaidAmount();

            sale.setPaidAmount(currentPaidAmount.add(allocatedAmount));

            // Update sale outstanding amount
            sale.setBalanceDue(saleBalance.subtract(allocatedAmount));

            saleRepository.save(sale);

            // Create allocation record
            CustomerCreditPaymentAllocation allocation =
                    new CustomerCreditPaymentAllocation();

            allocation.setCreditPayment(savedPayment);
            allocation.setSale(sale);
            allocation.setAllocatedAmount(allocatedAmount);

            allocationRepository.saveAndFlush(allocation);

            remainingAmount = remainingAmount.subtract(allocatedAmount);
        }

        // 9. Update customer outstanding balance
        customer.setOutstandingBalance(
                outstandingBalance.subtract(amount)
        );

        customerRepository.saveAndFlush(customer);

        // 10. Return response
        return paymentMapper.toResponse(savedPayment);
    }


    @Transactional(readOnly = true)
    public List<CustomerCreditPaymentResponse> getCustomerCreditPaymentHistory(
            UUID businessId,
            UUID customerId
    ) {
        List<CustomerCreditPayment> payments =
                customerCreditPaymentRepository
                        .findByBusinessIdAndCustomerIdOrderByCreatedAtDesc(
                                businessId,
                                customerId
                        );

        return payments.stream()
                .map(paymentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerCreditPaymentAllocationResponse> getPaymentAllocations(
            UUID paymentId
    ) {
        return allocationRepository.findByCreditPaymentId(paymentId)
                .stream()
                .map(allocationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerCreditStatementEntryResponse> getCustomerCreditStatement(
            UUID businessId,
            UUID branchId,
            UUID customerId
    ) {
        List<Sale> sales =
                saleRepository
                        .findByBusinessIdAndBranchIdAndCustomerIdAndPaymentTypeOrderByCreatedAtAsc(
                                businessId,
                                branchId,
                                customerId,
                                "CREDIT"
                        );

        List<CustomerCreditPayment> payments =
                customerCreditPaymentRepository
                        .findByBusinessIdAndBranchIdAndCustomerIdOrderByCreatedAtAsc(
                                businessId,
                                branchId,
                                customerId
                        );

        List<CustomerCreditStatementEntryResponse> entries = new ArrayList<>();

        // Credit sales: debit entries
        for (Sale sale : sales) {

            BigDecimal currentBalance =
                    sale.getBalanceDue() == null
                            ? ZERO
                            : sale.getBalanceDue();

            BigDecimal allocatedRepayments =
                    allocationRepository.findBySaleId(sale.getId())
                            .stream()
                            .map(CustomerCreditPaymentAllocation::getAllocatedAmount)
                            .reduce(ZERO, BigDecimal::add);

            BigDecimal originalCreditAmount =
                    currentBalance.add(allocatedRepayments);

            entries.add(
                    new CustomerCreditStatementEntryResponse(
                            sale.getCreatedAt(),
                            "CREDIT_SALE",
                            sale.getSaleNumber(),
                            "Credit sale",
                            originalCreditAmount,
                            ZERO,
                            ZERO
                    )
            );
        }

        // Repayments: credit entries
        for (CustomerCreditPayment payment : payments) {

            entries.add(
                    new CustomerCreditStatementEntryResponse(
                            payment.getCreatedAt(),
                            "REPAYMENT",
                            payment.getPaymentNumber(),
                            "Credit repayment - " + payment.getPaymentMethod(),
                            ZERO,
                            payment.getAmount(),
                            ZERO
                    )
            );
        }

        // Sort all transactions chronologically
        entries.sort(
                Comparator.comparing(
                        CustomerCreditStatementEntryResponse::transactionDate
                )
        );

        // Calculate running balance
        BigDecimal runningBalance = ZERO;

        List<CustomerCreditStatementEntryResponse> statement =
                new ArrayList<>();

        for (CustomerCreditStatementEntryResponse entry : entries) {

            runningBalance = runningBalance
                    .add(entry.debitAmount())
                    .subtract(entry.creditAmount());

            statement.add(
                    new CustomerCreditStatementEntryResponse(
                            entry.transactionDate(),
                            entry.transactionType(),
                            entry.referenceNumber(),
                            entry.description(),
                            entry.debitAmount(),
                            entry.creditAmount(),
                            runningBalance
                    )
            );
        }

        return statement;
    }

}
