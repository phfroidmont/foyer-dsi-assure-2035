package lu.foyer

opaque type ClientEntityId <: String = String
object ClientEntityId extends NonBlankString[ClientEntityId]

opaque type Email <: String = String
object Email extends NonBlankString[Email]
