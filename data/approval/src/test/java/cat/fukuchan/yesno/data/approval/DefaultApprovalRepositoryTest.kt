package cat.fukuchan.yesno.data.approval

import cat.fukuchan.yesno.core.domain.ApprovalRequest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.async
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class DefaultApprovalRepositoryTest :
    FunSpec({
        fun makeRequest(sessionId: String = "s1", toolName: String = "bash") =
            ApprovalRequest(
                sessionId = sessionId,
                toolName = toolName,
                toolInput = buildJsonObject { put("cmd", "ls") },
            )

        test("pendingApproval is initially null") {
            val repo = DefaultApprovalRepository()
            repo.pendingApproval.value.shouldBeNull()
        }

        test("requestApproval publishes pending and respond completes it") {
            val repo = DefaultApprovalRepository()
            val request = makeRequest()

            val deferred = async { repo.requestApproval(request) }

            // Wait briefly for the coroutine to enqueue
            kotlinx.coroutines.yield()

            repo.pendingApproval.value.shouldNotBeNull()
            repo.pendingApproval.value!!.request shouldBe request

            repo.respond("yes")

            deferred.await() shouldBe "yes"
            repo.pendingApproval.value.shouldBeNull()
        }

        test("rejectAll completes all pending requests with no") {
            val repo = DefaultApprovalRepository()

            val d1 = async { repo.requestApproval(makeRequest(sessionId = "s1")) }
            kotlinx.coroutines.yield()
            val d2 = async { repo.requestApproval(makeRequest(sessionId = "s2")) }
            kotlinx.coroutines.yield()

            repo.rejectAll()

            d1.await() shouldBe "no"
            d2.await() shouldBe "no"
            repo.pendingApproval.value.shouldBeNull()
        }

        test("queue processes requests in FIFO order") {
            val repo = DefaultApprovalRepository()

            val d1 = async { repo.requestApproval(makeRequest(sessionId = "first")) }
            kotlinx.coroutines.yield()
            val d2 = async { repo.requestApproval(makeRequest(sessionId = "second")) }
            kotlinx.coroutines.yield()

            repo.pendingApproval.value!!.request.sessionId shouldBe "first"

            repo.respond("yes")
            d1.await() shouldBe "yes"

            repo.pendingApproval.value!!.request.sessionId shouldBe "second"

            repo.respond("no")
            d2.await() shouldBe "no"

            repo.pendingApproval.value.shouldBeNull()
        }

        test("respond with no active request does nothing") {
            val repo = DefaultApprovalRepository()
            repo.respond("yes") // should not throw
            repo.pendingApproval.value.shouldBeNull()
        }

        test("rejectAll with empty queue does nothing") {
            val repo = DefaultApprovalRepository()
            repo.rejectAll() // should not throw
            repo.pendingApproval.value.shouldBeNull()
        }
    })
