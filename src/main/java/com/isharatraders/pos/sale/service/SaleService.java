package com.isharatraders.pos.sale.service;

import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.common.util.MoneyUtils;
import com.isharatraders.pos.customer.entity.Customer;
import com.isharatraders.pos.customer.repository.CustomerRepository;
import com.isharatraders.pos.inventory.dto.FifoBatchAllocation;
import com.isharatraders.pos.inventory.dto.FifoDeductionResult;
import com.isharatraders.pos.inventory.entity.Inventory;
import com.isharatraders.pos.inventory.entity.StockMovement;
import com.isharatraders.pos.inventory.entity.StockMovementType;
import com.isharatraders.pos.inventory.repository.InventoryBatchRepository;
import com.isharatraders.pos.inventory.repository.InventoryRepository;
import com.isharatraders.pos.inventory.repository.StockMovementRepository;
import com.isharatraders.pos.inventory.service.InventoryBatchService;
import com.isharatraders.pos.product.entity.Product;
import com.isharatraders.pos.product.repository.ProductRepository;
import com.isharatraders.pos.sale.dto.*;
import com.isharatraders.pos.sale.entity.Sale;
import com.isharatraders.pos.sale.entity.SaleItem;
import com.isharatraders.pos.sale.entity.SaleItemBatch;
import com.isharatraders.pos.sale.mapper.SaleMapper;
import com.isharatraders.pos.sale.repository.SaleItemBatchRepository;
import com.isharatraders.pos.sale.repository.SaleItemRepository;
import com.isharatraders.pos.sale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SaleService {

    private static final BigDecimal ZERO = MoneyUtils.ZERO;

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final InventoryBatchService inventoryBatchService;
    private final InventoryBatchRepository inventoryBatchRepository;
    private final SaleItemBatchRepository saleItemBatchRepository;
    private final SaleMapper saleMapper;

    @Transactional
    public SaleResponse createSale(
            UUID businessId,
            CreateSaleRequest request
    ) {

        // 1. Validate business
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Business not found with ID: " + businessId
                ));

        // 2. Validate branch belongs to business
        Branch branch = branchRepository
                .findByIdAndBusiness_Id(request.branchId(), businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with ID: " + request.branchId()
                ));

        // 3. Validate payment type
        String paymentType = request.paymentType()
                .trim()
                .toUpperCase();

        if (!List.of("CASH", "CARD", "CREDIT").contains(paymentType)) {
            throw new BusinessException(
                    "Invalid payment type. Allowed values: CASH, CARD, CREDIT"
            );
        }

        // 4. Validate paid amount
        BigDecimal paidAmount = request.paidAmount();

        if (paidAmount == null || paidAmount.compareTo(ZERO) < 0) {
            throw new BusinessException(
                    "Paid amount cannot be negative"
            );
        }

        paidAmount = MoneyUtils.roundMoney(paidAmount);

        // 5. Validate customer for credit sales
        Customer customer = null;

        if (request.customerId() != null) {
            customer = customerRepository
                    .findByIdAndBusinessIdForUpdate(
                            request.customerId(),
                            businessId
                    )
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Customer not found with ID: "
                                    + request.customerId()
                    ));
        }

        if ("CREDIT".equals(paymentType) && customer == null) {
            throw new BusinessException(
                    "A customer is required for credit sales"
            );
        }

        // 6. Calculate sale items
        BigDecimal subtotal = ZERO;
        BigDecimal itemDiscountTotal = ZERO;

        List<SaleItem> saleItems = new ArrayList<>();

        for (SaleItemRequest itemRequest : request.items()) {

            // Validate product
            Product product = productRepository
                    .findByIdAndBusinessId(
                            itemRequest.productId(),
                            businessId
                    )
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with ID: "
                                    + itemRequest.productId()
                    ));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new BusinessException(
                        "Product is inactive: " + product.getNameEnglish()
                );
            }

            BigDecimal quantity = itemRequest.quantity();

            if (quantity == null || quantity.compareTo(ZERO) <= 0) {
                throw new BusinessException(
                        "Product quantity must be greater than zero"
                );
            }

            // Select selling price
            BigDecimal unitPrice = selectSellingPrice(
                    product,
                    quantity
            );

            BigDecimal itemDiscount =
                    itemRequest.discountAmount() == null
                            ? ZERO
                            : MoneyUtils.roundMoney(itemRequest.discountAmount());

            if (itemDiscount.compareTo(ZERO) < 0) {
                throw new BusinessException(
                        "Item discount cannot be negative"
                );
            }

            BigDecimal grossAmount = MoneyUtils.calculateLineAmount(unitPrice, quantity);

            if (itemDiscount.compareTo(grossAmount) > 0) {
                throw new BusinessException(
                        "Item discount cannot exceed item amount"
                );
            }

            BigDecimal itemTotal =
                    MoneyUtils.roundMoney(
                            grossAmount.subtract(itemDiscount)
                    );

            // Create SaleItem
            SaleItem saleItem = new SaleItem();

            saleItem.setProduct(product);
            saleItem.setProductName(product.getNameEnglish());
            saleItem.setProductSku(product.getSku());
            saleItem.setProductBarcode(product.getBarcode());
            saleItem.setQuantity(quantity);
            saleItem.setUnitPrice(unitPrice);
            saleItem.setDiscountAmount(itemDiscount);
            saleItem.setTotalAmount(itemTotal);

            saleItems.add(saleItem);

            subtotal = subtotal.add(grossAmount);
            itemDiscountTotal = itemDiscountTotal.add(itemDiscount);
        }

        // 7. Calculate final totals
        BigDecimal requestedDiscount =
                request.discountAmount() == null
                        ? ZERO
                        : MoneyUtils.roundMoney(request.discountAmount());

        if (requestedDiscount.compareTo(ZERO) < 0) {
            throw new BusinessException(
                    "Sale discount cannot be negative"
            );
        }

        BigDecimal totalDiscount =
                itemDiscountTotal.add(requestedDiscount);

        if (totalDiscount.compareTo(subtotal) > 0) {
            throw new BusinessException(
                    "Total discount cannot exceed subtotal"
            );
        }

        BigDecimal taxAmount = ZERO;

        BigDecimal totalAmount =
                MoneyUtils.roundMoney(
                        subtotal.subtract(totalDiscount)
                                .add(taxAmount)
                );

        BigDecimal changeAmount =
                paidAmount.compareTo(totalAmount) > 0
                        ? MoneyUtils.roundMoney(
                        paidAmount.subtract(totalAmount)
                )
                        : ZERO;

        BigDecimal balanceDue =
                totalAmount.compareTo(paidAmount) > 0
                        ? MoneyUtils.roundMoney(
                        totalAmount.subtract(paidAmount)
                )
                        : ZERO;

        // 8. Validate credit limit
        if (balanceDue.compareTo(ZERO) > 0) {

            if (customer == null) {
                throw new BusinessException(
                        "A customer is required for unpaid sales"
                );
            }

            if (!Boolean.TRUE.equals(customer.isCreditEnabled())) {
                throw new BusinessException(
                        "Credit is not enabled for this customer"
                );
            }

            BigDecimal outstandingBalance =
                    customer.getOutstandingBalance() == null
                            ? ZERO
                            : customer.getOutstandingBalance();

            BigDecimal creditLimit =
                    customer.getCreditLimit() == null
                            ? ZERO
                            : customer.getCreditLimit();

            BigDecimal newOutstandingBalance =
                    MoneyUtils.roundMoney(
                            outstandingBalance.add(balanceDue)
                    );

            if (newOutstandingBalance.compareTo(creditLimit) > 0) {
                throw new BusinessException(
                        "Customer credit limit exceeded"
                );
            }

            customer.setOutstandingBalance(newOutstandingBalance);

            customerRepository.save(customer);
        }

        // 9. Create Sale
        Sale sale = new Sale();

        sale.setBusiness(business);
        sale.setBranch(branch);
        sale.setCustomer(customer);

        sale.setSaleNumber(
                "SALE-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase()
        );

        sale.setPaymentType(paymentType);
        sale.setSubtotal(subtotal);
        sale.setDiscountAmount(totalDiscount);
        sale.setTaxAmount(taxAmount);
        sale.setTotalAmount(totalAmount);
        sale.setPaidAmount(paidAmount);
        sale.setChangeAmount(changeAmount);
        sale.setBalanceDue(balanceDue);
        sale.setStatus("COMPLETED");
        sale.setNotes(request.notes());

        Sale savedSale = saleRepository.save(sale);

        // 10. Save sale items
        for (SaleItem saleItem : saleItems) {
            saleItem.setSale(savedSale);
        }

        List<SaleItem> savedItems =
                saleItemRepository.saveAll(saleItems);

        // 11. Lock all required inventories in a consistent order
        Map<UUID, Inventory> lockedInventories =
                lockInventoriesForSale(
                        businessId,
                        branch.getId(),
                        savedItems
                );

        // 12. Deduct inventory and create stock movements
        for (SaleItem saleItem : savedItems) {

            Product product = saleItem.getProduct();
            BigDecimal quantity = saleItem.getQuantity();

            // Retrieve the already locked inventory
            Inventory inventory =
                    lockedInventories.get(product.getId());

            BigDecimal quantityBefore = inventory.getQuantity();

            if (quantityBefore.compareTo(quantity) < 0) {
                throw new BusinessException(
                        "Insufficient stock for product: "
                                + product.getNameEnglish()
                );
            }


            // Deduct inventory batches and calculate actual FIFO cost
            FifoDeductionResult fifoResult =
                    inventoryBatchService.deductStockFIFO(
                            businessId,
                            branch.getId(),
                            product.getId(),
                            quantity
                    );

            // Verify that allocated quantity matches the sold quantity
            if (fifoResult.totalQuantity().compareTo(quantity) != 0) {
                throw new BusinessException(
                        "FIFO allocation quantity mismatch for product: "
                                + product.getNameEnglish()
                );
            }

            // Store weighted average unit cost
            saleItem.setUnitCost(
                    fifoResult.averageUnitCost()
            );

            // Store exact FIFO total cost
            saleItem.setTotalCost(
                    fifoResult.totalCost()
            );

            // Persist historical batch allocations
            saveSaleItemBatchAllocations(saleItem, fifoResult);


            BigDecimal quantityAfter =
                    quantityBefore.subtract(quantity);

            // Hibernate dirty checking persists inventory changes
            inventory.setQuantity(quantityAfter);

            // Create stock movement
            StockMovement movement = new StockMovement();

            movement.setBusiness(business);
            movement.setBranch(branch);
            movement.setProduct(product);
            movement.setInventory(inventory);

            movement.setMovementType(StockMovementType.STOCK_OUT);

            movement.setQuantity(quantity);
            movement.setQuantityBefore(quantityBefore);
            movement.setQuantityAfter(quantityAfter);

            movement.setReferenceType("SALE");
            movement.setReferenceId(savedSale.getId());

            movement.setReason("Stock deducted for sale");
            movement.setNotes(
                    "Sale Number: " + savedSale.getSaleNumber()
            );

            stockMovementRepository.save(movement);
        }

        // Synchronize pending changes before mapping the response
        saleRepository.flush();

        // Return sale response
        List<SaleItemResponse> itemResponses =
                savedItems.stream()
                        .map(saleMapper::toItemResponse)
                        .toList();

        return saleMapper.toResponse(
                savedSale,
                itemResponses
        );
    }


    private Map<UUID, Inventory> lockInventoriesForSale(
            UUID businessId,
            UUID branchId,
            List<SaleItem> saleItems
    ) {
        // Extract unique product IDs
        List<UUID> productIds = saleItems.stream()
                .map(saleItem -> saleItem.getProduct().getId())
                .distinct()
                .toList();

        // Acquire inventory locks in consistent database order
        List<Inventory> lockedInventories =
                inventoryRepository.findAllForUpdateInProductOrder(
                        businessId,
                        branchId,
                        productIds
                );

        // Create a lookup map using product IDs
        Map<UUID, Inventory> inventoryMap =
                lockedInventories.stream()
                        .collect(Collectors.toMap(
                                inventory -> inventory.getProduct().getId(),
                                Function.identity()
                        ));

        // Validate that every product has an inventory record
        for (SaleItem saleItem : saleItems) {

            Product product = saleItem.getProduct();

            if (!inventoryMap.containsKey(product.getId())) {
                throw new BusinessException(
                        "Inventory not found for product: "
                                + product.getNameEnglish()
                );
            }
        }

        return inventoryMap;
    }

    private void saveSaleItemBatchAllocations(
            SaleItem saleItem,
            FifoDeductionResult fifoResult
    ) {
        List<SaleItemBatch> saleItemBatches = new ArrayList<>();

        for (FifoBatchAllocation allocation : fifoResult.allocations()) {

            SaleItemBatch saleItemBatch = new SaleItemBatch();

            saleItemBatch.setSaleItem(saleItem);

            saleItemBatch.setInventoryBatch(
                    inventoryBatchRepository.getReferenceById(
                            allocation.inventoryBatchId()
                    )
            );

            saleItemBatch.setQuantity(
                    allocation.quantity()
            );

            saleItemBatch.setUnitCost(
                    allocation.unitCost()
            );

            saleItemBatches.add(saleItemBatch);
        }

        saleItemBatchRepository.saveAll(saleItemBatches);
    }

    private BigDecimal selectSellingPrice(
            Product product,
            BigDecimal quantity
    ) {

        // Wholesale price applies to quantity >= 3
        // except weight-based products.
        if (quantity.compareTo(BigDecimal.valueOf(3)) >= 0
                && product.getWholesalePrice() != null
                && !isWeightBasedProduct(product)) {

            return product.getWholesalePrice();
        }

        // Our Price is the default selling price.
        if (product.getOurPrice() != null) {
            return product.getOurPrice();
        }

        // Fallback to Retail Price.
        return product.getRetailPrice();
    }

    private boolean isWeightBasedProduct(Product product) {

        if (product.getUnit() == null) {
            return false;
        }

        String unit = product.getUnit()
                .trim()
                .toUpperCase();

        return List.of(
                "KG",
                "G",
                "GRAM",
                "GRAMS",
                "L",
                "ML"
        ).contains(unit);
    }


    @Transactional(readOnly = true)
    public SaleResponse getSaleById(UUID businessId, UUID saleId) {

        Sale sale = saleRepository
                .findByIdAndBusinessId(saleId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Sale not found with ID: " + saleId
                ));

        List<SaleItem> saleItems =
                saleItemRepository.findAllBySaleIdOrderByCreatedAtAsc(
                        sale.getId()
                );

        List<SaleItemResponse> itemResponses =
                saleItems.stream()
                        .map(saleMapper::toItemResponse)
                        .toList();

        return saleMapper.toResponse(
                sale,
                itemResponses
        );
    }


    @Transactional(readOnly = true)
    public Page<SaleHistoryResponse> getSaleHistory(
            UUID businessId,
            Pageable pageable
    ) {
        return saleRepository
                .findAllByBusinessId(businessId, pageable)
                .map(sale -> new SaleHistoryResponse(
                        sale.getId(),
                        sale.getBranch().getId(),
                        sale.getCustomer() != null
                                ? sale.getCustomer().getId()
                                : null,
                        sale.getSaleNumber(),
                        sale.getPaymentType(),
                        sale.getSubtotal(),
                        sale.getDiscountAmount(),
                        sale.getTaxAmount(),
                        sale.getTotalAmount(),
                        sale.getPaidAmount(),
                        sale.getChangeAmount(),
                        sale.getBalanceDue(),
                        sale.getStatus(),
                        sale.getCreatedAt()
                ));
    }

    @Transactional(readOnly = true)
    public Page<SaleHistoryResponse> getBranchSaleHistory(
            UUID businessId,
            UUID branchId,
            Pageable pageable
    ) {
        return saleRepository
                .findAllByBranchIdAndBusinessId(branchId, businessId, pageable)
                .map(sale -> new SaleHistoryResponse(
                        sale.getId(),
                        sale.getBranch().getId(),
                        sale.getCustomer() != null ? sale.getCustomer().getId() : null,
                        sale.getSaleNumber(),
                        sale.getPaymentType(),
                        sale.getSubtotal(),
                        sale.getDiscountAmount(),
                        sale.getTaxAmount(),
                        sale.getTotalAmount(),
                        sale.getPaidAmount(),
                        sale.getChangeAmount(),
                        sale.getBalanceDue(),
                        sale.getStatus(),
                        sale.getCreatedAt()
                ));
    }

    @Transactional(readOnly = true)
    public Page<SaleHistoryResponse> getFilteredSaleHistory(
            UUID businessId,
            OffsetDateTime fromDate,
            OffsetDateTime toDate,
            String paymentType,
            String status,
            Pageable pageable
    ) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new BusinessException(
                    "From date cannot be after to date"
            );
        }

        if (paymentType != null) {
            paymentType = paymentType.trim().toUpperCase();

            if (!List.of("CASH", "CARD", "CREDIT").contains(paymentType)) {
                throw new BusinessException(
                        "Invalid payment type. Allowed values: CASH, CARD, CREDIT"
                );
            }
        }

        if (status != null) {
            status = status.trim().toUpperCase();

            if (status.isBlank()) {
                status = null;
            }
        }

        return saleRepository.findSalesWithFilters(
                businessId,
                fromDate,
                toDate,
                paymentType,
                status,
                pageable
        ).map(sale -> new SaleHistoryResponse(
                sale.getId(),
                sale.getBranch().getId(),
                sale.getCustomer() != null ? sale.getCustomer().getId() : null,
                sale.getSaleNumber(),
                sale.getPaymentType(),
                sale.getSubtotal(),
                sale.getDiscountAmount(),
                sale.getTaxAmount(),
                sale.getTotalAmount(),
                sale.getPaidAmount(),
                sale.getChangeAmount(),
                sale.getBalanceDue(),
                sale.getStatus(),
                sale.getCreatedAt()
        ));
    }
}
