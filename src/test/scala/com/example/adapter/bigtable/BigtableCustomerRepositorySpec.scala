package com.example.adapter.bigtable

import com.example.application.CustomerService
import com.example.domain.model.Customer
import com.google.cloud.bigtable.admin.v2.{BigtableTableAdminClient, BigtableTableAdminSettings}
import com.google.cloud.bigtable.admin.v2.models.CreateTableRequest
import com.google.cloud.bigtable.data.v2.{BigtableDataClient, BigtableDataSettings}
import com.google.cloud.bigtable.emulator.core.EmulatorController
import org.scalatest.BeforeAndAfterAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class BigtableCustomerRepositorySpec extends AnyFlatSpec with Matchers with BeforeAndAfterAll {

  private val ProjectId    = "test-project"
  private val InstanceId   = "test-instance"
  private val TableId      = "customers"
  private val ColumnFamily = "cf"

  private var emulator:    EmulatorController         = _
  private var dataClient:  BigtableDataClient         = _
  private var adminClient: BigtableTableAdminClient   = _
  private var service:     CustomerService            = _

  override def beforeAll(): Unit = {
    emulator = EmulatorController.createBundled()
    emulator.start()

    val adminSettings = BigtableTableAdminSettings
      .newBuilderForEmulator(emulator.getPort)
      .setProjectId(ProjectId)
      .setInstanceId(InstanceId)
      .build()
    adminClient = BigtableTableAdminClient.create(adminSettings)
    adminClient.createTable(CreateTableRequest.of(TableId).addFamily(ColumnFamily))

    val dataSettings = BigtableDataSettings
      .newBuilderForEmulator(emulator.getPort)
      .setProjectId(ProjectId)
      .setInstanceId(InstanceId)
      .build()
    dataClient = BigtableDataClient.create(dataSettings)

    service = new CustomerService(new BigtableCustomerRepository(dataClient))
  }

  override def afterAll(): Unit = {
    dataClient.close()
    adminClient.close()
    emulator.stop()
  }

  "CustomerService" should "save and retrieve a customer" in {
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
