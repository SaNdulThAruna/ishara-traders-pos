package com.isharatraders.pos.purchaseorder.service;

import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.product.entity.Product;
import com.isharatraders.pos.product.repository.ProductRepository;
import com.isharatraders.pos.purchaseorder.dto.CreatePurchaseOrderItemRequest;
import com.isharatraders.pos.purchaseorder.dto.CreatePurchaseOrderRequest;
import com.isharatraders.pos.purchaseorder.dto.PurchaseOrderResponse;
import com.isharatraders.pos.purchaseorder.dto.UpdatePurchaseOrderRequest;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrder;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderItem;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderStatus;
import com.isharatraders.pos.purchaseorder.mapper.PurchaseOrderMapper;
import com.isharatraders.pos.purchaseorder.repository.PurchaseOrderRepository;
import com.isharatraders.pos.supplier.entity.Supplier;
import com.isharatraders.pos.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderMapper purchaseOrderMapper;

    @Transactional
    public PurchaseOrderResponse createPurchaseOrder(
            UUID businessId,
            CreatePurchaseOrderRequest request
    ) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Business with id " + businessId + " not found"
                ));

        Branch branch = branchRepository.findByIdAndBusiness_Id(
                        request.branchId(),
                        businessId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch with id " + request.branchId()
                                + " not found for this business"
                ));

        Supplier supplier = supplierRepository.findByIdAndBusinessId(
                        request.supplierId(),
                        businessId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier with id " + request.supplierId()
                                + " not found for this business"
                ));

        PurchaseOrder purchaseOrder = new PurchaseOrder();

        purchaseOrder.setBusiness(business);
        purchaseOrder.setBranch(branch);
        purchaseOrder.setSupplier(supplier);
        purchaseOrder.setStatus(PurchaseOrderStatus.DRAFT);
        purchaseOrder.setCurrency("LKR");
        purchaseOrder.setNotes(request.notes());
        purchaseOrder.setExpectedDeliveryDate(
                request.expectedDeliveryDate()
        );

        purchaseOrder.setPoNumber(generatePoNumber(businessId));

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CreatePurchaseOrderItemRequest itemRequest : request.items()) {

            Product product = productRepository.findByIdAndBusinessId(
                            itemRequest.productId(),
                            businessId
                    )
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product with id " + itemRequest.productId()
                                    + " not found for this business"
                    ));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new BusinessException(
                        "Inactive products cannot be added to a purchase order"
                );
            }

            BigDecimal quantity = itemRequest.quantity()
                    .setScale(3, RoundingMode.HALF_UP);

            BigDecimal unitCost = itemRequest.unitCost()
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal lineTotal = quantity
                    .multiply(unitCost)
                    .setScale(2, RoundingMode.HALF_UP);

            PurchaseOrderItem item = new PurchaseOrderItem();

            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitCost(unitCost);
            item.setLineTotal(lineTotal);
            item.setUnit(product.getUnit());
            item.setReceivedQuantity(BigDecimal.ZERO);

            purchaseOrder.addItem(item);

            subtotal = subtotal.add(lineTotal);
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        purchaseOrder.setSubtotal(subtotal);
        purchaseOrder.setTotalAmount(subtotal);

        PurchaseOrder savedPurchaseOrder =
                purchaseOrderRepository.saveAndFlush(purchaseOrder);

        return purchaseOrderMapper.toResponse(savedPurchaseOrder);
    }

    private String generatePoNumber(UUID businessId) {

        String poNumber;

        do {
            String datePart = OffsetDateTime.now()
                    .toLocalDate()
                    .toString()
                    .replace("-", "");

            String randomPart = UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

            poNumber = "PO-" + datePart + "-" + randomPart;

        } while (
                purchaseOrderRepository.existsByBusinessIdAndPoNumber(
                        businessId,
                        poNumber
                )
        );

        return poNumber;
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse getPurchaseOrderById(UUID businessId, UUID purchaseOrderId) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndBusinessId(purchaseOrderId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found with id: " + purchaseOrderId
                ));

        return purchaseOrderMapper.toResponse(purchaseOrder);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> getAllPurchaseOrders(UUID businessId) {
        List<PurchaseOrder> purchaseOrders =
                purchaseOrderRepository.findAllByBusinessIdOrderByCreatedAtDesc(businessId);

        return purchaseOrders
                .stream()
                .map(purchaseOrderMapper::toResponse)
                .toList();
    }

    @Transactional
    public PurchaseOrderResponse submitPurchaseOrder(
            UUID businessId,
            UUID purchaseOrderId
    ) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndBusinessIdForUpdate(purchaseOrderId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found with id: " + purchaseOrderId
                ));

        if (purchaseOrder.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new BusinessException(
                    "Only DRAFT purchase orders can be submitted."
            );
        }

        purchaseOrder.setStatus(PurchaseOrderStatus.SUBMITTED);
        purchaseOrder.setOrderedAt(OffsetDateTime.now());

        PurchaseOrder savedPurchaseOrder = purchaseOrderRepository.saveAndFlush(purchaseOrder);

        return purchaseOrderMapper.toResponse(savedPurchaseOrder);
    }

    @Transactional
    public PurchaseOrderResponse confirmPurchaseOrder(
            UUID businessId,
            UUID purchaseOrderId
    ) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndBusinessIdForUpdate(purchaseOrderId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found with id: " + purchaseOrderId
                ));

        if (purchaseOrder.getStatus() != PurchaseOrderStatus.SUBMITTED) {
            throw new BusinessException(
                    "Only SUBMITTED purchase orders can be confirmed."
            );
        }

        purchaseOrder.setStatus(PurchaseOrderStatus.CONFIRMED);

        PurchaseOrder savedPurchaseOrder = purchaseOrderRepository.saveAndFlush(purchaseOrder);

        return purchaseOrderMapper.toResponse(savedPurchaseOrder);
    }

    @Transactional
    public PurchaseOrderResponse cancelPurchaseOrder(
            UUID businessId,
            UUID purchaseOrderId
    ) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndBusinessIdForUpdate(purchaseOrderId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found with id: " + purchaseOrderId
                ));

        PurchaseOrderStatus currentStatus = purchaseOrder.getStatus();

        if (currentStatus != PurchaseOrderStatus.DRAFT
                && currentStatus != PurchaseOrderStatus.SUBMITTED
                && currentStatus != PurchaseOrderStatus.CONFIRMED) {
            throw new BusinessException(
                    "Purchase order cannot be cancelled from status: " + currentStatus
            );
        }

        purchaseOrder.setStatus(PurchaseOrderStatus.CANCELLED);

        PurchaseOrder savedPurchaseOrder = purchaseOrderRepository.saveAndFlush(purchaseOrder);

        return purchaseOrderMapper.toResponse(savedPurchaseOrder);
    }

    @Transactional
    public PurchaseOrderResponse updatePurchaseOrder(
            UUID businessId,
            UUID purchaseOrderId,
            UpdatePurchaseOrderRequest request
    ) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndBusinessIdForUpdate(purchaseOrderId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found with id: " + purchaseOrderId
                ));

        if (purchaseOrder.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new BusinessException(
                    "Only DRAFT purchase orders can be updated."
            );
        }

        Branch branch = branchRepository
                .findByIdAndBusiness_Id(request.branchId(), businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with id: " + request.branchId()
                ));

        Supplier supplier = supplierRepository
                .findByIdAndBusinessId(request.supplierId(), businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier not found with id: " + request.supplierId()
                ));

        purchaseOrder.setBranch(branch);
        purchaseOrder.setSupplier(supplier);
        purchaseOrder.setNotes(request.notes());
        purchaseOrder.setExpectedDeliveryDate(request.expectedDeliveryDate());

        purchaseOrder.getItems().clear();

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CreatePurchaseOrderItemRequest itemRequest : request.items()) {
            Product product = productRepository
                    .findByIdAndBusinessId(itemRequest.productId(), businessId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemRequest.productId()
                    ));

            if (!product.getActive()) {
                throw new BusinessException(
                        "Cannot add inactive product: " + product.getNameEnglish()
                );
            }

            BigDecimal quantity = itemRequest.quantity()
                    .setScale(3, RoundingMode.HALF_UP);

            BigDecimal unitCost = itemRequest.unitCost()
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal lineTotal = quantity.multiply(unitCost)
                    .setScale(2, RoundingMode.HALF_UP);

            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitCost(unitCost);
            item.setLineTotal(lineTotal);
            item.setUnit(product.getUnit());
            item.setReceivedQuantity(BigDecimal.ZERO);

            purchaseOrder.addItem(item);

            subtotal = subtotal.add(lineTotal);
        }

        purchaseOrder.setSubtotal(subtotal);
        purchaseOrder.setTotalAmount(subtotal);

        PurchaseOrder savedPurchaseOrder = purchaseOrderRepository.saveAndFlush(purchaseOrder);

        return purchaseOrderMapper.toResponse(savedPurchaseOrder);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> getPurchaseOrdersByStatus(
            UUID businessId,
            PurchaseOrderStatus status
    ) {
        List<PurchaseOrder> purchaseOrders =
                purchaseOrderRepository
                        .findAllByBusinessIdAndStatusOrderByCreatedAtDesc(
                                businessId,
                                status
                        );

        return purchaseOrders
                .stream()
                .map(purchaseOrderMapper::toResponse)
                .toList();
    }

}
