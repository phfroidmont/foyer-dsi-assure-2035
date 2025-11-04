package lu.foyer
package auth

import zio.*

trait JwtTokenService:
  def verify(token: String): Task[String]
