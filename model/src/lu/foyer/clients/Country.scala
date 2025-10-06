package lu.foyer
package clients

import zio.schema.*

enum Country derives Schema:
  case LU, FR, BE, CH
