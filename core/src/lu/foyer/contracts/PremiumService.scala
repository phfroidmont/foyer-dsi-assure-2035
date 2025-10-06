package lu.foyer
package contracts

import lu.foyer.clients.Address

trait PremiumService:
  def computePremium(formula: FormulaType, vehicle: Vehicle, residentialAddress: Address)
    : Either[String, Amount]
