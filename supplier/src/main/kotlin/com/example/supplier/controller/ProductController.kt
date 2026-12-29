package com.example.supplier.controller

import com.example.supplier.entity.Product
import com.example.supplier.repository.ProductRepository
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/suppliers")
class ProductController(private val repo: ProductRepository) {

    private val logger = LoggerFactory.getLogger(ProductController::class.java)

    @GetMapping("/products/{id}")
    fun getProduct(@PathVariable id: Long): ResponseEntity<Product> =
        repo.findById(id)
            .map { ResponseEntity.ok(it) }
            .orElse(ResponseEntity.notFound().build())

    @GetMapping("/products/{id}/available")
    fun checkAvailable(@PathVariable id: Long, @RequestParam quantity: Int): ResponseEntity<Boolean> {
        logger.info("checkAvailable called for product {}", id)  // ← временно
        val product = repo.findById(id).orElse(null) ?: return ResponseEntity.ok(false)
        return ResponseEntity.ok(product.stock >= quantity)
    }
}
