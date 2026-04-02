package com.example.application

import com.example.domain.model.Customer
import com.example.domain.port.CustomerRepository

class CustomerService(repository: CustomerRepository) {
  def register(customer: Customer): Unit = repository.save(customer)
  def getCustomer(id: String): Option[Customer] = repository.findById(id)
}
