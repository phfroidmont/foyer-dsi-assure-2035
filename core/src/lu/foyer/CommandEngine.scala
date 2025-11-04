package lu.foyer

import zio.*

import lu.foyer.auth.UserInfo

class CommandEngine[Command, Event, State](
  val handlers: List[CommandHandler[Command, Event, State]],
  reducer: Reducer[Event, State],
  val eventRepo: EventRepository[Event],
  val stateRepo: StateRepository[State]):

  def handleCommand(command: Command, name: String, entityId: String)
    : ZIO[UserInfo, JsonApiError | Throwable, (lu.foyer.Event[Event], lu.foyer.Entity[State])] =
    for
      handler <- ZIO
                   .succeed(handlers.find(_.name == name))
                   .someOrFail(new IllegalArgumentException(s"No handler found for command $name"))
      entityOption            <- stateRepo.fetchOne(entityId)
      (event, newStateOption) <- transition(command, name, entityId, entityOption, handler)
      newState                <-
        ZIO
          .succeed(newStateOption)
          .someOrFail(new IllegalArgumentException("Reducer cannot resolve state transition"))
      newEntity = Entity(entityId, newState, entityOption.map(_.version).getOrElse(1))
      _ <-
        if entityOption.isEmpty then stateRepo.insert(newEntity.entityId, newEntity)
        else stateRepo.update(newEntity.entityId, newEntity)
      eventEntity <- Random.nextUUID.map(id => Event(newEntity.entityId, event, id.toString))
      _           <- eventRepo.insert(eventEntity.eventId, eventEntity)
    yield (eventEntity, newEntity)

  private def transition(
    command: Command,
    name: String,
    entityId: String,
    entityOption: Option[Entity[State]],
    handler: CommandHandler[Command, Event, State]
  ): ZIO[UserInfo, JsonApiError | Throwable, (Event, Option[State])] = (entityOption, handler) match
    case (None, h) if !h.isUpdate =>
      h.asInstanceOf[CommandHandlerCreate[Command, Event]]
        .onCommand(entityId, command)
        .map(event => (event, reducer.reduce(event)))
    case (Some(entity), h) if h.isUpdate =>
      h.asInstanceOf[CommandHandlerUpdate[Command, Event, State]]
        .onCommand(entityId, entity.data, command)
        .map(event => (event, reducer.reduce(entity.data, event)))
    case (Some(_), h) if !h.isUpdate =>
      ZIO.fail(
        new IllegalArgumentException(s"State already exists when applying create command $name")
      )
    case (None, h) if h.isUpdate =>
      ZIO.fail(new IllegalArgumentException(s"No state found to apply the update command $name"))
    case _ => ZIO.fail(new IllegalArgumentException("Impossible state"))
end CommandEngine

object CommandEngine:
  def live[Command: Tag, Event: Tag, State: Tag] =
    ZLayer.fromFunction(CommandEngine[Command, Event, State](_, _, _, _))
