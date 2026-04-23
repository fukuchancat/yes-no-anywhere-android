package cat.fukuchan.yesno.core.domain

import kotlinx.serialization.Serializable

@Serializable data class ApprovalResponse(val decision: String)
