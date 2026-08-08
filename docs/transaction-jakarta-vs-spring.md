# Transactional: jakarta vs Spring

## 결론

Spring 프로젝트라면 **`org.springframework.transaction.annotation.Transactional`** 사용 권장.

## 비교

| 항목                        | `jakarta.transaction.Transactional`                                | `org.springframework.transaction.annotation.Transactional` |
|-----------------------------|--------------------------------------------------------------------|------------------------------------------------------------|
| 출처                        | Jakarta EE 표준 (JTA 스펙)                                         | Spring Framework 고유                                      |
| 동작 방식                   | Spring이 감지해서 자체 프록시로 처리 (JTA 컨테이너 직접 처리 아님) | Spring AOP 기반, Spring과 100% 호환                        |
| propagation 옵션            | 단순 (`TxType` 정도)                                               | 풍부 (REQUIRED, REQUIRES_NEW, NESTED 등)                   |
| isolation                   | ❌                                                                 | ✅                                                         |
| readOnly                    | ❌                                                                 | ✅                                                         |
| rollbackFor / noRollbackFor | ❌                                                                 | ✅                                                         |
| timeout                     | ❌                                                                 | ✅                                                         |

## 왜 Spring 버전을 권장하는가

1. 기능이 훨씬 풍부함 (`readOnly`, `rollbackFor` 등 실무에서 자주 사용)
2. Spring 생태계 문서/커뮤니티 자료가 압도적으로 많음
3. `jakarta.transaction.Transactional`은 JTA 컨테이너 (WildFly 등)로 마이그레이션하거나 프레임워크 종속성을 최소화하려는 경우에만 고려

## 주의사항

- 두 어노테이션을 **혼용하면 혼란** → 팀 컨벤션으로 하나만 사용하도록 통일
- IDE 자동완성 시 `jakarta.transaction.Transactional`이 먼저 제안되는 경우가 있어 실수로 잘못 import하기 쉬움