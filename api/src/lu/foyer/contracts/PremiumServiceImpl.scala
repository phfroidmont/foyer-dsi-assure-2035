package lu.foyer
package contracts

import java.util.UUID
import zio.*
import lu.foyer.clients.Address
import scala.math.BigDecimal.RoundingMode
import java.util.Currency
import lu.foyer.clients.Country

object PremiumServiceImpl extends PremiumService:
  private val EUR = Currency.getInstance("EUR")

  private val brands =
    Map(
      "renault"    -> BigDecimal(0.5),
      "fiat"       -> BigDecimal(0.6),
      "ford"       -> BigDecimal(0.7),
      "nissan"     -> BigDecimal(0.75),
      "peugeot"    -> BigDecimal(0.8),
      "volkswagen" -> BigDecimal(1.1),
      "audi"       -> BigDecimal(1.25),
      "bmw"        -> BigDecimal(1.25),
      "mercedes"   -> BigDecimal(1.25),
      "ferrari"    -> BigDecimal(2.3),
      "bugatti"    -> BigDecimal(2.6),
      "tesla"      -> BigDecimal(5.0)
    )

  private val countries =
    Map(Country.CH -> BigDecimal(0.8), Country.LU -> BigDecimal(1.2))

  private def computeAmountEUR(base: BigDecimal, brand: VehicleBrand, country: Country)
    : BigDecimal =
    val brandMultiplier   = brands.getOrElse(brand.toLowerCase, BigDecimal(1))
    val countryMultiplier = countries.getOrElse(country, BigDecimal(1))
    val amount            = base * brandMultiplier * countryMultiplier
    amount.setScale(EUR.getDefaultFractionDigits, RoundingMode.HALF_UP).rounded

  override def computePremium(formula: FormulaType, vehicle: Vehicle, residentialAddress: Address)
    : Either[String, Amount] =
    if vehicle.insuredValue.value > formula.maxCoverage then
      Left(s"The $formula formula only covers amounts up to ${formula.maxCoverage} EUR")
    else
      Right(
        Amount(
          computeAmountEUR(formula.basePremium, vehicle.brand, residentialAddress.country),
          EUR
        )
      )

  val layer = ZLayer.succeed(PremiumServiceImpl)
end PremiumServiceImpl
