package cat.fukuchan.yesno.core.domain

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json

class ApprovalResponseTest :
    FunSpec({
        val json = Json

        test("serialized JSON has correct format") {
            val response = ApprovalResponse(decision = "no")

            val encoded = json.encodeToString(ApprovalResponse.serializer(), response)

            encoded shouldBe """{"decision":"no"}"""
        }
    })
