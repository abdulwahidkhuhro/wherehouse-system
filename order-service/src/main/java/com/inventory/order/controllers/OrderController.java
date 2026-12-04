package com.inventory.order.controllers;

import com.inventory.order.dto.*;
import com.inventory.order.enums.OrderStatus;
import com.inventory.order.services.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader(value = "Idempotency-Key", required = false)
            @Size(max = 128) String idempotencyKey,
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.createOrder(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> listOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) UUID warehouseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toDate,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(
                orderService.listOrders(status, customerId, warehouseId, fromDate, toDate, pageable));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @GetMapping("/by-reference/{referenceCode}")
    public ResponseEntity<OrderResponse> getOrderByReference(
            @PathVariable @NotBlank @Size(max = 100) String referenceCode) {
        return ResponseEntity.ok(orderService.getOrderByReference(referenceCode));
    }

    @PatchMapping("/{orderId}")
    public ResponseEntity<OrderResponse> updateOrderMetadata(
            @PathVariable UUID orderId,
            @Valid @RequestBody UpdateOrderRequest request) {
        return ResponseEntity.ok(orderService.updateOrderMetadata(orderId, request));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> archiveOrder(@PathVariable UUID orderId) {
        orderService.archiveOrder(orderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{orderId}/history")
    public ResponseEntity<List<OrderAuditEntryResponse>> getOrderHistory(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.getOrderHistory(orderId));
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.confirmOrder(orderId));
    }

    @PostMapping("/{orderId}/allocate")
    public ResponseEntity<OrderResponse> allocateOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody AllocateOrderRequest request) {
        return ResponseEntity.ok(orderService.allocateOrder(orderId, request));
    }

    @PostMapping("/{orderId}/ship")
    public ResponseEntity<OrderResponse> shipOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody ShipOrderRequest request) {
        return ResponseEntity.ok(orderService.shipOrder(orderId, request));
    }

    @PostMapping("/{orderId}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody(required = false) DeliverOrderRequest request) {
        return ResponseEntity.ok(orderService.deliverOrder(orderId, request));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody(required = false) CancelOrderRequest request) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId, request));
    }

    @PostMapping("/{orderId}/return")
    public ResponseEntity<OrderResponse> returnOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody ReturnOrderRequest request) {
        return ResponseEntity.ok(orderService.returnOrder(orderId, request));
    }
}
