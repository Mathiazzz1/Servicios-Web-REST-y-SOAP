package com.logitrack.distribution.dto;

import java.math.BigDecimal;

public class CustomerTotalDueDTO {

    private Long customerId;
    private String customerName;
    private BigDecimal totalDue;

    public CustomerTotalDueDTO() {
    }

    public CustomerTotalDueDTO(Long customerId, String customerName, BigDecimal totalDue) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.totalDue = totalDue;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getTotalDue() {
        return totalDue;
    }

    public void setTotalDue(BigDecimal totalDue) {
        this.totalDue = totalDue;
    }
}
