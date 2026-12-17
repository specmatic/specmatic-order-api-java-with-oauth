package com.store.model

import com.fasterxml.jackson.annotation.JsonAnySetter
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.store.exceptions.ValidationException
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

/**
 * The product fields a client may write. Server-owned fields such as cost price are absent,
 * and any property not declared here is rejected instead of being bound to the domain object.
 */
data class ProductRequest(
    @field:NotNull @field:JsonDeserialize(using = StrictStringDeserializer::class) val name: String = "",
    @field:NotNull val type: String = "gadget",
    @field:NotNull @field:Positive val inventory: Int = 0,
    val id: Int = Product.idGenerator.getAndIncrement()
) {
    @JsonAnySetter
    fun rejectUnknownProperty(name: String, value: Any?) {
        throw ValidationException("Property \"$name\" cannot be set by the client")
    }

    fun toProduct(): Product = Product(name = name, type = type, inventory = inventory, id = id)
}
