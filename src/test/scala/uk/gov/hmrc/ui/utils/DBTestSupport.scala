/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.ui.utils

import org.mongodb.scala.model.Updates.{combine, set}
import org.mongodb.scala.model.Filters
import org.mongodb.scala.{Document, MongoClient, MongoCollection, MongoDatabase, SingleObservableFuture}
import org.scalatest.concurrent.ScalaFutures.convertScalaFuture
import play.api.libs.json.{JsValue, Json}
import uk.gov.hmrc.selenium.webdriver.Driver
import org.bson.types.ObjectId
import org.mongodb.scala.model.Filters.equal

object DBTestSupport {
  private val PAYENOTIFICATIONDB = "paye-notification"
  private val PRINTSUPPRESSIONALERTS_COLLECTION = "printSuppressionAlerts"

  def mongoClient: MongoClient = MongoClient()
  def payeNotificationDB: MongoDatabase = mongoClient.getDatabase(PAYENOTIFICATIONDB)
  def printSuppressionAlertsCollection: MongoCollection[Document] = payeNotificationDB.getCollection(PRINTSUPPRESSIONALERTS_COLLECTION)


  def deleteDatabase(database: String): Unit = {
    Driver.instance.manage().deleteAllCookies()
    database match {
      case "printSuppressionAlerts" => payeNotificationDB.getCollection("printSuppressionAlerts").deleteMany(Filters.empty()).toFuture().futureValue
    }
  }

  def getPrintSuppressionAlertsMongoId: String = {
    val json = payeNotificationDB.getCollection("printSuppressionAlerts").find().first().toFuture().futureValue.toJson()
    val status: JsValue = Json.parse(json)
    val statusGot = (status \ "status").as[String]
    statusGot
  }

  def updatePrintSuppressionAlertsFailureCount(count: Int): Unit = {
    val json: JsValue = Json.parse(printSuppressionAlertsCollection.find().first().toFuture().futureValue.toJson())
    val id = (json \ "_id" \ "$oid").as[String]
    val query = equal("_id", ObjectId(id))
    val updates = combine(
      set("status", "failed"),
      set("failures", count),
    )
    printSuppressionAlertsCollection.findOneAndUpdate(query, updates).toFuture().futureValue
  }
}
