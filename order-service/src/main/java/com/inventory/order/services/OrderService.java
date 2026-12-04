package com.inventory.order.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.inventory.order.dto.*;
import com.inventory.order.entities.*;
import com.inventory.order.enums.OrderStatus;
import com.inventory.order.enums.UnitOfMeasure;
import com.inventory.order.exceptions.IdempotencyConflictException;
import com.inventory.order.exceptions.InvalidOrderStateException;
import com.inventory.order.exceptions.OrderNotFoundException;
import com.inventory.order.mapper.OrderMapper;
import com.inventory.order.repositories.IdempotencyKeyRepository;
import com.inventory.order.repositories.OrderHistoryRepository;
import com.inventory.order.repositories.OrderRepository;
import jakarta.persistence.criteria.Predicate;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final OrderMapper orderMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey) {
        String actor = currentActor();
        String requestHash = hashRequest(request);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<IdempotencyKey> existing = idempotencyKeyRepository
                    .findByIdempotencyKeyAndExpiresAtAfter(idempotencyKey, Instant.now());
            if (existing.isPresent()) {
                IdempotencyKey record = existing.get();
                if (!record.getRequestHash().equals(requestHash)) {
                    throw new IdempotencyConflictException("Idempotency-Key reused with a different request payload");
                }
                if (record.getResponseBody() != null) {
                    return objectMapper.convertValue(record.getResponseBody(), OrderResponse.class);
                }
            }
        }

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setExternalReference(request.getExternalReference());
        order.setOrderType(request.getOrderType());
        order.setStatus(OrderStatus.DRAFT);
        order.setCustomerId(request.getCustomerId());
        order.setWarehouseId(request.getWarehouseId());
        order.setCurrencyCode(request.getCurrencyCode() != null ? request.getCurrencyCode() : "PKR");
        order.setDiscountAmount(defaultZero(request.getDiscountAmount()));
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setScheduledDeliveryAt(request.getScheduledDeliveryAt());
        order.setNotes(request.getNotes());
        order.setCreatedBy(actor);
        order.setUpdatedBy(actor);

        for (OrderItemInput input : request.getItems()) {
            OrderItem item = buildLineItem(
                    input.getSkuId(),
                    input.getSkuCode(),
                    input.getItemDescription(),
                    input.getUnit(),
                    input.getQuantity(),
                    input.getUnitPrice(),
                    input.getTaxRatePct(),
                    input.getSpecSnapshot());
            order.addItem(item);
        }

        recalculateTotals(order);
        recordHistory(order, null, OrderStatus.DRAFT, "CREATE", "Order created", actor, null);

        Order saved = orderRepository.save(order);
        OrderResponse response = orderMapper.toOrderResponse(saved);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            IdempotencyKey idem = new IdempotencyKey();
            idem.setIdempotencyKey(idempotencyKey);
            idem.setRequestHash(requestHash);
            idem.setOrder(saved);
            idem.setResponseStatus(201);
            idem.setResponseBody(
                    objectMapper.convertValue(response, new TypeReference<>() {}));
            idempotencyKeyRepository.save(idem);
        }

        return response;
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> listOrders(
            OrderStatus status,
            UUID customerId,
            UUID warehouseId,
            Instant fromDate,
            Instant toDate,
            Pageable pageable) {

        Specification<Order> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("isArchived")));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (customerId != null) {
                predicates.add(cb.equal(root.get("customerId"), customerId));
            }
            if (warehouseId != null) {
                predicates.add(cb.equal(root.get("warehouseId"), warehouseId));
            }
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return orderRepository.findAll(spec, pageable).map(orderMapper::toOrderResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId) {
        Order order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        return orderMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByReference(String referenceCode) {
        Order order = orderRepository.findByExternalReferenceAndIsArchivedFalse(referenceCode)
                .orElseThrow(() -> new OrderNotFoundException("Order not found for reference: " + referenceCode));
        return orderMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderAuditEntryResponse> getOrderHistory(UUID orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException("Order not found: " + orderId);
        }
        return orderHistoryRepository.findByOrder_OrderIdOrderByOccurredAtDesc(orderId)
                .stream()
                .map(orderMapper::toAuditResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderMetadata(UUID orderId, UpdateOrderRequest request) {
        Order order = lockOrder(orderId);
        ensureEditableBeforeDispatch(order);

        if (request.getExternalReference() != null) {
            order.setExternalReference(request.getExternalReference());
        }
        if (request.getDiscountAmount() != null) {
            order.setDiscountAmount(request.getDiscountAmount());
        }
        if (request.getDeliveryAddress() != null) {
            order.setDeliveryAddress(request.getDeliveryAddress());
        }
        if (request.getScheduledDeliveryAt() != null) {
            order.setScheduledDeliveryAt(request.getScheduledDeliveryAt());
        }
        if (request.getNotes() != null) {
            order.setNotes(request.getNotes());
        }

        String actor = currentActor();
        order.setUpdatedBy(actor);
        recalculateTotals(order);
        recordHistory(order, order.getStatus(), order.getStatus(), "UPDATE_METADATA", "Order metadata updated", actor, null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public void archiveOrder(UUID orderId) {
        Order order = lockOrder(orderId);
        if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException(
                    "Only DRAFT or CANCELLED orders can be archived; current status: " + order.getStatus());
        }
        String actor = currentActor();
        order.setIsArchived(true);
        order.setUpdatedBy(actor);
        recordHistory(order, order.getStatus(), order.getStatus(), "ARCHIVE", "Order archived", actor, null);
        orderRepository.save(order);
    }

    @Transactional
    public OrderResponse confirmOrder(UUID orderId) {
        Order order = lockOrder(orderId);
        if (order.getStatus() != OrderStatus.DRAFT && order.getStatus() != OrderStatus.PENDING_CONFIRMATION) {
            throw new InvalidOrderStateException("Cannot confirm order in status: " + order.getStatus());
        }
        if (order.getItems().isEmpty()) {
            throw new InvalidOrderStateException("Cannot confirm an order with no line items");
        }

        for (OrderItem item : order.getItems()) {
            item.setReservedQty(item.getOrderedQty());
        }

        String actor = currentActor();
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.CONFIRMED);
        order.setConfirmedAt(Instant.now());
        order.setUpdatedBy(actor);
        recordHistory(order, previous, OrderStatus.CONFIRMED, "CONFIRM", "Order confirmed and stock reserved", actor, null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse allocateOrder(UUID orderId, AllocateOrderRequest request) {
        Order order = lockOrder(orderId);
        if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.ALLOCATED) {
            throw new InvalidOrderStateException("Cannot allocate order in status: " + order.getStatus());
        }

        for (AllocationLineInput line : request.getAllocations()) {
            OrderItem item = order.getItems().stream()
                    .filter(i -> i.getOrderItemId().equals(line.getOrderItemId()))
                    .findFirst()
                    .orElseThrow(() -> new InvalidOrderStateException(
                            "Line item does not belong to order: " + line.getOrderItemId()));

            OrderItemAllocation allocation = new OrderItemAllocation();
            allocation.setOrderItem(item);
            allocation.setOrderId(order.getOrderId());
            allocation.setWarehouseId(line.getWarehouseId());
            allocation.setBinLocation(line.getBinLocation());
            allocation.setBatchOrLotNumber(line.getBatchOrLotNumber());
            allocation.setSerialNumber(line.getSerialNumber());
            allocation.setAllocatedQty(line.getAllocatedQty());
            allocation.setUnit(line.getUnit());
            item.addAllocation(allocation);
        }

        String actor = currentActor();
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.ALLOCATED);
        order.setUpdatedBy(actor);
        recordHistory(order, previous, OrderStatus.ALLOCATED, "ALLOCATE", "Batch/drum/serial allocations recorded", actor, null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse shipOrder(UUID orderId, ShipOrderRequest request) {
        Order order = lockOrder(orderId);
        if (order.getStatus() != OrderStatus.CONFIRMED
                && order.getStatus() != OrderStatus.ALLOCATED
                && order.getStatus() != OrderStatus.PARTIALLY_SHIPPED) {
            throw new InvalidOrderStateException("Cannot ship order in status: " + order.getStatus());
        }

        Instant shippedTime = request.getShippedAt() != null ? request.getShippedAt() : Instant.now();
        for (OrderItem item : order.getItems()) {
            BigDecimal remainingToShip = item.getOrderedQty().subtract(item.getShippedQty());
            item.setShippedQty(item.getShippedQty().add(remainingToShip));
            item.setReservedQty(BigDecimal.ZERO);
            item.getAllocations().forEach(alloc -> {
                if (alloc.getDispatchedAt() == null) {
                    alloc.setShipmentReference(request.getShipmentReference());
                    alloc.setDispatchedAt(shippedTime);
                }
            });
        }

        String actor = currentActor();
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.SHIPPED);
        order.setShippedAt(shippedTime);
        order.setUpdatedBy(actor);
        recordHistory(
                order,
                previous,
                OrderStatus.SHIPPED,
                "SHIP",
                request.getNotes() != null ? request.getNotes() : "Dispatched under ref " + request.getShipmentReference(),
                actor,
                Map.of("shipmentReference", request.getShipmentReference()));

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse deliverOrder(UUID orderId, DeliverOrderRequest request) {
        Order order = lockOrder(orderId);
        if (order.getStatus() != OrderStatus.SHIPPED && order.getStatus() != OrderStatus.PARTIALLY_SHIPPED) {
            throw new InvalidOrderStateException("Cannot deliver order in status: " + order.getStatus());
        }

        String actor = currentActor();
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(Instant.now());
        order.setUpdatedBy(actor);
        recordHistory(
                order,
                previous,
                OrderStatus.DELIVERED,
                "DELIVER",
                request != null && request.getNotes() != null ? request.getNotes() : "Order delivered",
                actor,
                request != null && request.getReceivedBy() != null ? Map.of("receivedBy", request.getReceivedBy()) : null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, CancelOrderRequest request) {
        Order order = lockOrder(orderId);
        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED
                || order.getStatus() == OrderStatus.RETURNED) {
            throw new InvalidOrderStateException("Cannot cancel order in status: " + order.getStatus());
        }

        for (OrderItem item : order.getItems()) {
            item.setReservedQty(BigDecimal.ZERO);
        }

        String actor = currentActor();
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(Instant.now());
        order.setUpdatedBy(actor);
        String reason = request != null && request.getReason() != null ? request.getReason() : "Order cancelled";
        recordHistory(order, previous, OrderStatus.CANCELLED, "CANCEL", reason, actor, null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse returnOrder(UUID orderId, ReturnOrderRequest request) {
        Order order = lockOrder(orderId);
        if (order.getStatus() != OrderStatus.SHIPPED
                && order.getStatus() != OrderStatus.DELIVERED
                && order.getStatus() != OrderStatus.RETURNED) {
            throw new InvalidOrderStateException("Cannot return items for order in status: " + order.getStatus());
        }

        for (ReturnLineInput retLine : request.getItems()) {
            OrderItem item = order.getItems().stream()
                    .filter(i -> i.getOrderItemId().equals(retLine.getOrderItemId()))
                    .findFirst()
                    .orElseThrow(() -> new InvalidOrderStateException(
                            "Line item does not belong to order: " + retLine.getOrderItemId()));

            BigDecimal newReturned = item.getReturnedQty().add(retLine.getReturnedQty());
            if (newReturned.compareTo(item.getShippedQty()) > 0) {
                throw new InvalidOrderStateException(
                        "Returned quantity exceeds shipped quantity for SKU " + item.getSkuCode());
            }
            item.setReturnedQty(newReturned);
        }

        String actor = currentActor();
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.RETURNED);
        order.setUpdatedBy(actor);
        recordHistory(
                order,
                previous,
                OrderStatus.RETURNED,
                "RETURN",
                request.getReason() != null ? request.getReason() : "Return initiated",
                actor,
                null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse addItem(UUID orderId, AddOrderItemRequest request) {
        Order order = lockOrder(orderId);
        ensureEditableBeforeDispatch(order);

        OrderItem item = buildLineItem(
                request.getSkuId(),
                request.getSkuCode(),
                request.getItemDescription(),
                request.getUnit(),
                request.getQuantity(),
                request.getUnitPrice(),
                request.getTaxRatePct(),
                request.getSpecSnapshot());

        if (order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.ALLOCATED) {
            item.setReservedQty(item.getOrderedQty());
        }

        order.addItem(item);
        recalculateTotals(order);
        String actor = currentActor();
        order.setUpdatedBy(actor);
        recordHistory(order, order.getStatus(), order.getStatus(), "ADD_ITEM", "Added SKU " + request.getSkuCode(), actor, null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateItem(UUID orderId, UUID itemId, UpdateOrderItemRequest request) {
        Order order = lockOrder(orderId);
        ensureEditableBeforeDispatch(order);

        OrderItem item = order.getItems().stream()
                .filter(i -> i.getOrderItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException("Order item not found: " + itemId));

        if (request.getUnit() != null) {
            item.setUnit(request.getUnit());
        }
        if (request.getUnitPrice() != null) {
            item.setUnitPrice(request.getUnitPrice());
        }
        if (request.getTaxRatePct() != null) {
            item.setTaxRatePct(request.getTaxRatePct());
        }
        if (request.getOrderedQty() != null) {
            if (request.getOrderedQty().compareTo(item.getShippedQty()) < 0) {
                throw new InvalidOrderStateException("Ordered quantity cannot be less than already shipped quantity");
            }
            item.setOrderedQty(request.getOrderedQty());
            if (order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.ALLOCATED) {
                item.setReservedQty(request.getOrderedQty().subtract(item.getShippedQty()));
            }
        }

        recalculateLineTotal(item);
        recalculateTotals(order);
        String actor = currentActor();
        order.setUpdatedBy(actor);
        recordHistory(order, order.getStatus(), order.getStatus(), "UPDATE_ITEM", "Updated SKU " + item.getSkuCode(), actor, null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse removeItem(UUID orderId, UUID itemId) {
        Order order = lockOrder(orderId);
        ensureEditableBeforeDispatch(order);

        OrderItem item = order.getItems().stream()
                .filter(i -> i.getOrderItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException("Order item not found: " + itemId));

        order.removeItem(item);
        recalculateTotals(order);
        String actor = currentActor();
        order.setUpdatedBy(actor);
        recordHistory(order, order.getStatus(), order.getStatus(), "REMOVE_ITEM", "Removed SKU " + item.getSkuCode(), actor, null);

        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    private Order lockOrder(UUID orderId) {
        return orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }

    private void ensureEditableBeforeDispatch(Order order) {
        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED
                || order.getStatus() == OrderStatus.RETURNED) {
            throw new InvalidOrderStateException("Order cannot be modified in status: " + order.getStatus());
        }
    }

    private OrderItem buildLineItem(
            UUID skuId,
            String skuCode,
            String description,
            UnitOfMeasure unit,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal taxRatePct,
            Map<String, Object> specSnapshot) {

        OrderItem item = new OrderItem();
        item.setSkuId(skuId);
        item.setSkuCode(skuCode);
        item.setItemDescription(description);
        item.setUnit(unit);
        item.setOrderedQty(quantity);
        item.setUnitPrice(unitPrice);
        item.setTaxRatePct(defaultZero(taxRatePct));
        item.setSpecSnapshot(specSnapshot);
        recalculateLineTotal(item);
        return item;
    }

    private void recalculateLineTotal(OrderItem item) {
        BigDecimal gross = item.getOrderedQty().multiply(item.getUnitPrice());
        BigDecimal taxMultiplier = BigDecimal.ONE.add(
                defaultZero(item.getTaxRatePct()).divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
        item.setLineTotal(gross.multiply(taxMultiplier).setScale(2, RoundingMode.HALF_UP));
    }

    private void recalculateTotals(Order order) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;

        for (OrderItem item : order.getItems()) {
            BigDecimal lineGross = item.getOrderedQty().multiply(item.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTax = item.getLineTotal().subtract(lineGross).max(BigDecimal.ZERO);
            subtotal = subtotal.add(lineGross);
            taxTotal = taxTotal.add(lineTax);
        }

        BigDecimal discount = defaultZero(order.getDiscountAmount());
        BigDecimal total = subtotal.add(taxTotal).subtract(discount).max(BigDecimal.ZERO);

        order.setSubtotalAmount(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setTaxAmount(taxTotal.setScale(2, RoundingMode.HALF_UP));
        order.setDiscountAmount(discount.setScale(2, RoundingMode.HALF_UP));
        order.setTotalAmount(total.setScale(2, RoundingMode.HALF_UP));
    }

    private void recordHistory(
            Order order,
            OrderStatus previousStatus,
            OrderStatus newStatus,
            String actionName,
            String reason,
            String actorId,
            Map<String, Object> metadata) {

        OrderHistory entry = new OrderHistory();
        entry.setOrder(order);
        entry.setPreviousStatus(previousStatus);
        entry.setNewStatus(newStatus);
        entry.setActionName(actionName);
        entry.setReason(reason);
        entry.setActorId(actorId);
        entry.setMetadata(metadata);
        order.addHistoryEntry(entry);
    }

    private String generateOrderNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        int suffix = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "ORD-" + datePart + "-" + suffix;
    }

    private String hashRequest(CreateOrderRequest request) {
        try {
            byte[] jsonBytes = objectMapper.writeValueAsBytes(request);
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(jsonBytes);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Unable to hash order request for idempotency", ex);
        }
    }

    private String currentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
            return auth.getName();
        }
        return "SYSTEM";
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
