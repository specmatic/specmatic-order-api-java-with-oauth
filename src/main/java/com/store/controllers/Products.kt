package com.store.controllers

import com.store.exceptions.NotFoundException
import com.store.exceptions.ValidationException
import com.store.model.Id
import com.store.model.ProductRequest
import com.store.model.User
import com.store.services.ProductService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import jakarta.validation.constraints.Positive
import java.math.BigDecimal

private val typesOfProducts = listOf("gadget", "book", "food", "other")

data class ProductSummary(val id: Int, val name: String, val type: String, val inventory: Int)

data class CustomerProduct(
    val id: Int,
    val name: String,
    val type: String,
    val inventory: Int,
    val sellingPrice: BigDecimal
)

@RestController
open class Products {

    @Autowired
    lateinit var productService: ProductService

    @PatchMapping("/products/{id}")
    @Validated
    fun update(
        @PathVariable("id") @Positive id: Int,
        @Valid @RequestBody request: ProductRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<String> {
        val product = request.toProduct()
        productService.addProduct(product.also {
            if(product.type !in typesOfProducts)
                throw ValidationException("type must be one of ${typesOfProducts.joinToString(", ")}")
        })
        productService.updateProduct(product)
        return ResponseEntity(HttpStatus.OK)
    }

    @GetMapping("/products/{id}")
    fun get(@PathVariable("id") @Positive id: Int): CustomerProduct {
        try {
            val product = productService.getProduct(id)
            return CustomerProduct(product.id, product.name, product.type, product.inventory, product.sellingPrice)
        } catch (e: NoSuchElementException) {
            throw NotFoundException(e.message!!)
        }
    }

    @PostMapping("/products")
    fun create(@Valid @RequestBody request: ProductRequest, @AuthenticationPrincipal user: User): ResponseEntity<Id> {
        val newProduct = request.toProduct()
        val productId = productService.addProduct(newProduct.also {
            if(newProduct.type !in typesOfProducts)
                throw ValidationException("type must be one of ${typesOfProducts.joinToString(", ")}")
        })
        return ResponseEntity(productId, HttpStatus.CREATED)
    }

    @DeleteMapping("/products/{id}")
    fun delete(@PathVariable("id") @Positive id: Int, @AuthenticationPrincipal user: User): ResponseEntity<String> {
        productService.deleteProduct(id)
        return ResponseEntity(HttpStatus.OK)
    }

    @GetMapping("/products")
    fun search(
        @RequestParam(name = "name", required = false) name: String?,
        @RequestParam(name = "type", required = false) type: String?,
        @RequestParam(name = "status", required = false) status: String?
    ): ResponseEntity<List<ProductSummary>> {
        // An exception thrown by some internal bug...
        if (name == "unknown")
            return ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR)
        val products = productService.findProducts(name, type, status).take(100).map {
            ProductSummary(it.id, it.name, it.type, it.inventory)
        }
        return ResponseEntity(products, HttpStatus.OK)
    }
}
