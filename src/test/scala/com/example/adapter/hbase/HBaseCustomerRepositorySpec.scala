package com.example.adapter.hbase

import com.example.application.CustomerService
import com.example.domain.model.Customer
import com.google.cloud.bigtable.emulator.core.EmulatorController
import com.google.cloud.bigtable.hbase.BigtableConfiguration
import com.google.cloud.bigtable.hbase.BigtableOptionsFactory
import org.apache.hadoop.conf.Configuration
import org.apache.hadoop.hbase.TableName
import org.apache.hadoop.hbase.client.{ColumnFamilyDescriptorBuilder, ConnectionFactory, TableDescriptorBuilder}
import org.scalatest.BeforeAndAfterAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class HBaseCustomerRepositorySpec extends AnyFlatSpec with Matchers with BeforeAndAfterAll {

  private val ProjectId    = "test-project"
  private val InstanceId   = "test-instance"
  private val TableId      = "customers"
  private val ColumnFamily = "cf"

  private var emulator: EmulatorController                             = _
  private var connection: org.apache.hadoop.hbase.client.Connection   = _
  private var service: CustomerService                                 = _

  override def beforeAll(): Unit = {
    emulator = EmulatorController.createBundled()
    emulator.start()

    val conf = BigtableConfiguration.configure(new Configuration(), ProjectId, InstanceId)
    conf.set(BigtableOptionsFactory.BIGTABLE_EMULATOR_HOST_KEY, s"localhost:${emulator.getPort}")
    connection = ConnectionFactory.createConnection(conf)

    val admin = connection.getAdmin
    try {
      val tableDescriptor = TableDescriptorBuilder
        .newBuilder(TableName.valueOf(TableId))
        .setColumnFamily(ColumnFamilyDescriptorBuilder.of(ColumnFamily))
        .build()
      admin.createTable(tableDescriptor)
    } finally admin.close()

    service = new CustomerService(new HBaseCustomerRepository(connection))
  }

  override def afterAll(): Unit = {
    connection.close()
    emulator.stop()
  }

  "CustomerService (HBase)" should "save and retrieve a customer" in {
    val customer = Customer("1", "Alice", "alice@example.com")
    service.register(customer)
    service.getCustomer("1") shouldBe Some(customer)
  }

  it should "return None for an unknown id" in {
    service.getCustomer("unknown") shouldBe None
  }

  it should "overwrite an existing customer" in {
    val original = Customer("2", "Bob", "bob@example.com")
    val updated  = Customer("2", "Bob Updated", "bob2@example.com")
    service.register(original)
    service.register(updated)
    service.getCustomer("2") shouldBe Some(updated)
  }
}
