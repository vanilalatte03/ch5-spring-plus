# WebSocket Chat API

이 문서는 채팅/WebSocket 커밋 범위에서 추가된 채팅 API만 정리합니다.

## Summary

| Type | Method / Destination | Description |
| --- | --- | --- |
| REST | `POST /api/chat/rooms` | 채팅방 생성 |
| REST | `GET /api/chat/rooms` | 채팅방 목록 조회 |
| REST | `GET /api/chat/rooms/{roomId}/messages` | 채팅방 최근 메시지 조회 |
| REST | `GET /api/chat/rooms/{roomId}/messages/before/{messageId}` | 특정 메시지 이전 메시지 조회 |
| WebSocket | `/ws` | STOMP 연결 엔드포인트. SockJS 지원 |
| STOMP Publish | `/pub/chat.send` | 채팅 메시지 전송 |
| STOMP Subscribe | `/sub/chat/{roomId}` | 채팅방 메시지 구독 |

## Security

채팅 데모와 WebSocket 확인을 위해 아래 경로는 인증 없이 접근할 수 있습니다.

| Path | Policy |
| --- | --- |
| `/api/chat/**` | permitAll |
| `/ws/**` | permitAll |
| `/chat.html` | permitAll |
| `/` | permitAll |
| `/favicon.ico` | permitAll |

## REST API

### 채팅방 생성

```http
POST /api/chat/rooms
Content-Type: application/json
```

#### Request

| Field | Type | Required | Validation | Description |
| --- | --- | --- | --- | --- |
| name | String | Y | not blank, max 50 | 채팅방 이름 |

```json
{
  "name": "general"
}
```

#### Response

```json
{
  "id": 1,
  "name": "general",
  "createdAt": "2026-06-18T16:30:00"
}
```

### 채팅방 목록 조회

```http
GET /api/chat/rooms
```

#### Response

- `id` 내림차순으로 반환합니다.

```json
[
  {
    "id": 2,
    "name": "random",
    "createdAt": "2026-06-18T16:35:00"
  },
  {
    "id": 1,
    "name": "general",
    "createdAt": "2026-06-18T16:30:00"
  }
]
```

### 최근 메시지 조회

```http
GET /api/chat/rooms/{roomId}/messages?size=50
```

#### Path Variables

| Name | Type | Description |
| --- | --- | --- |
| roomId | Long | 채팅방 ID |

#### Query Parameters

| Name | Type | Required | Default | Rule |
| --- | --- | --- | --- | --- |
| size | int | N | 50 | 1보다 작으면 50, 100보다 크면 100으로 보정 |

#### Response

- 최근 메시지를 기준으로 조회하되, 응답은 오래된 메시지가 먼저 오도록 반환합니다.

```json
[
  {
    "id": 10,
    "roomId": 1,
    "senderName": "익명1",
    "content": "안녕하세요",
    "createdAt": "2026-06-18T16:40:00"
  },
  {
    "id": 11,
    "roomId": 1,
    "senderName": "익명2",
    "content": "반갑습니다",
    "createdAt": "2026-06-18T16:41:00"
  }
]
```

### 특정 메시지 이전 목록 조회

```http
GET /api/chat/rooms/{roomId}/messages/before/{messageId}?size=50
```

#### Path Variables

| Name | Type | Description |
| --- | --- | --- |
| roomId | Long | 채팅방 ID |
| messageId | Long | 기준 메시지 ID. 이 ID보다 작은 메시지를 조회 |

#### Query Parameters

| Name | Type | Required | Default | Rule |
| --- | --- | --- | --- | --- |
| size | int | N | 50 | 1보다 작으면 50, 100보다 크면 100으로 보정 |

#### Response

```json
[
  {
    "id": 8,
    "roomId": 1,
    "senderName": "익명1",
    "content": "이전 메시지",
    "createdAt": "2026-06-18T16:38:00"
  },
  {
    "id": 9,
    "roomId": 1,
    "senderName": "익명2",
    "content": "다음 이전 메시지",
    "createdAt": "2026-06-18T16:39:00"
  }
]
```

## WebSocket / STOMP

### Connection

| Item | Value |
| --- | --- |
| Endpoint | `/ws` |
| Protocol | STOMP over WebSocket |
| SockJS | 지원 |
| Allowed origins | `*` |
| Application destination prefix | `/pub` |
| Simple broker prefix | `/sub` |

### 메시지 발행

클라이언트는 `/pub/chat.send`로 메시지를 발행합니다. 서버의 `@MessageMapping("/chat.send")`에서 메시지를 저장한 뒤 해당 채팅방 구독자에게 브로드캐스트합니다.

```text
SEND /pub/chat.send
```

#### Payload

| Field | Type | Required | DTO Constraint | Description |
| --- | --- | --- | --- | --- |
| roomId | Long | Y | not null | 메시지를 보낼 채팅방 ID |
| senderName | String | Y | not blank, max 30 | 익명 발신자명 |
| content | String | Y | not blank, max 1000 | 메시지 본문 |

```json
{
  "roomId": 1,
  "senderName": "익명",
  "content": "안녕하세요"
}
```

### 메시지 구독

클라이언트는 `/sub/chat/{roomId}`를 구독합니다. 같은 채팅방으로 발행된 메시지가 저장된 뒤 아래 응답 형태로 전달됩니다.

```text
SUBSCRIBE /sub/chat/1
```

#### Message Body

```json
{
  "id": 12,
  "roomId": 1,
  "senderName": "익명",
  "content": "안녕하세요",
  "createdAt": "2026-06-18T16:45:00"
}
```

## Client Flow

1. `POST /api/chat/rooms`로 채팅방을 생성하거나 `GET /api/chat/rooms`로 기존 채팅방을 선택합니다.
2. `/ws`에 STOMP로 연결합니다.
3. `/sub/chat/{roomId}`를 구독합니다.
4. 필요하면 `GET /api/chat/rooms/{roomId}/messages`로 최근 메시지를 먼저 불러옵니다.
5. 메시지를 보낼 때 `/pub/chat.send`로 payload를 발행합니다.
6. 서버는 메시지를 저장하고 `/sub/chat/{roomId}`로 저장된 메시지를 브로드캐스트합니다.

## Error Behavior

- 존재하지 않는 `roomId`로 메시지를 전송하면 `InvalidRequestException("Chat room not found")`가 발생합니다.
- REST 요청의 request body validation은 `jakarta.validation` 제약 조건을 따릅니다.
- 메시지 조회의 `size`는 서비스 계층에서 1 이상 100 이하로 보정됩니다.
