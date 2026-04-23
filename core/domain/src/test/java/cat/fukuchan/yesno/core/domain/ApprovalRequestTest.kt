package cat.fukuchan.yesno.core.domain

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ApprovalRequestTest :
    FunSpec({
        val json = Json { ignoreUnknownKeys = true }

        test("deserialize from JSON string with snake_case keys") {
            val raw =
                """{"session_id":"s1","tool_name":"editor","tool_input":{"file":"a.txt"}}"""

            val request = json.decodeFromString(ApprovalRequest.serializer(), raw)

            request.sessionId shouldBe "s1"
            request.toolName shouldBe "editor"
        }

        test("serialized JSON uses snake_case keys") {
            val input = buildJsonObject { put("key", "value") }
            val request = ApprovalRequest(sessionId = "s1", toolName = "tool", toolInput = input)

            val encoded = json.encodeToString(ApprovalRequest.serializer(), request)

            encoded shouldBe """{"session_id":"s1","tool_name":"tool","tool_input":{"key":"value"}}"""
        }
    })
