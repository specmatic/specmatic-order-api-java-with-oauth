package com.store.services

import com.store.exceptions.ForbiddenException
import com.store.exceptions.NotFoundException
import com.store.exceptions.ValidationException
import com.store.model.DB
import com.store.model.Id
import com.store.model.Order
import com.store.model.OrderStatus
import com.store.model.User
import org.springframework.stereotype.Service

@Service
class OrderService {
    fun createOrder(order: Order, caller: User): Id {
        order.owner = caller.name
        DB.reserveProductInventory(order.productid, order.count)
        DB.addOrder(order)
        return Id(order.id)
    }

    fun getOrder(id: Int): Order {
        return DB.getOrder(id)
    }

    fun deleteOrder(id: Int) {
        DB.deleteOrder(id)
    }

    // The path id names the order, and only its owner may change it.
    fun updateOrder(id: Int, order: Order, caller: User) {
        if (order.id == 0)
            throw ValidationException("Order id cannot be null")
        if (order.id != id)
            throw ValidationException("Order id in the body must match the path")
        val existing = DB.findOrder(id) ?: throw NotFoundException("Order $id was not found")
        if (existing.owner != caller.name)
            throw ForbiddenException("Order $id belongs to another customer")
        DB.updateOrder(Order(order.productid, order.count, order.status, id).apply { owner = existing.owner })
    }

    fun findOrders(status: OrderStatus?, productid: Int?): List<Order> {
        return DB.findOrders(status, productid)
    }
}