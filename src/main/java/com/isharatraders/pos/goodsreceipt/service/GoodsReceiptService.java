package com.isharatraders.pos.goodsreceipt.service;

import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.goodsreceipt.dto.CreateGoodsReceiptItemRequest;
import com.isharatraders.pos.goodsreceipt.dto.CreateGoodsReceiptRequest;
import com.isharatraders.pos.goodsreceipt.dto.GoodsReceiptResponse;
import com.isharatraders.pos.goodsreceipt.entity.GoodsReceipt;
import com.isharatraders.pos.goodsreceipt.entity.GoodsReceiptItem;
import com.isharatraders.pos.goodsreceipt.mapper.GoodsReceiptMapper;
import com.isharatraders.pos.goodsreceipt.repository.GoodsReceiptItemRepository;
import com.isharatraders.pos.goodsreceipt.repository.GoodsReceiptRepository;
import com.isharatraders.pos.inventory.entity.Inventory;
import com.isharatraders.pos.inventory.entity.InventoryBatch;
import com.isharatraders.pos.inventory.entity.StockMovement;
import com.isharatraders.pos.inventory.entity.StockMovementType;
import com.isharatraders.pos.inventory.repository.InventoryBatchRepository;
import com.isharatraders.pos.inventory.repository.InventoryRepository;
import com.isharatraders.pos.inventory.repository.StockMovementRepository;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrder;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderItem;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderStatus;
import com.isharatraders.pos.purchaseorder.repository.PurchaseOrderItemRepository;
import com.isharatraders.pos.purchaseorder.repository.PurchaseOrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoodsReceiptService {

    private final GoodsReceiptRepository goodsReceiptRepository;
    private final GoodsReceiptItemRepository goodsReceiptItemRepository;
    private final InventoryBatchRepository inventoryBatchRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final GoodsReceiptMapper goodsReceiptMapper;

    @Transactional
    public GoodsReceiptResponse createGoodsReceipt(
            UUID businessId,
            CreateGoodsReceiptRequest request
    ) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndBusinessIdForUpdate(
                        request.purchaseOrderId(),
                        businessId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase order not found with id: "
                                + request.purchaseOrderId()
                ));

        if (purchaseOrder.getStatus() != PurchaseOrderStatus.CONFIRMED
                && purchaseOrder.getStatus()
                != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new BusinessException(
                    "Goods can only be received against CONFIRMED "
                            + "or PARTIALLY_RECEIVED purchase orders."
            );
        }

        GoodsReceipt goodsReceipt = new GoodsReceipt();

        goodsReceipt.setBusiness(purchaseOrder.getBusiness());
        goodsReceipt.setBranch(purchaseOrder.getBranch());
        goodsReceipt.setSupplier(purchaseOrder.getSupplier());
        goodsReceipt.setPurchaseOrder(purchaseOrder);
        goodsReceipt.setGrnNumber(generateGrnNumber(businessId));
        goodsReceipt.setReceivedAt(OffsetDateTime.now());
        goodsReceipt.setNotes(request.notes());

        GoodsReceipt savedGoodsReceipt =
                goodsReceiptRepository.saveAndFlush(goodsReceipt);

        Set<UUID> processedPurchaseOrderItemIds = new HashSet<>();

        for (CreateGoodsReceiptItemRequest itemRequest : request.items()) {

            if (!processedPurchaseOrderItemIds.add(
                    itemRequest.purchaseOrderItemId())) {
                throw new BusinessException(
                        "Duplicate purchase order item in goods receipt: "
                                + itemRequest.purchaseOrderItemId()
                );
            }

            PurchaseOrderItem purchaseOrderItem =
                    purchaseOrderItemRepository
                            .findByIdAndPurchaseOrderId(
                                    itemRequest.purchaseOrderItemId(),
                                    purchaseOrder.getId()
                            )
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Purchase order item not found with id: "
                                            + itemRequest.purchaseOrderItemId()
                            ));

            BigDecimal receivedQuantity =
                    itemRequest.receivedQuantity()
                            .setScale(3, RoundingMode.HALF_UP);

            BigDecimal remainingQuantity =
                    purchaseOrderItem.getQuantity()
                            .subtract(
                                    purchaseOrderItem.getReceivedQuantity()
                            );

            if (receivedQuantity.compareTo(remainingQuantity) > 0) {
                throw new BusinessException(
                        "Received quantity exceeds the remaining quantity "
                                + "for product: "
                                + purchaseOrderItem.getProduct()
                                .getNameEnglish()
                                + ". Remaining quantity: "
                                + remainingQuantity
                );
            }

            BigDecimal unitCost = purchaseOrderItem.getUnitCost()
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal lineTotal = receivedQuantity
                    .multiply(unitCost)
                    .setScale(2, RoundingMode.HALF_UP);

            GoodsReceiptItem goodsReceiptItem =
                    new GoodsReceiptItem();

            goodsReceiptItem.setGoodsReceipt(savedGoodsReceipt);
            goodsReceiptItem.setPurchaseOrderItem(purchaseOrderItem);
            goodsReceiptItem.setProduct(purchaseOrderItem.getProduct());
            goodsReceiptItem.setReceivedQuantity(receivedQuantity);
            goodsReceiptItem.setUnitCost(unitCost);
            goodsReceiptItem.setLineTotal(lineTotal);

            goodsReceiptItem =
                    goodsReceiptItemRepository.saveAndFlush(goodsReceiptItem);

            savedGoodsReceipt.addItem(goodsReceiptItem);

            BigDecimal previousReceivedQuantity =
                    purchaseOrderItem.getReceivedQuantity();

            purchaseOrderItem.setReceivedQuantity(
                    previousReceivedQuantity.add(receivedQuantity)
                            .setScale(3, RoundingMode.HALF_UP)
            );

            updateInventory(
                    purchaseOrder,
                    purchaseOrderItem,
                    receivedQuantity,
                    savedGoodsReceipt
            );

            createInventoryBatch(
                    purchaseOrder,
                    goodsReceiptItem,
                    savedGoodsReceipt
            );
        }

        updatePurchaseOrderStatus(purchaseOrder);

        purchaseOrderRepository.save(purchaseOrder);

        GoodsReceipt finalGoodsReceipt =
                goodsReceiptRepository.saveAndFlush(savedGoodsReceipt);

        return goodsReceiptMapper.toResponse(finalGoodsReceipt);
    }

    private void updateInventory(
            PurchaseOrder purchaseOrder,
            PurchaseOrderItem purchaseOrderItem,
            BigDecimal receivedQuantity,
            GoodsReceipt goodsReceipt
    ) {
        Inventory inventory = inventoryRepository
                .findByBranch_IdAndProduct_Id(
                        purchaseOrder.getBranch().getId(),
                        purchaseOrderItem.getProduct().getId()
                )
                .orElseGet(() -> {
                    Inventory newInventory = new Inventory();

                    newInventory.setBusiness(purchaseOrder.getBusiness());
                    newInventory.setBranch(purchaseOrder.getBranch());
                    newInventory.setProduct(
                            purchaseOrderItem.getProduct()
                    );
                    newInventory.setQuantity(BigDecimal.ZERO);

                    return newInventory;
                });

        BigDecimal quantityBefore = inventory.getQuantity();

        BigDecimal quantityAfter = quantityBefore
                .add(receivedQuantity)
                .setScale(3, RoundingMode.HALF_UP);

        inventory.setQuantity(quantityAfter);

        Inventory savedInventory =
                inventoryRepository.saveAndFlush(inventory);

        StockMovement stockMovement = new StockMovement();

        stockMovement.setBusiness(purchaseOrder.getBusiness());
        stockMovement.setBranch(purchaseOrder.getBranch());
        stockMovement.setProduct(purchaseOrderItem.getProduct());
        stockMovement.setInventory(savedInventory);

        stockMovement.setMovementType(StockMovementType.STOCK_IN);
        stockMovement.setQuantity(receivedQuantity);
        stockMovement.setQuantityBefore(quantityBefore);
        stockMovement.setQuantityAfter(quantityAfter);

        stockMovement.setReferenceType("GOODS_RECEIPT");
        stockMovement.setReferenceId(goodsReceipt.getId());

        stockMovement.setReason("Goods received from supplier");
        stockMovement.setNotes(goodsReceipt.getNotes());

        stockMovementRepository.save(stockMovement);
    }


    private void createInventoryBatch(
            PurchaseOrder purchaseOrder,
            GoodsReceiptItem goodsReceiptItem,
            GoodsReceipt goodsReceipt
    ) {
        InventoryBatch inventoryBatch = new InventoryBatch();

        inventoryBatch.setBusiness(purchaseOrder.getBusiness());
        inventoryBatch.setBranch(purchaseOrder.getBranch());
        inventoryBatch.setProduct(goodsReceiptItem.getProduct());
        inventoryBatch.setGoodsReceiptItem(goodsReceiptItem);

        inventoryBatch.setBatchNumber(
                goodsReceipt.getGrnNumber()
                        + "-"
                        + goodsReceiptItem.getId()
        );

        inventoryBatch.setReceivedQuantity(
                goodsReceiptItem.getReceivedQuantity()
        );

        inventoryBatch.setRemainingQuantity(
                goodsReceiptItem.getReceivedQuantity()
        );

        inventoryBatch.setUnitCost(goodsReceiptItem.getUnitCost());
        inventoryBatch.setReceivedAt(goodsReceipt.getReceivedAt());

        inventoryBatchRepository.save(inventoryBatch);
    }

    private void updatePurchaseOrderStatus(
            PurchaseOrder purchaseOrder
    ) {
        boolean fullyReceived = purchaseOrder.getItems()
                .stream()
                .allMatch(item ->
                        item.getReceivedQuantity()
                                .compareTo(item.getQuantity()) >= 0
                );

        boolean partiallyReceived = purchaseOrder.getItems()
                .stream()
                .anyMatch(item ->
                        item.getReceivedQuantity()
                                .compareTo(BigDecimal.ZERO) > 0
                );

        if (fullyReceived) {
            purchaseOrder.setStatus(
                    PurchaseOrderStatus.FULLY_RECEIVED
            );
        } else if (partiallyReceived) {
            purchaseOrder.setStatus(
                    PurchaseOrderStatus.PARTIALLY_RECEIVED
            );
        }
    }

    private String generateGrnNumber(UUID businessId) {

        String grnNumber;

        do {
            String datePart = OffsetDateTime.now()
                    .toLocalDate()
                    .toString()
                    .replace("-", "");

            String randomPart = UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

            grnNumber = "GRN-" + datePart + "-" + randomPart;

        } while (
                goodsReceiptRepository
                        .existsByBusinessIdAndGrnNumber(
                                businessId,
                                grnNumber
                        )
        );

        return grnNumber;
    }

}
