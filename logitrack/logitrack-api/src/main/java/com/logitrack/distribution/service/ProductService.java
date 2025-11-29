package com.logitrack.distribution.service;

import com.logitrack.distribution.dto.ProductDTO;
import com.logitrack.distribution.entity.Product;
import com.logitrack.distribution.exception.BusinessException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class ProductService {

    @PersistenceContext(unitName = "logitrackPU")
    private EntityManager em;

    public ProductDTO create(ProductDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());
        if (dto.getActive() != null) {
            product.setActive(dto.getActive());
        } else {
            product.setActive(Boolean.TRUE);
        }
        em.persist(product);
        return toDTO(product);
    }

    public List<ProductDTO> findAll() {
        TypedQuery<Product> q = em.createQuery("SELECT p FROM Product p", Product.class);
        return q.getResultList().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ProductDTO findById(Long id) {
        Product product = em.find(Product.class, id);
        if (product == null) {
            throw new BusinessException("Product not found: " + id);
        }
        return toDTO(product);
    }

    public List<ProductDTO> findByCategory(String category) {
        TypedQuery<Product> q = em.createQuery("SELECT p FROM Product p WHERE LOWER(p.category) = LOWER(:category)", Product.class);
        q.setParameter("category", category);
        return q.getResultList().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ProductDTO update(Long id, ProductDTO dto) {
        Product product = em.find(Product.class, id);
        if (product == null) {
            throw new BusinessException("Product not found: " + id);
        }
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());
        if (dto.getActive() != null) {
            product.setActive(dto.getActive());
        }
        return toDTO(product);
    }

    public void changeActive(Long id, boolean active) {
        Product product = em.find(Product.class, id);
        if (product == null) {
            throw new BusinessException("Product not found: " + id);
        }
        product.setActive(active);
    }

    private ProductDTO toDTO(Product product) {
        return new ProductDTO(product.getProductId(), product.getName(), product.getDescription(), product.getPrice(), product.getCategory(), product.getActive());
    }
}
