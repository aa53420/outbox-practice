# Outbox Pattern 연습 프로젝트

## dual-write 문제

"주문을 DB에 저장한 뒤, 곧바로 메시지 브로커에 이벤트를 발행"하면 다음 불일치가 생길 수 있습니다.

- DB 커밋은 됐는데 브로커 발행이 실패 → 이벤트 유실
- 브로커 발행은 됐는데 DB 커밋이 롤백 → 유령 이벤트

두 개의 저장소 (DB + 브로커)에 원자적으로 쓸 수 없기 때문에 생기는 **dual-write 문제**입니다. Outbox 패턴은 이 문제를 이렇게 해결합니다.

1. **Atomic 저장** — 비즈니스 데이터 (주문)와 "발행할 이벤트"를 **같은 DB 트랜잭션**으로 함께 커밋한다. 둘 중 하나만 저장되는 일이 없다.
2. **Relay가 나중에 발행** — 커밋된 outbox row를 별도 폴러가 읽어 "발행"하고 `PROCESSED`로 표시한다.

여기서 **"발행"은 특정 브로커 (Kafka 등)가 아니라 "메시지를 외부로 내보냈다"는 행위 그 자체**입니다. 그래서 이 연습에서는 발행 대상을 **로그 출력 (가짜 발행)** 으로 두되,
`EventPublisher` 인터페이스로 추상화해 나중에 Kafka 등으로 교체 가능하게 합니다. 브로커 인프라가 패턴의 본질을 가리지 않도록 하는 것이 목적입니다.

## 시나리오

**주문 생성 → `OrderCreated` 이벤트**

`POST /orders`로 주문을 저장할 때, 같은 트랜잭션에서 `OrderCreated` 이벤트를 outbox 테이블에 함께 기록합니다. 이후 relay가 주기적으로 outbox를 읽어 발행합니다.

## 아키텍처

```mermaid
flowchart TB
    Client([Client])
    OrdersTable[("orders 테이블")]
    OutboxTable[("outbox 테이블")]
    Kafka[["Kafka topic<br/>order-events"]]

    subgraph TX["① 하나의 DB 트랜잭션 — OrderCreateService.createOrder() (@Transactional)"]
        direction LR
        Controller["OrderController<br/>POST /api/v1/orders"]
        Service["OrderCreateService"]
        Controller --> Service
    end

    Client --> Controller
    Service -->|"OrderRepository.save()"| OrdersTable
    Service -->|"OutboxRepository.save()<br/>status = PENDING"| OutboxTable

    subgraph RELAY["② 별도 흐름 — relay 폴링 (5초 주기)"]
        direction LR
        Scheduler["OutboxScheduler<br/>@Scheduled(fixedDelay)"]
        RelayService["OutboxRelayService<br/>relayPendingEvents()"]
        Scheduler --> RelayService
    end

    OutboxTable -.->|"findPendingEvents()<br/>status = PENDING"| RelayService
    RelayService -->|"OutboxEventPublisher.publish()<br/>(KafkaOutboxEventPublisher)"| Kafka
    RelayService -->|"markProcessed() 후 save()<br/>status = PROCESSED"| OutboxTable

    Kafka --> Consumer["KafkaSampleConsumer<br/>@KafkaListener"]
```

## 멀티 인스턴스시 릴레이 중복처리
단일 인스턴스에선 문제가 없지만, 멀티 인스턴스로 운영되면 동시 같은 Pending 데이터를 취득할 문제가 생김

### FOR UPDATE SKIP LOCKED 처리
네이티브 쿼리로 힌트를 제공

### 릴레이 서비스 분리
릴레이 서비스는 트래픽이 늘어나는 개념이 아니기에 하나의 인스턴스로 운영이 가능

### CDC (Change Data Capture)

