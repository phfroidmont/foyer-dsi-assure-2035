package lu.foyer

import zio.schema.*
import java.util.UUID

opaque type ClientEntityId <: UUID = UUID
object ClientEntityId extends RefinedUUID[ClientEntityId]

opaque type Email <: String = String
object Email extends NonBlankString[Email]
