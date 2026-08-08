package com.example.outboxpractice.domain.outbox

class OutboxEventPublishException(cause: Throwable) : RuntimeException(cause)
