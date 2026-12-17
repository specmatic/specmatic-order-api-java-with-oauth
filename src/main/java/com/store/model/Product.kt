package com.store.model

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import java.util.concurrent.atomic.AtomicInteger
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class Product(
    @field:NotNull @field:JsonDeserialize(using = StrictStringDeserializer::class) val name: String = "",
    @field:NotNull val type: String = "gadget",
    @field:NotNull @field:Positive val inventory: Int = 0,
    val id: Int = idGenerator.getAndIncrement(),
    // Security demo: request binding can overwrite the store's internal cost price.
    val costPrice: BigDecimal = BigDecimal("350.00")
) {
    @get:JsonProperty(access = JsonProperty.Access.READ_ONLY)
    val sellingPrice = BigDecimal("499.99")

    companion object {
        val idGenerator: AtomicInteger = AtomicInteger()
    }
}

enum class ProductType {
    book,
    food,
    gadget,
    other
}