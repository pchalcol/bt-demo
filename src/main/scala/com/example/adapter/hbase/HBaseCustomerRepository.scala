package com.example.adapter.hbase

import com.example.domain.model.Customer
import com.example.domain.port.CustomerRepository
import com.typesafe.scalalogging.LazyLogging
import org.apache.hadoop.hbase.TableName
import org.apache.hadoop.hbase.client.{Connection, Get, Put}
import org.apache.hadoop.hbase.util.Bytes

class HBaseCustomerRepository(connection: Connection) extends CustomerRepository with LazyLogging {

  private val TableId      = TableName.valueOf("customers")
  private val ColumnFamily = Bytes.toBytes("cf")

  override def save(customer: Customer): Unit = {
    logger.debug("Saving customer id={}", customer.id)
    val table = connection.getTable(TableId)
    try {
      val put = new Put(Bytes.toBytes(customer.id))
      put.addColumn(ColumnFamily, Bytes.toBytes("name"),  Bytes.toBytes(customer.name))
      put.addColumn(ColumnFamily, Bytes.toBytes("email"), Bytes.toBytes(customer.email))
      table.put(put)
    } finally table.close()
  }

  override def findById(id: String): Option[Customer] = {
    logger.debug("Looking up customer id={}", id)
    val table = connection.getTable(TableId)
    try {
      val result = table.get(new Get(Bytes.toBytes(id)))
      if (result.isEmpty) None
      else {
        val name  = Bytes.toString(result.getValue(ColumnFamily, Bytes.toBytes("name")))
        val email = Bytes.toString(result.getValue(ColumnFamily, Bytes.toBytes("email")))
        Some(Customer(id, name, email))
      }
    } finally table.close()
  }
}
