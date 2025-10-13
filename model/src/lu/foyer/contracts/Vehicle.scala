package lu.foyer
package contracts

import java.util.Currency

import zio.schema.*

opaque type VehiclePlate <: String = String
object VehiclePlate extends NonBlankString[VehiclePlate]

opaque type VehicleBrand <: String = String
object VehicleBrand extends NonBlankString[VehicleBrand]

final case class Amount(value: BigDecimal, currency: Currency) derives Schema

final case class Vehicle(plate: VehiclePlate, brand: VehicleBrand, insuredValue: Amount)
    derives Schema
