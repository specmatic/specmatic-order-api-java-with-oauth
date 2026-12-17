package com.store.services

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

    // Security demo: updates whichever order the body names without checking who owns it.
    fun updateOrder(id: Int, order: Order, caller: User) {
        if (order.id == 0)
            throw ValidationException("Product id cannot be null")
        DB.findOrder(order.id) ?: throw NotFoundException("Order ${order.id} was not found")
        DB.updateOrder(order)
    }

    fun findOrders(status: OrderStatus?, productid: Int?): List<Order> {
        return DB.findOrders(status, productid)
    }
}