# WebSocket Chat ERD

이 문서는 채팅/WebSocket 커밋 범위에서 추가된 채팅 도메인 테이블만 정리합니다.

## ERD

```mermaid
erDiagram
    CHAT_ROOMS ||--o{ CHAT_MESSAGES : contains

    CHAT_ROOMS {
        BIGINT id PK "auto increment"
        VARCHAR name "채팅방 이름"
        DATETIME created_at "생성일시"
        DATETIME modified_at "수정일시"
    }

    CHAT_MESSAGES {
        BIGINT id PK "auto increment"
        BIGINT chat_room_id FK "chat_rooms.id"
        VARCHAR sender_name "발신자명, max 30"
        VARCHAR content "메시지 내용, max 1000"
        DATETIME created_at "생성일시"
        DATETIME modified_at "수정일시"
    }
```

## Tables

### chat_rooms

| Column | Type | Key | Nullable | Description |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK | N | 채팅방 식별자 |
| name | VARCHAR |  | Y | 채팅방 이름. 생성 요청에서는 필수이며 최대 50자 |
| created_at | DATETIME |  | Y | `Timestamped` 공통 생성일시 |
| modified_at | DATETIME |  | Y | `Timestamped` 공통 수정일시 |

### chat_messages

| Column | Type | Key | Nullable | Description |
| --- | --- | --- | --- | --- |
| id | BIGINT | PK | N | 채팅 메시지 식별자 |
| chat_room_id | BIGINT | FK | N | 메시지가 속한 채팅방 ID |
| sender_name | VARCHAR(30) |  | N | 익명 발신자명 |
| content | VARCHAR(1000) |  | N | 메시지 본문 |
| created_at | DATETIME |  | Y | `Timestamped` 공통 생성일시 |
| modified_at | DATETIME |  | Y | `Timestamped` 공통 수정일시 |

## Relationship

| From | To | Cardinality | Description |
| --- | --- | --- | --- |
| chat_messages.chat_room_id | chat_rooms.id | N:1 | 하나의 채팅방은 여러 메시지를 가질 수 있습니다. |

## Notes

- `ChatMessage.chatRoom`은 `FetchType.LAZY`로 매핑되어 있습니다.
- 메시지 조회 Repository는 채팅방 정보를 함께 사용하기 위해 `JOIN FETCH m.chatRoom`을 사용합니다.
- 채팅방 목록은 `id DESC`로 조회합니다.
- 메시지 목록은 최신순으로 조회한 뒤 응답 전에 오래된 메시지부터 보이도록 역순으로 반환합니다.
