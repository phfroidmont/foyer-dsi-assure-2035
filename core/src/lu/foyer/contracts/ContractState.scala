package lu.foyer
package contracts

import zio.schema.*
import zio.schema.annotation.caseName
import zio.schema.annotation.discriminatorName

@discriminatorName("statusType")
sealed trait ContractState derives Schema:
  def product: ProductType
  def holder: ClientEntityId
  def vehicle: Vehicle
  def formula: FormulaType
  def premium: Amount

object ContractState:

  def subscribe(e: ContractEvent.Subscribed) =
    PendingSubscription(e.product, e.holder, e.vehicle, e.formula, e.premium)

  @caseName("actif")
  final case class Actif(
    product: ProductType,
    holder: ClientEntityId,
    vehicle: Vehicle,
    formula: FormulaType,
    premium: Amount)
      extends ContractState derives Schema:

    def amend(e: ContractEvent.Amended) =
      PendingAmendment(
        product,
        holder,
        vehicle,
        formula,
        premium,
        PendingChanges(e.product, e.vehicle, e.formula, e.premium)
      )

    def terminate() =
      Terminated(product, holder, vehicle, formula, premium)

  @discriminatorName("statusType")
  sealed trait Pending extends ContractState

  @caseName("pending-subscription")
  final case class PendingSubscription(
    product: ProductType,
    holder: ClientEntityId,
    vehicle: Vehicle,
    formula: FormulaType,
    premium: Amount)
      extends Pending derives Schema:

    def amend(e: ContractEvent.Amended) =
      PendingSubscription(e.product, holder, e.vehicle, e.formula, e.premium)

    def approve() =
      Actif(product, holder, vehicle, formula, premium)

    def reject() =
      Terminated(product, holder, vehicle, formula, premium)

    def terminate() =
      Terminated(product, holder, vehicle, formula, premium)

  final case class PendingChanges(
    product: ProductType,
    vehicle: Vehicle,
    formula: FormulaType,
    premium: Amount)
      derives Schema

  @caseName("pending-amendment")
  final case class PendingAmendment(
    product: ProductType,
    holder: ClientEntityId,
    vehicle: Vehicle,
    formula: FormulaType,
    premium: Amount,
    pendingChanges: PendingChanges)
      extends Pending derives Schema:

    def amend(e: ContractEvent.Amended) =
      copy(pendingChanges = PendingChanges(e.product, e.vehicle, e.formula, e.premium))

    def approve() =
      Actif(
        pendingChanges.product,
        holder,
        pendingChanges.vehicle,
        pendingChanges.formula,
        pendingChanges.premium
      )

    def reject() =
      Actif(product, holder, vehicle, formula, premium)

    def terminate() =
      ContractState.Terminated(product, holder, vehicle, formula, premium)

  @caseName("terminated")
  final case class Terminated(
    product: ProductType,
    holder: ClientEntityId,
    vehicle: Vehicle,
    formula: FormulaType,
    premium: Amount)
      extends ContractState derives Schema

end ContractState
