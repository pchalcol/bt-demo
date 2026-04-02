package com.example.domain.port

import com.example.domain.model.Customer

trait CustomerRepository {
  def save(customer: Customer): Unit
  def findById(id: String): Option[Customer]
}
