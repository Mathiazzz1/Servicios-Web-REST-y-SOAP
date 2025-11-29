package com.logitrack.distribution.service;

import com.logitrack.distribution.dto.OrderItemCreateDTO;
import com.logitrack.distribution.dto.OrderItemDTO;
import com.logitrack.distribution.dto.OrderRequestDTO;
import com.logitrack.distribution.dto.OrderResponseDTO;
import com.logitrack.distribution.dto.OrderSummaryDTO;
import com.logitrack.distribution.entity.Customer;
import com.logitrack.distribution.entity.OrderEntity;
import com.logitrack.distribution.entity.OrderItem;
import com.logitrack.distribution.entity.Product;
import com.logitrack.distribution.exception.BusinessException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class OrderService {

    @PersistenceContext(unitName = "logitrackPU")
    private EntityManager em;

    public OrderResponseDTO createOrder(Customer customer, OrderRequestDTO request) {
        if (customer.getActive() == null || !customer.getActive()) {
            throw new BusinessException("Inactive customer cannot create orders");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("Order must contain at least one item");
        }
        OrderEntity order = new OrderEntity();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("Pending");
        order.setTotalAmount(BigDecimal.ZERO);
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemCreateDTO itemRequest : request.getItems()) {
            Product product = em.find(Product.class, itemRequest.getProductId());
            if (product == null) {
                throw new BusinessException("Product not found: " + itemRequest.getProductId());
            }
            if (product.getActive() == null || !product.getActive()) {
                throw new BusinessException("Inactive product cannot be used in orders: " + itemRequest.getProductId());
            }
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new BusinessException("Quantity must be greater than zero");
            }
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice());
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            item.setSubtotal(subtotal);
            order.addItem(item);
            total = total.add(subtotal);
        }
        order.setTotalAmount(total);
        em.persist(order);
        return toResponseDTO(order);
    }

    public OrderResponseDTO addItems(Long orderId, List<OrderItemCreateDTO> items) {
        OrderEntity order = em.find(OrderEntity.class, orderId);
        if (order == null) {
            throw new BusinessException("Order not found: " + orderId);
        }
        if ("Cancelled".equalsIgnoreCase(order.getStatus())) {
            throw new BusinessException("Cannot modify a cancelled order");
        }
        if (items == null || items.isEmpty()) {
            throw new BusinessException("No items provided");
        }
        BigDecimal total = order.getTotalAmount();
        for (OrderItemCreateDTO itemRequest : items) {
            Product product = em.find(Product.class, itemRequest.getProductId());
            if (product == null) {
                throw new BusinessException("Product not found: " + itemRequest.getProductId());
            }
            if (product.getActive() == null || !product.getActive()) {
                throw new BusinessException("Inactive product cannot be used in orders: " + itemRequest.getProductId());
            }
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new BusinessException("Quantity must be greater than zero");
            }
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice());
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            item.setSubtotal(subtotal);
            order.addItem(item);
            total = total.add(subtotal);
        }
        order.setTotalAmount(total);
        return toResponseDTO(order);
    }

    public OrderResponseDTO changeStatus(Long orderId, String status) {
        OrderEntity order = em.find(OrderEntity.class, orderId);
        if (order == null) {
            throw new BusinessException("Order not found: " + orderId);
        }
        List<String> allowed = new ArrayList<>();
        allowed.add("Pending");
        allowed.add("Processing");
        allowed.add("Completed");
        allowed.add("Cancelled");
        if (!allowed.contains(status)) {
            throw new BusinessException("Invalid status value");
        }
        order.setStatus(status);
        return toResponseDTO(order);
    }

    public OrderResponseDTO findById(Long orderId) {
        OrderEntity order = em.find(OrderEntity.class, orderId);
        if (order == null) {
            throw new BusinessException("Order not found: " + orderId);
        }
        return toResponseDTO(order);
    }

    public List<OrderSummaryDTO> findByCustomer(Long customerId) {
        TypedQuery<OrderEntity> q = em.createQuery("SELECT o FROM OrderEntity o WHERE o.customer.customerId = :customerId", OrderEntity.class);
        q.setParameter("customerId", customerId);
        return q.getResultList().stream().map(this::toSummaryDTO).collect(Collectors.toList());
    }

    public List<OrderSummaryDTO> findByStatus(String status) {
        TypedQuery<OrderEntity> q = em.createQuery("SELECT o FROM OrderEntity o WHERE o.status = :status", OrderEntity.class);
        q.setParameter("status", status);
        return q.getResultList().stream().map(this::toSummaryDTO).collect(Collectors.toList());
    }

    public List<OrderSummaryDTO> findByDateRange(LocalDate start, LocalDate end) {
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);
        TypedQuery<OrderEntity> q = em.createQuery("SELECT o FROM OrderEntity o WHERE o.orderDate BETWEEN :start AND :end", OrderEntity.class);
        q.setParameter("start", startDateTime);
        q.setParameter("end", endDateTime);
        return q.getResultList().stream().map(this::toSummaryDTO).collect(Collectors.toList());
    }

    public List<OrderSummaryDTO> findIncompleteOrders() {
        TypedQuery<OrderEntity> q = em.createQuery("SELECT o FROM OrderEntity o WHERE o.status <> 'Completed' AND o.status <> 'Cancelled'", OrderEntity.class);
        return q.getResultList().stream().map(this::toSummaryDTO).collect(Collectors.toList());
    }

    public OrderEntity loadEntity(Long orderId) {
        OrderEntity order = em.find(OrderEntity.class, orderId);
        if (order == null) {
            throw new BusinessException("Order not found: " + orderId);
        }
        return order;
    }

    private OrderResponseDTO toResponseDTO(OrderEntity order) {
        List<OrderItemDTO> items = order.getItems().stream().map(i -> new OrderItemDTO(i.getProduct().getProductId(), i.getProduct().getName(), i.getQuantity(), i.getUnitPrice(), i.getSubtotal())).collect(Collectors.toList());
        return new OrderResponseDTO(order.getOrderId(), order.getCustomer().getCustomerId(), order.getCustomer().getFullName(), order.getOrderDate(), order.getStatus(), order.getTotalAmount(), items);
    }

    private OrderSummaryDTO toSummaryDTO(OrderEntity order) {
        return new OrderSummaryDTO(order.getOrderId(), order.getCustomer().getCustomerId(), order.getCustomer().getFullName(), order.getOrderDate(), order.getStatus(), order.getTotalAmount());
    }
}
