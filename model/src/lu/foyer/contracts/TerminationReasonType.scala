package lu.foyer
package contracts

import zio.schema.*
import zio.schema.annotation.caseName

enum TerminationReasonType derives Schema:
  @caseName("rejected") case Rejected
  @caseName("holder-deceased") case HolderDeceased
  @caseName("terminated-by-client") case TerminatedByClient
