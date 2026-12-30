# NutriSnap Backend: 피드·댓글·좋아요·공유 링크

**한국어** | [English](README.en.md)

건강관리 앱 NutriSnap(2인 팀)의 Spring Boot 백엔드 중 직접 구현한 엔드포인트 14개입니다.

[추론 API 저장소](https://github.com/GangJiyeon/NutriSnap-ML) · [프로젝트 소개](https://gangjiyeon.github.io/me.portfolio/nutrisnap.html)

**기술 스택:** Java 17, Spring Boot, MyBatis, PostgreSQL(Supabase)

```
요청 → JWT 인터셉터(팀원 구현) → Controller → Service(소유자 확인·트랜잭션) → MyBatis → PostgreSQL
공유 링크 조회(/api/public) → 로그인 없이 토큰으로 접근
```

## 구조

```
src/main/java/com/example/demo/
├── controller/              # 토큰에서 작성자를 받아 요청값을 덮어씀
├── service/                 # 소유자 검증, 트랜잭션 경계
├── mapper/                  # MyBatis 인터페이스
│   └── typehandler/         # jsonb ↔ 객체 변환 직접 구현
├── domain/
└── common/                  # 응답 포맷
src/main/resources/mapper/   # SQL
src/test/java/               # 단위 테스트 10개
```

팀 저장소가 비공개라 제가 작성한 코드만 옮겼습니다. 빌드 파일·설정·공통 클래스가 빠져 있어
단독으로는 실행되지 않습니다. 회원가입·로그인·JWT·식사 기록 API는 팀원이 작성했습니다.

## 읽는 순서

| 내용 | 파일 |
|---|---|
| 권한 처리 | `FeedController` → `FeedServiceImpl` |
| 피드 조회와 N+1 | `FeedServiceImpl#getAllFeeds` → `FeedImageMapper.xml` |
| 공유 링크 | `ShareController` → `ShareServiceImpl` → `PublicShareController` |
| jsonb 저장 | `JsonbTypeHandler` → `ShareMapper.xml` |

## 엔드포인트

| 영역 | 경로 |
|---|---|
| 피드 | `POST /api/feeds` · `GET /api/feeds` · `GET /api/feeds/my` · `GET·PUT·DELETE /api/feeds/{feedId}` |
| 좋아요 | `POST·GET /api/feeds/{feedId}/likes` |
| 댓글 | `POST·GET /api/feeds/{feedId}/comments` · `DELETE /api/feeds/{feedId}/comments/{commentId}` |
| 공유 링크 | `POST /api/shares` · `DELETE /api/shares/{token}` · `GET /api/public/shares/{token}` |

## 설계

**토큰 기준 작성자 확정**
요청 본문의 `userId`를 믿으면 다른 사용자 행세가 가능합니다. 쓰기 엔드포인트는 모두 작성자를
로그인 토큰(`@RequestAttribute("loginUser")`)에서 받아 요청값을 덮어씁니다.

**이미지 조회 N+1 제거**
게시글마다 이미지를 조회하면 N개에 쿼리가 N+1번 나갑니다. 게시글 ID를 모아 `IN` 한 번으로
가져오고 메모리에서 묶습니다. 게시글 수와 무관하게 페이지당 2회입니다. 페이지 크기에는 상한을
두지 않았습니다.

**계정 없이 열리는 공유 링크**
받는 사람이 가입하지 않아도 보도록 `/api/public` 경로를 따로 뒀습니다. 32자 랜덤 토큰, 30일 만료.
없는 토큰은 404, 만료·취소는 410으로 나눕니다. 취소는 만든 사람만 가능합니다.

**공유 데이터 jsonb 단일 컬럼**
영양·운동·체중은 기록마다 필드가 다릅니다. 테이블을 나누지 않고 한 컬럼에 `jsonb`로 담았습니다.
MyBatis TypeHandler는 직접 구현했습니다.

## 구현

| 항목 | 내용 |
|---|---|
| 피드 저장 | 게시글과 이미지의 등록·수정·삭제를 트랜잭션 하나로 처리. 이미지 순서 저장 ([FeedMapper.xml](src/main/resources/mapper/FeedMapper.xml)) |
| 좋아요 | 한 엔드포인트로 등록·취소하고 좋아요 수와 내 상태를 함께 반환. 조회 후 저장이라 동시 요청은 안전하지 않음 ([FeedLikeServiceImpl](src/main/java/com/example/demo/service/FeedLikeServiceImpl.java)) |
| 대댓글 | 댓글을 쿼리 1번으로 가져와 `HashMap`으로 트리 구성 ([FeedCommentServiceImpl](src/main/java/com/example/demo/service/FeedCommentServiceImpl.java)) |
| 응답 형식 | 본문의 상태값과 실제 HTTP 상태 코드를 일치시킴 ([Responses](src/main/java/com/example/demo/common/Responses.java)) |

## 테스트

단위 테스트 10개이며 팀 프로젝트 안에서 실행됩니다.

| 대상 | 확인하는 내용 |
|---|---|
| 공유 링크 조회 (4개) | 정상 200, 없는 링크 404, 만료 410, 취소 410 |
| 공유 링크 생성·취소 (3개) | 32자 토큰과 30일 만료, 허용하지 않는 종류 거부, 본인만 취소 |
| 피드 (2개) | 이미지를 쿼리 1번으로 조회, 게시글이 없으면 이미지 조회 생략 |
| 댓글 (1개) | 쿼리 1번으로 대댓글 트리 구성 |
