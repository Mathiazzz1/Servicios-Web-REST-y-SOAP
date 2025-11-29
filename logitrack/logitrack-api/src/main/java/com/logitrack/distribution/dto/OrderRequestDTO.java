package com.logitrack.distribution.dto;

import java.util.List;

public class OrderRequestDTO {

    private Long customerId;
    private List<OrderItemCreateDTO> items;

    public OrderRequestDTO() {
    }

    public OrderRequestDTO(Long customerId, List<OrderItemCreateDTO> items) {
        this.customerId = customerId;
        this.items = items;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<OrderItemCreateDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemCreateDTO> items) {
        this.items = items;
    }
}
