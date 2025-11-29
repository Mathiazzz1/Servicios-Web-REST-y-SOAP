package com.logitrack.distribution.service;

import com.logitrack.distribution.dto.CustomerTotalDueDTO;
import com.logitrack.distribution.dto.TopProductDTO;
import com.logitrack.distribution.entity.Customer;
import com.logitrack.distribution.entity.OrderEntity;
import com.logitrack.distribution.exception.BusinessException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class ReportService {

    @PersistenceContext(unitName = "logitrackPU")
    private EntityManager em;

    public CustomerTotalDueDTO getTotalDueByCustomer(Long customerId) {
        Customer customer = em.find(Customer.class, customerId);
        if (customer == null) {
            throw new BusinessException("Customer not found: " + customerId);
        }
        TypedQuery<Object[]> q = em.createQuery("SELECT o, COALESCE(SUM(p.amount), 0) FROM OrderEntity o LEFT JOIN o.payments p WHERE o.customer = :customer GROUP BY o", Object[].class);
        q.setParameter("customer", customer);
        List<Object[]> rows = q.getResultList();
        BigDecimal totalDue = BigDecimal.ZERO;
        for (Object[] row : rows) {
            OrderEntity order = (OrderEntity) row[0];
            BigDecimal paid = (BigDecimal) row[1];
            BigDecimal pending = order.getTotalAmount().subtract(paid);
            if (pending.compareTo(BigDecimal.ZERO) > 0) {
                totalDue = totalDue.add(pending);
            }
        }
        return new CustomerTotalDueDTO(customer.getCustomerId(), customer.getFullName(), totalDue);
    }

    public List<TopProductDTO> getTopProducts(int limit) {
        TypedQuery<Object[]> q = em.createQuery("SELECT i.product.productId, i.product.name, SUM(i.quantity) FROM OrderItem i GROUP BY i.product.productId, i.product.name ORDER BY SUM(i.quantity) DESC", Object[].class);
        q.setMaxResults(limit);
        List<Object[]> rows = q.getResultList();
        return rows.stream().map(r -> new TopProductDTO((Long) r[0], (String) r[1], (Long) r[2])).collect(Collectors.toList());
    }
}
