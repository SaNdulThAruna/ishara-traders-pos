package com.isharatraders.pos.inventory.transfer.service;

import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.inventory.entity.Inventory;
import com.isharatraders.pos.inventory.entity.InventoryBatch;
import com.isharatraders.pos.inventory.entity.StockMovement;
import com.isharatraders.pos.inventory.entity.StockMovementType;
import com.isharatraders.pos.inventory.repository.InventoryBatchRepository;
import com.isharatraders.pos.inventory.repository.InventoryRepository;
import com.isharatraders.pos.inventory.repository.StockMovementRepository;
import com.isharatraders.pos.inventory.transfer.dto.CreateStockTransferRequest;
import com.isharatraders.pos.inventory.transfer.dto.StockTransferItemRequest;
import com.isharatraders.pos.inventory.transfer.dto.StockTransferResponse;
import com.isharatraders.pos.inventory.transfer.entity.StockTransfer;
import com.isharatraders.pos.inventory.transfer.entity.StockTransferBatch;
import com.isharatraders.pos.inventory.transfer.entity.StockTransferItem;
import com.isharatraders.pos.inventory.transfer.entity.StockTransferStatus;
import com.isharatraders.pos.inventory.transfer.mapper.StockTransferMapper;
import com.isharatraders.pos.inventory.transfer.repository.StockTransferBatchRepository;
import com.isharatraders.pos.inventory.transfer.repository.StockTransferRepository;
import com.isharatraders.pos.product.entity.Product;
import com.isharatraders.pos.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StockTransferService {

    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    private final StockTransferRepository stockTransferRepository;
    private final StockTransferMapper stockTransferMapper;
    private final InventoryRepository inventoryRepository;
    private final InventoryBatchRepository inventoryBatchRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockTransferBatchRepository stockTransferBatchRepository;

    @Transactional
    public StockTransferResponse createDraftTransfer(
            UUID businessId,
            UUID sourceBranchId,
            CreateStockTransferRequest request
    ) {

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Business not found: " + businessId
                ));

        Branch sourceBranch = branchRepository
                .findByIdAndBusiness_Id(sourceBranchId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source branch not found: " + sourceBranchId
                ));

        Branch destinationBranch = branchRepository
                .findByIdAndBusiness_Id(
                        request.destinationBranchId(),
                        businessId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Destination branch not found: "
                                + request.destinationBranchId()
                ));

        if (sourceBranch.getId().equals(destinationBranch.getId())) {
            throw new BusinessException(
                    "Source and destination branches must be different"
            );
        }

        Set<UUID> productIds = new HashSet<>();

        for (StockTransferItemRequest itemRequest : request.items()) {

            if (!productIds.add(itemRequest.productId())) {
                throw new BusinessException(
                        "Duplicate product in transfer: "
                                + itemRequest.productId()
                );
            }

            productRepository.findByIdAndBusinessId(
                            itemRequest.productId(),
                            businessId
                    )
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found: " + itemRequest.productId()
                    ));
        }

        StockTransfer stockTransfer = StockTransfer.builder()
                .business(business)
                .sourceBranch(sourceBranch)
                .destinationBranch(destinationBranch)
                .transferNumber(generateTransferNumber(businessId))
                .status(StockTransferStatus.DRAFT)
                .notes(request.notes())
                .build();

        for (StockTransferItemRequest itemRequest : request.items()) {

            Product product = productRepository
                    .findByIdAndBusinessId(
                            itemRequest.productId(),
                            businessId
                    )
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found: " + itemRequest.productId()
                    ));

            StockTransferItem transferItem = StockTransferItem.builder()
                    .stockTransfer(stockTransfer)
                    .product(product)
                    .requestedQuantity(itemRequest.requestedQuantity())
                    .build();

            stockTransfer.getItems().add(transferItem);
        }

        StockTransfer savedTransfer =
                stockTransferRepository.saveAndFlush(stockTransfer);

        return stockTransferMapper.toResponse(savedTransfer);

    }

    private String generateTransferNumber(UUID businessId) {

        String date = OffsetDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        String transferNumber;

        do {
            String suffix = UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

            transferNumber = "TRF-" + date + "-" + suffix;

        } while (stockTransferRepository
                .existsByBusinessIdAndTransferNumber(
                        businessId,
                        transferNumber
                ));

        return transferNumber;
    }

    @Transactional(readOnly = true)
    public StockTransferResponse getTransferById(
            UUID businessId,
            UUID transferId
    ) {
        StockTransfer stockTransfer = stockTransferRepository
                .findByIdAndBusinessId(transferId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock transfer not found: " + transferId
                ));

        return stockTransferMapper.toResponse(stockTransfer);
    }

    @Transactional
    public StockTransferResponse shipTransfer(
            UUID businessId,
            UUID transferId
    ) {
        StockTransfer transfer = stockTransferRepository
                .findByIdAndBusinessIdForUpdate(transferId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock transfer not found: " + transferId
                ));

        if (transfer.getStatus() != StockTransferStatus.DRAFT) {
            throw new BusinessException(
                    "Only DRAFT stock transfers can be shipped"
            );
        }

        List<StockTransferBatch> transferBatches = new ArrayList<>();

        for (StockTransferItem item : transfer.getItems()) {

            UUID sourceBranchId = transfer.getSourceBranch().getId();
            UUID productId = item.getProduct().getId();
            BigDecimal requestedQuantity = item.getRequestedQuantity();

            Inventory inventory = inventoryRepository
                    .findByBranch_IdAndProduct_Id(sourceBranchId, productId)
                    .orElseThrow(() -> new BusinessException(
                            "No inventory exists for product: " + productId
                    ));

            BigDecimal quantityBefore = inventory.getQuantity();

            if (quantityBefore.compareTo(requestedQuantity) < 0) {
                throw new BusinessException(
                        "Insufficient inventory for product: "
                                + productId
                                + ". Available: " + quantityBefore
                                + ", requested: " + requestedQuantity
                );
            }

            List<InventoryBatch> batches =
                    inventoryBatchRepository
                            .findAllByBusiness_IdAndBranch_IdAndProduct_IdAndRemainingQuantityGreaterThanOrderByReceivedAtAsc(
                                    businessId,
                                    sourceBranchId,
                                    productId,
                                    BigDecimal.ZERO
                            );

            BigDecimal totalBatchQuantity = batches.stream()
                    .map(InventoryBatch::getRemainingQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalBatchQuantity.compareTo(requestedQuantity) < 0) {
                throw new BusinessException(
                        "Insufficient FIFO batch stock for product: "
                                + productId
                                + ". Available in batches: " + totalBatchQuantity
                                + ", requested: " + requestedQuantity
                );
            }

            BigDecimal remainingToDeduct = requestedQuantity;

            for (InventoryBatch batch : batches) {

                if (remainingToDeduct.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal availableQuantity = batch.getRemainingQuantity();

                BigDecimal quantityFromBatch =
                        remainingToDeduct.min(availableQuantity);

                batch.setRemainingQuantity(
                        availableQuantity.subtract(quantityFromBatch)
                );

                StockTransferBatch transferBatch = StockTransferBatch.builder()
                        .stockTransferItem(item)
                        .sourceInventoryBatch(batch)
                        .destinationInventoryBatch(null)
                        .transferredQuantity(quantityFromBatch)
                        .unitCost(batch.getUnitCost())
                        .build();

                transferBatches.add(transferBatch);

                remainingToDeduct =
                        remainingToDeduct.subtract(quantityFromBatch);
            }

            inventory.setQuantity(
                    quantityBefore.subtract(requestedQuantity)
            );

            inventoryRepository.saveAndFlush(inventory);

            StockMovement movement = new StockMovement();

            movement.setBusiness(transfer.getBusiness());
            movement.setBranch(transfer.getSourceBranch());
            movement.setProduct(item.getProduct());
            movement.setInventory(inventory);

            movement.setMovementType(StockMovementType.STOCK_OUT);
            movement.setQuantity(requestedQuantity);
            movement.setQuantityBefore(quantityBefore);
            movement.setQuantityAfter(inventory.getQuantity());

            movement.setReferenceType("STOCK_TRANSFER");
            movement.setReferenceId(transfer.getId());

            movement.setReason("Stock transfer shipment");
            movement.setNotes(
                    "Transfer number: " + transfer.getTransferNumber()
            );

            stockMovementRepository.save(movement);

            item.setShippedQuantity(requestedQuantity);
        }

        stockTransferBatchRepository.saveAll(transferBatches);

        transfer.setStatus(StockTransferStatus.IN_TRANSIT);
        transfer.setShippedAt(OffsetDateTime.now());

        StockTransfer savedTransfer =
                stockTransferRepository.saveAndFlush(transfer);

        return stockTransferMapper.toResponse(savedTransfer);
    }


    @Transactional
    public StockTransferResponse receiveTransfer(
            UUID businessId,
            UUID transferId
    ) {
        StockTransfer transfer = stockTransferRepository
                .findByIdAndBusinessIdForUpdate(transferId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock transfer not found: " + transferId
                ));

        if (transfer.getStatus() != StockTransferStatus.IN_TRANSIT) {
            throw new BusinessException(
                    "Only IN_TRANSIT stock transfers can be received"
            );
        }

        for (StockTransferItem item : transfer.getItems()) {

            List<StockTransferBatch> transferBatches =
                    stockTransferBatchRepository
                            .findByStockTransferItemId(item.getId());

            BigDecimal totalReceived = transferBatches.stream()
                    .map(StockTransferBatch::getTransferredQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalReceived.compareTo(item.getShippedQuantity()) != 0) {
                throw new BusinessException(
                        "Received batch quantities do not match shipped quantity for product: "
                                + item.getProduct().getId()
                );
            }

            UUID destinationBranchId =
                    transfer.getDestinationBranch().getId();

            UUID productId = item.getProduct().getId();

            Inventory inventory = inventoryRepository
                    .findByBranch_IdAndProduct_Id(
                            destinationBranchId,
                            productId
                    )
                    .orElseGet(() -> {
                        Inventory newInventory = new Inventory();
                        newInventory.setBusiness(transfer.getBusiness());
                        newInventory.setBranch(transfer.getDestinationBranch());
                        newInventory.setProduct(item.getProduct());
                        newInventory.setQuantity(BigDecimal.ZERO);
                        return newInventory;
                    });

            BigDecimal quantityBefore = inventory.getQuantity();

            for (StockTransferBatch transferBatch : transferBatches) {

                BigDecimal batchQuantity =
                        transferBatch.getTransferredQuantity();

                InventoryBatch destinationBatch = new InventoryBatch();

                destinationBatch.setBusiness(transfer.getBusiness());
                destinationBatch.setBranch(transfer.getDestinationBranch());
                destinationBatch.setProduct(item.getProduct());

                destinationBatch.setGoodsReceiptItem(null);
                destinationBatch.setStockAdjustment(null);

                destinationBatch.setBatchNumber(
                        "TRF-" + transfer.getTransferNumber()
                                + "-" + UUID.randomUUID().toString().substring(0, 8)
                );

                destinationBatch.setReceivedQuantity(batchQuantity);
                destinationBatch.setRemainingQuantity(batchQuantity);
                destinationBatch.setUnitCost(transferBatch.getUnitCost());
                destinationBatch.setReceivedAt(OffsetDateTime.now());

                InventoryBatch savedDestinationBatch =
                        inventoryBatchRepository.saveAndFlush(destinationBatch);

                transferBatch.setDestinationInventoryBatch(
                        savedDestinationBatch
                );

                stockTransferBatchRepository.save(transferBatch);
            }

            BigDecimal quantityAfter =
                    quantityBefore.add(totalReceived);

            inventory.setQuantity(quantityAfter);

            Inventory savedInventory =
                    inventoryRepository.saveAndFlush(inventory);

            StockMovement movement = new StockMovement();

            movement.setBusiness(transfer.getBusiness());
            movement.setBranch(transfer.getDestinationBranch());
            movement.setProduct(item.getProduct());
            movement.setInventory(savedInventory);

            movement.setMovementType(StockMovementType.STOCK_IN);
            movement.setQuantity(totalReceived);
            movement.setQuantityBefore(quantityBefore);
            movement.setQuantityAfter(quantityAfter);

            movement.setReferenceType("STOCK_TRANSFER");
            movement.setReferenceId(transfer.getId());

            movement.setReason("Stock transfer received");
            movement.setNotes(
                    "Transfer number: " + transfer.getTransferNumber()
            );

            stockMovementRepository.saveAndFlush(movement);

            item.setReceivedQuantity(totalReceived);
        }

        transfer.setStatus(StockTransferStatus.COMPLETED);
        transfer.setReceivedAt(OffsetDateTime.now());

        StockTransfer savedTransfer =
                stockTransferRepository.saveAndFlush(transfer);

        return stockTransferMapper.toResponse(savedTransfer);
    }

}
