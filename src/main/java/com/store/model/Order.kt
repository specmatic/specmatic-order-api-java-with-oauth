package com.store.model

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.concurrent.atomic.AtomicInteger
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

class Order(@field:Positive val productid: Int = 0, @field:Positive val count: Int = 0, @field:NotNull var status: OrderStatus = OrderStatus.pending, val id: Int = idGenerator.getAndIncrement()) {
    // Username of the customer who placed the order. Set by the server, never by the client.
    @get:JsonIgnore @set:JsonIgnore
    var owner: String = ""

    companion object {
        val idGenerator: AtomicInteger = AtomicInteger(21) // Demo seed IDs are 10 and 20.
    }
}

enum class OrderStatus {
    pending,
    fulfilled,
    cancelled
}