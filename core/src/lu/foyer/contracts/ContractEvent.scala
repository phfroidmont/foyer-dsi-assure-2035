package lu.foyer
package contracts

import zio.schema.*
import zio.schema.annotation.caseName
import zio.schema.annotation.discriminatorName

import java.time.LocalDate

@discriminatorName("eventType")
sealed trait ContractEvent derives Schema
object ContractEvent:

  @caseName("created")
  final case class Subscribed(
    product: ProductType,
    holder: ClientEntityId,
    vehicle: Vehicle,
    formula: FormulaType,
    premium: Amount)
      extends ContractEvent derives Schema

  @caseName("amended")
  final case class Amended(
    product: ProductType,
    vehicle: Vehicle,
    formula: FormulaType,
    premium: Amount)
      extends ContractEvent derives Schema

  @caseName("approved")
  final case class Approved(approvedBy: Employee) extends ContractEvent derives Schema

  @caseName("rejected")
  final case class Rejected(rejectedBy: Employee, comment: String) extends ContractEvent
      derives Schema

  @caseName("terminated")
  final case class Terminated(reason: TerminationReasonType) extends ContractEvent derives Schema
