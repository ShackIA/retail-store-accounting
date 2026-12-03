package ru.university.equiprent.service;

import java.util.*; 
import org.springframework.stereotype.Service; 
import org.springframework.transaction.annotation.Transactional; 
import lombok.RequiredArgsConstructor; 
import ru.university.equiprent.dto.ProductRequest; 
import ru.university.equiprent.model.*; 
import ru.university.equiprent.repository.*; 
import ru.university.equiprent.exception.ResourceNotFoundException;

@Service 
@RequiredArgsConstructor 
public class ProductService { 
    private final ProductRepository products;
    private final CategoryRepository categories; 
    private final SupplierRepository suppliers;

    public List<Product> findAll(Long categoryId,
           Long supplierId, 
           Boolean lowStock){ List<Product> all=categoryId!=null?products.findByCategoryId(categoryId):(supplierId!=null?products.findBySupplierId(supplierId):products.findAll()); if(categoryId!=null&&supplierId!=null)all=all.stream().filter(p->p.getSupplier().getId().equals(supplierId)).toList(); if(Boolean.TRUE.equals(lowStock)) return all.stream().filter(p->p.getStockQuantity()<=5).toList(); return all; }
 public Product get(Long id){return products.findById(id).orElseThrow(()->new ResourceNotFoundException("Товар не найден: "+id));}
 public Product create(ProductRequest r){ return products.save(Product.builder().title(r.title()).category(categories.findById(r.categoryId()).orElseThrow(()->new ResourceNotFoundException("Категория не найдена"))).supplier(suppliers.findById(r.supplierId()).orElseThrow(()->new ResourceNotFoundException("Поставщик не найден"))).price(r.price()).stockQuantity(r.stockQuantity()).lastRestockedAt(r.lastRestockedAt()).build()); }
 @Transactional public Product update(Long id,ProductRequest r){Product p=get(id);p.setTitle(r.title());p.setCategory(categories.findById(r.categoryId()).orElseThrow());p.setSupplier(suppliers.findById(r.supplierId()).orElseThrow());p.setPrice(r.price()); p.setStockQuantity(r.stockQuantity());
p.setLastRestockedAt(r.lastRestockedAt());return p;}
 public void delete(Long id){products.delete(get(id));}
}