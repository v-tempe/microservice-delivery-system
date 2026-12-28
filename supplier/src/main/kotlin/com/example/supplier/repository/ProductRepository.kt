package com.example.supplier.repository

import com.example.supplier.entity.Product
import org.springframework.data.jpa.repository.JpaRepository


interface ProductRepository : JpaRepository<Product, Long> {
    fun findByIdAndStockGreaterThan(id: Long, minStock: Int): Product?
}
