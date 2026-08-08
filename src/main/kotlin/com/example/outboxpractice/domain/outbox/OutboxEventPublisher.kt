package com.example.outboxpractice.domain.outbox

interface OutboxEventPublisher {
    /**
     * @throws OutboxEventPublishException 발행 실패 시. 호출자는 이 경우 outbox row 를 PROCESSED로 표시하면 안 됨.
     */
    fun publish(event: Outbox)
}