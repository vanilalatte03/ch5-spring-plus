# SPRING PLUS

## 익명 채팅(3-12)

Spring WebSocket과 STOMP를 사용해 채팅방 기반 익명 채팅 기능을 구현했습니다.

### 구현 내용

- 채팅방 생성 및 목록 조회 REST API
- 채팅방별 최근 메시지 조회 및 이전 메시지 조회 API
- STOMP 기반 실시간 메시지 발행 및 구독
- 채팅방과 채팅 메시지 JPA 엔티티 및 Repository
- 브라우저에서 바로 확인할 수 있는 정적 채팅 데모 페이지
- 채팅 API, WebSocket, 데모 페이지에 대한 인증 예외 처리
- `.env` 기반 JWT secret 설정 로딩

### 상세 문서

- [WebSocket Chat API](docs/API.md)
- [WebSocket Chat ERD](docs/ERD.md)

### 실행 전 설정

프로젝트 루트에 `.env` 파일을 생성하고 JWT secret 값을 설정합니다.

```properties
JWT_SECRET_KEY=your-jwt-secret-key
```

`.env` 파일은 Git에 포함되지 않도록 `.gitignore`에 등록되어 있습니다.

### 데모 페이지

애플리케이션 실행 후 아래 주소에서 채팅 데모를 확인할 수 있습니다.

```text
http://localhost:8080/chat.html
```

![채팅 데모 화면](docs/img.png)

### REST API

#### 채팅방 생성

```http
POST /api/chat/rooms
Content-Type: application/json

{
  "name": "general"
}
```

#### 채팅방 목록 조회

```http
GET /api/chat/rooms
```

#### 최근 메시지 조회

```http
GET /api/chat/rooms/{roomId}/messages?size=50
```

#### 특정 메시지 이전 목록 조회

```http
GET /api/chat/rooms/{roomId}/messages/before/{messageId}?size=50
```

`size`는 1보다 작으면 기본값 50으로 처리하고, 최대 100개까지 조회합니다.

### WebSocket / STOMP

WebSocket 연결 엔드포인트는 `/ws`이며 SockJS를 지원합니다.

| 구분 | 경로 | 설명 |
| --- | --- | --- |
| WebSocket endpoint | `/ws` | STOMP 연결 진입점 |
| Publish prefix | `/pub` | 클라이언트가 서버로 메시지를 발행하는 prefix |
| Subscribe prefix | `/sub` | 클라이언트가 서버 메시지를 구독하는 prefix |
| Message publish | `/pub/chat.send` | 채팅 메시지 전송 |
| Room subscribe | `/sub/chat/{roomId}` | 특정 채팅방 메시지 구독 |

메시지 전송 payload 예시는 아래와 같습니다.

```json
{
  "roomId": 1,
  "senderName": "익명",
  "content": "안녕하세요"
}
```

### 보안 설정

이번 채팅 기능은 데모 확인을 위해 아래 경로를 인증 없이 접근할 수 있도록 허용했습니다.

- `/api/chat/**`
- `/ws/**`
- `/chat.html`
- `/`
- `/favicon.ico`
