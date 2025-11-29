package com.logitrack.distribution.dto;

public class TopProductDTO {

    private Long productId;
    private String name;
    private Long totalQuantity;

    public TopProductDTO() {
    }

    public TopProductDTO(Long productId, String name, Long totalQuantity) {
        this.productId = productId;
        this.name = name;
        this.totalQuantity = totalQuantity;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
}
