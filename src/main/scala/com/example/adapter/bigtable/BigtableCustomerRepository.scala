package com.example.adapter.bigtable

import com.example.domain.model.Customer
import com.example.domain.port.CustomerRepository
import com.google.cloud.bigtable.data.v2.BigtableDataClient
import com.google.cloud.bigtable.data.v2.models.RowMutation
import com.typesafe.scalalogging.LazyLogging

class BigtableCustomerRepository(dataClient: BigtableDataClient)
    extends CustomerRepository
    with LazyLogging {

  private val TableId      = "customers"
  private val ColumnFamily = "cf"

  override def save(customer: Customer): Unit = {
    logger.debug("Saving customer id={}", customer.id)
    val mutation = RowMutation
      .create(TableId, customer.id)
      .setCell(ColumnFamily, "name", customer.name)
      .setCell(ColumnFamily, "email", customer.email)
    dataClient.mutateRow(mutation)
  }

  override def findById(id: String): Option[Customer] = {
    logger.debug("Looking up customer id={}", id)
    Option(dataClient.readRow(TableId, id)).map { row =>
      val name  = row.getCells(ColumnFamily, "name").get(0).getValue.toStringUtf8
      val email = row.getCells(ColumnFamily, "email").get(0).getValue.toStringUtf8
      Customer(id, name, email)
    }
  }
}
