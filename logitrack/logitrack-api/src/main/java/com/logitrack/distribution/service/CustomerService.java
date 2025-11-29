package com.logitrack.distribution.service;

import com.logitrack.distribution.dto.CustomerDTO;
import com.logitrack.distribution.entity.Customer;
import com.logitrack.distribution.exception.BusinessException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class CustomerService {

    @PersistenceContext(unitName = "logitrackPU")
    private EntityManager em;

    public CustomerDTO create(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setFullName(dto.getFullName());
        customer.setTaxId(dto.getTaxId());
        customer.setEmail(dto.getEmail());
        customer.setAddress(dto.getAddress());
        if (dto.getActive() != null) {
            customer.setActive(dto.getActive());
        } else {
            customer.setActive(Boolean.TRUE);
        }
        em.persist(customer);
        return toDTO(customer);
    }

    public List<CustomerDTO> findAll() {
        TypedQuery<Customer> q = em.createQuery("SELECT c FROM Customer c", Customer.class);
        return q.getResultList().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public CustomerDTO findById(Long id) {
        Customer customer = em.find(Customer.class, id);
        if (customer == null) {
            throw new BusinessException("Customer not found: " + id);
        }
        return toDTO(customer);
    }

    public CustomerDTO findByTaxId(String taxId) {
        TypedQuery<Customer> q = em.createQuery("SELECT c FROM Customer c WHERE c.taxId = :taxId", Customer.class);
        q.setParameter("taxId", taxId);
        List<Customer> result = q.getResultList();
        if (result.isEmpty()) {
            throw new BusinessException("Customer not found with taxId: " + taxId);
        }
        return toDTO(result.get(0));
    }

    public CustomerDTO update(Long id, CustomerDTO dto) {
        Customer customer = em.find(Customer.class, id);
        if (customer == null) {
            throw new BusinessException("Customer not found: " + id);
        }
        customer.setFullName(dto.getFullName());
        customer.setTaxId(dto.getTaxId());
        customer.setEmail(dto.getEmail());
        customer.setAddress(dto.getAddress());
        if (dto.getActive() != null) {
            customer.setActive(dto.getActive());
        }
        return toDTO(customer);
    }

    public void deactivate(Long id) {
        Customer customer = em.find(Customer.class, id);
        if (customer == null) {
            throw new BusinessException("Customer not found: " + id);
        }
        customer.setActive(Boolean.FALSE);
    }

    public Customer loadEntity(Long id) {
        Customer customer = em.find(Customer.class, id);
        if (customer == null) {
            throw new BusinessException("Customer not found: " + id);
        }
        return customer;
    }

    private CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(customer.getCustomerId(), customer.getFullName(), customer.getTaxId(), customer.getEmail(), customer.getAddress(), customer.getActive());
    }
}
