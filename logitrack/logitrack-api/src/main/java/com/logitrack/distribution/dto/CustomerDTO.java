package com.logitrack.distribution.dto;

public class CustomerDTO {

    private Long id;
    private String fullName;
    private String taxId;
    private String email;
    private String address;
    private Boolean active;

    public CustomerDTO() {
    }

    public CustomerDTO(Long id, String fullName, String taxId, String email, String address, Boolean active) {
        this.id = id;
        this.fullName = fullName;
        this.taxId = taxId;
        this.email = email;
        this.address = address;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
