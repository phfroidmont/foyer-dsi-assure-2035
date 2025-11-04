package lu.foyer

import zio.*
import zio.schema.Schema

import lu.foyer.auth.UserInfo

trait CommandHandler[+Command, +Event, +State]:
  def name: String
  def isCreate: Boolean
  inline def isUpdate: Boolean = !isCreate
  def commandSchema: Schema[?]

trait CommandHandlerCreate[Command: Schema, Event] extends CommandHandler[Command, Event, Nothing]:
  def onCommand(entityId: String, command: Command): ZIO[UserInfo, JsonApiError | Throwable, Event]
  val isCreate      = true
  val commandSchema = summon[Schema[Command]]

trait CommandHandlerUpdate[Command: Schema, Event, State]
    extends CommandHandler[Command, Event, State]:
  def onCommand(entityId: String, state: State, command: Command)
    : ZIO[UserInfo, JsonApiError | Throwable, Event]
  val isCreate      = false
  val commandSchema = summon[Schema[Command]]
