## JPA 엔티티 `val`/`var` 경고 — 리플렉션에 의한 추상화 누수

### 증상
Kotlin JPA 엔티티에서 `val` 필드에 대해 IntelliJ가 다음 경고를 띄움:

> 'val' properties in JPA entities are not truly immutable — they will be modified by Jakarta Persistence provider via reflection.

### 원인
- Kotlin `val`은 컴파일 시 `private final` 필드 + getter로 생성됨.
- Hibernate(JPA 프로바이더)는 DB에서 엔티티를 읽어올 때 기본 생성자로 객체를 만든 후, `Field.setAccessible(true)`를 통해 **리플렉션으로 `final` 필드에 강제로 값을 주입**함.
- 즉, Kotlin 타입 시스템 상으로는 불변(`val`)이지만, JVM/런타임 레벨에서는 리플렉션으로 우회되어 실제로는 불변이 보장되지 않음.
- **추상화 누수(leaky abstraction)**: Kotlin의 불변성 추상화가 JPA/Hibernate의 구현 방식(리플렉션 기반 필드 접근) 앞에서 완전히 지켜지지 않는 경우.

### 결론 / 대응
- 에러 아님, 정보성 경고. 무시해도 실제 동작에는 문제 없음.
- 판단 기준: **"도메인 로직상 이 필드가 실제로 변경되어야 하는가?"**
    - 생성 후 절대 안 바뀌는 필드(`id`, `createdAt` 등) → `val` 유지 (Hibernate가 초기화 시 1회만 리플렉션으로 채움)
    - 실제로 상태가 바뀌는 필드(`status` 등) → `var` 사용
- 경고 자체가 거슬리면 IntelliJ에서 해당 inspection 끄거나 `@Suppress`로 억제 가능하나, 굳이 끌 필요 없음.

### 참고
- 이 문제는 Hibernate가 **필드 접근(field access)** 전략을 쓸 때 주로 해당됨 (`@Id`가 필드에 붙어있으면 필드 접근).
- JPA 스펙상 no-arg 생성자가 필요하며, `kotlin("plugin.jpa")` 컴파일러 플러그인을 쓰면 자동 생성됨.
- 실제 세계의 객체를 표현하기 위함과 도구를 사용하기위함의 trade-off 로 생각함. 하지만, 코드는 실제세계를 반영해야한다 생각