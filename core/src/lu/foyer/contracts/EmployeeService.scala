package lu.foyer
package contracts

import lu.foyer.clients.Address

trait EmployeeService:
  def fetchOne(subject: String): Either[String, Employee]
