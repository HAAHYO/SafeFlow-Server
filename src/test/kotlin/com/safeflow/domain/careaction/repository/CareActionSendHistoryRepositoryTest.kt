package com.safeflow.domain.careaction.repository

import com.safeflow.domain.careaction.entity.CareAction
import com.safeflow.domain.careaction.entity.CareActionSendHistory
import com.safeflow.domain.customer.entity.Customer
import com.safeflow.domain.customer.repository.CustomerRepository
import com.safeflow.domain.transaction.repository.TransactionRepository
import com.safeflow.support.TestFixtures
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.test.context.ActiveProfiles
import java.time.LocalDateTime
import kotlin.test.assertEquals

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class CareActionSendHistoryRepositoryTest(
    @Autowired private val em: EntityManager,
    @Autowired private val customerRepository: CustomerRepository,
    @Autowired private val transactionRepository: TransactionRepository,
    @Autowired private val careActionRepository: CareActionRepository,
    @Autowired private val sendHistoryRepository: CareActionSendHistoryRepository,
) {
    @Test
    fun `발송 이력은 해당 케어 액션 것만 생성 시각 최신순이고 같은 시각이면 id 가 큰 것이 먼저다`() {
        val customer = customerRepository.saveAndFlush(customer())
        val careAction = careAction(customer)
        val other = careAction(customer)
        val first = sendHistoryRepository.save(history(careAction))
        val second = sendHistoryRepository.save(history(careAction))
        val third = sendHistoryRepository.save(history(careAction))
        sendHistoryRepository.save(history(other))
        em.flush()
        setCreatedAt(first, LocalDateTime.of(2026, 1, 1, 12, 0, 0))
        setCreatedAt(second, LocalDateTime.of(2026, 1, 1, 10, 0, 0))
        setCreatedAt(third, LocalDateTime.of(2026, 1, 1, 10, 0, 0))
        em.clear()

        val ids = sendHistoryRepository.findAllByCareActionIdOrderByCreatedAtDescIdDesc(careAction.id!!).map { it.id }

        assertEquals(listOf(first.id, third.id, second.id), ids)
    }

    private fun setCreatedAt(
        history: CareActionSendHistory,
        createdAt: LocalDateTime,
    ) {
        em
            .createNativeQuery("update care_action_send_history set created_at = :createdAt where id = :id")
            .setParameter("createdAt", createdAt)
            .setParameter("id", history.id)
            .executeUpdate()
    }

    private fun history(careAction: CareAction) =
        CareActionSendHistory(
            careAction = careAction,
            sentBy = "crm_marketer",
            sentAt = LocalDateTime.of(2026, 1, 1, 9, 0, 0),
            recommendedProduct = careAction.recommendedProduct,
            actionMessage = careAction.actionMessage,
            careActionVersion = 0,
        )

    private fun careAction(customer: Customer) =
        careActionRepository.saveAndFlush(
            CareAction(
                transaction = transactionRepository.saveAndFlush(transaction(customer)),
                recommendedProduct = "우대 적금",
                actionMessage = "안내 메시지",
            ),
        )

    private fun customer() = TestFixtures.customer(accountNumber = "110-000-000001")

    private fun transaction(customer: Customer) = TestFixtures.transaction(customer)
}
