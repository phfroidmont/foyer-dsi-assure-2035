package lu.foyer
package contracts

import zio.schema.*

import java.time.LocalDate
import java.util.UUID

enum ContractCommand derives Schema:
  case Subscribe(
    product: ProductType,
    holder: ClientEntityId,
    vehicle: Vehicle,
    formula: FormulaType)
  case Amend(
    product: Option[ProductType],
    vehicle: Option[Vehicle],
    formula: Option[FormulaType])
  case Approve()
  case Reject(comment: String)
  case Terminate(reason: TerminationReasonType)

object ContractCommand:
  given Schema[ContractCommand.Subscribe] = DeriveSchema.gen
  given Schema[ContractCommand.Amend]     = DeriveSchema.gen
  given Schema[ContractCommand.Approve]   = DeriveSchema.gen
  given Schema[ContractCommand.Reject]    = DeriveSchema.gen
  given Schema[ContractCommand.Terminate] = DeriveSchema.gen
