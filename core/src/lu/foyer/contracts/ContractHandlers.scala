package lu.foyer
package contracts

import zio.*

import lu.foyer.auth.UserInfo
import lu.foyer.clients.*

object ContractHandlers:
  val layer =
    ZLayer.fromFunction(
      (
        clientStateRepo: StateRepository[ClientState],
        premiumService: PremiumService,
        employeeService: EmployeeService
      ) =>
        List(
          SubscribeHandler(clientStateRepo, premiumService),
          AmendHandler(clientStateRepo, premiumService),
          ApproveHandler(employeeService),
          RejectHandler(employeeService),
          TerminateHandler()
        )
    )

class SubscribeHandler(
  clientStateRepo: StateRepository[ClientState],
  premiumService: PremiumService)
    extends CommandHandlerCreate[ContractCommand.Subscribe, ContractEvent.Subscribed]:

  val name = "create"

  override def onCommand(entityId: String, command: ContractCommand.Subscribe) =
    for
      holder <- clientStateRepo
                  .fetchOne(command.holder)
                  .someOrFail(JsonApiError.NotFound(command.holder))
      residentialAddress <-
        holder.data match
          case ClientState.Actif(address = Some(address)) => ZIO.succeed(address)
          case _ => ZIO.fail(JsonApiError.NotFound(command.holder))
      premium <-
        ZIO
          .fromEither(
            premiumService.computePremium(command.formula, command.vehicle, residentialAddress)
          )
          .mapError(JsonApiError.InternalServerError(_))
    yield ContractEvent.Subscribed(
      command.product,
      command.holder,
      command.vehicle,
      command.formula,
      premium
    )

class AmendHandler(clientStateRepo: StateRepository[ClientState], premiumService: PremiumService)
    extends CommandHandlerUpdate[ContractCommand.Amend, ContractEvent.Amended, ContractState]:

  val name = "amend"

  def onCommand(entityId: String, state: ContractState, command: ContractCommand.Amend)
    : Task[ContractEvent.Amended] =
    for
      holder             <- clientStateRepo.fetchOne(state.holder).someOrFailException
      residentialAddress <-
        holder.data match
          case ClientState.Actif(address = Some(address)) => ZIO.succeed(address)
          case _                                          =>
            ZIO.fail(new IllegalArgumentException(s"No active holder found for ${state.holder}"))
      premium <- ZIO
                   .fromEither(
                     premiumService.computePremium(
                       command.formula.getOrElse(state.formula),
                       command.vehicle.getOrElse(state.vehicle),
                       residentialAddress
                     )
                   )
                   .mapError(new IllegalArgumentException(_))
    yield ContractEvent.Amended(
      command.product.getOrElse(state.product),
      command.vehicle.getOrElse(state.vehicle),
      command.formula.getOrElse(state.formula),
      premium
    )

class ApproveHandler(employeeService: EmployeeService)
    extends CommandHandlerUpdate[
      ContractCommand.Approve,
      ContractEvent.Approved,
      ContractState.Pending
    ]:

  val name = "approve"

  def onCommand(entityId: String, state: ContractState.Pending, command: ContractCommand.Approve)
    : RIO[UserInfo, ContractEvent.Approved] =
    for
      user     <- ZIO.service[UserInfo]
      employee <- ZIO
                    .fromEither(employeeService.fetchOne(user.subject))
                    .mapError(new IllegalArgumentException(_))
    yield ContractEvent.Approved(employee)

class RejectHandler(employeeService: EmployeeService)
    extends CommandHandlerUpdate[
      ContractCommand.Reject,
      ContractEvent.Rejected,
      ContractState.Pending
    ]:

  val name = "reject"

  def onCommand(entityId: String, state: ContractState.Pending, command: ContractCommand.Reject)
    : RIO[UserInfo, ContractEvent.Rejected] =
    for
      user     <- ZIO.service[UserInfo]
      employee <- ZIO
                    .fromEither(employeeService.fetchOne(user.subject))
                    .mapError(new IllegalArgumentException(_))
    yield ContractEvent.Rejected(employee, command.comment)

class TerminateHandler()
    extends CommandHandlerUpdate[
      ContractCommand.Terminate,
      ContractEvent.Terminated,
      ContractState
    ]:

  val name = "terminate"

  def onCommand(entityId: String, state: ContractState, command: ContractCommand.Terminate)
    : Task[ContractEvent.Terminated] =
    ZIO.succeed(ContractEvent.Terminated(command.reason))
