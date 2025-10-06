package lu.foyer
package contracts

import zio.schema.*
import zio.schema.annotation.caseName

enum ProductType derives Schema:
  @caseName("car") case Car
