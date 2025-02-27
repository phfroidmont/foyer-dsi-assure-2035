package lu.foyer
package clients

import zio.schema.*

opaque type AddressStreet <: String = String
object AddressStreet extends NonBlankString[AddressStreet]

opaque type AddressPostalCode <: String = String
object AddressPostalCode extends NonBlankString[AddressPostalCode]

opaque type AddressLocality <: String = String
object AddressLocality extends NonBlankString[AddressLocality]

case class Address(
  street: AddressStreet,
  postalCode: AddressPostalCode,
  locality: AddressLocality,
  country: Country)
    derives Schema
