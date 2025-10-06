package lu.foyer
package contracts

import zio.schema.*

enum TerminationReasonType derives Schema:
  case Rejected, HolderDeceased, TerminatedByClient
