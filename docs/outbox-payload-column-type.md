# outbox.payload 컬럼 타입: `jsonb`가 아니라 `text`

## 배경

`outbox` 테이블의 `payload` 컬럼은 relay가 그대로 읽어서 발행(Kafka 등으로 전송)할 JSON 문자열을 담는다. 처음엔 "JSON을 담는 컬럼이니 당연히 `jsonb`가 맞겠지"라는 생각으로 `jsonb` + Hibernate `@JdbcTypeCode(SqlTypes.JSON)`를 사용했다.

## 검증 과정

`@JdbcTypeCode(SqlTypes.JSON)` 없이 평범한 `String` 필드로 `jsonb` 컬럼에 매핑을 시도하자 타입 에러가 발생했다. Hibernate는 애노테이션이 없으면 `String` 필드를 기본적으로 `varchar`로 다루려 하는데, PostgreSQL JDBC 드라이버는 `varchar` 파라미터를 `jsonb` 컬럼에 그대로 바인딩하는 걸 허용하지 않는다. `@JdbcTypeCode(SqlTypes.JSON)`을 붙이면 이 바인딩 문제는 해결된다.

다만 "이중 인코딩(문자열이 JSON 문자열로 한 번 더 감싸지는 문제)이 생기지 않는지"와 "저장한 문자열이 그대로 보존되는지"를 직접 테스트로 확인했다.

```kotlin
val original = """{"foo":"bar","num":1}"""
// 저장 후 재조회
```

결과:

```
저장한 원본:   {"foo":"bar","num":1}
DB/재조회 값:  {"foo": "bar", "num": 1}
```

**이중 인코딩은 발생하지 않았다.** 하지만 `jsonb`는 텍스트를 그대로 저장하지 않고 **파싱해서 내부 바이너리 형태로 저장**하기 때문에, 다시 텍스트로 꺼내면 PostgreSQL의 표준 포맷(콜론/콤마 뒤 공백 추가 등)으로 재구성된다. 즉 **내용은 동일하지만 바이트 단위로 원본과 동일한 문자열이 아니다.**

## 결정

`payload` 컬럼은 `jsonb` 대신 **`text`** 를 사용한다. Hibernate 매핑도 `@JdbcTypeCode(SqlTypes.JSON)` 없이 평범한 `String` 필드로 둔다.

## 이유

1. **outbox의 `payload`는 SQL로 들여다볼 대상이 아니라, 그대로 재발행할 opaque(불투명한) 블롭이다.** `payload->>'field'` 같은 JSON 내부 쿼리를 outbox 테이블에 걸 일이 설계상 없다 — 있다면 그 자체로 설계가 잘못됐다는 신호다.
2. `jsonb`가 주는 이점(구조 검증, 내부 인덱싱/쿼리)은 전부 "테이블 내용을 SQL로 조회하고 싶다"는 니즈에서 나오는데, outbox엔 그 니즈가 없다.
3. 반면 `jsonb`를 쓰면 원본 바이트 보존을 포기하게 된다. relay가 이 값을 그대로 메시지로 내보내야 하는 구조에서, "내가 만든 JSON 문자열이 정확히 그대로 나간다"는 보장이 조회 성능/쿼리 편의성보다 중요하다.
4. `text`는 저장한 문자열을 1바이트도 바꾸지 않고 그대로 돌려준다.
