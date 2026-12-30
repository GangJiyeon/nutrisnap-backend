# NutriSnap Backend: 피드·댓글·좋아요·공유 링크 API

**한국어** | [English](README.en.md)

건강관리 앱 NutriSnap(2인 팀)의 Spring Boot 백엔드 중 직접 구현한 API 14개입니다.

[추론 API 저장소](https://github.com/GangJiyeon/NutriSnap-ML) · [프로젝트 소개](https://gangjiyeon.github.io/me.portfolio/nutrisnap.html)

**기술 스택:** Java 17, Spring Boot, MyBatis, PostgreSQL(Supabase)

```
요청 → JWT 인터셉터(팀원 구현) → Controller → Service(소유자 확인·트랜잭션) → MyBatis → PostgreSQL
공유 링크 조회(/api/public) → 로그인 없이 토큰으로 접근
```

## 직접 고친 것

**권한** — 처음에는 요청 본문의 `userId`를 그대로 믿었습니다. 다른 사용자 행세가 가능한 구조라,
모든 쓰기 엔드포인트에서 작성자를 로그인 토큰(`@RequestAttribute("loginUser")`)에서 가져와
요청값을 덮어쓰도록 바꿨습니다. ([FeedController](src/main/java/com/example/demo/controller/FeedController.java))

**조회 횟수** — 피드마다 이미지를 따로 조회해 게시글 N개면 쿼리가 N+1번이었습니다.
`IN`으로 묶어 페이지당 2번으로 고정했습니다.
([FeedServiceImpl](src/main/java/com/example/demo/service/FeedServiceImpl.java) ·
[FeedImageMapper.xml](src/main/resources/mapper/FeedImageMapper.xml))

**응답 형식** — 본문의 상태값과 실제 HTTP 상태 코드가 어긋나 있었습니다. 둘을 일치시켰습니다.
([Responses](src/main/java/com/example/demo/common/Responses.java))

## API

| 영역 | 엔드포인트 |
|---|---|
| 피드 | `POST /api/feeds` · `GET /api/feeds` · `GET /api/feeds/my` · `GET·PUT·DELETE /api/feeds/{feedId}` |
| 좋아요 | `POST·GET /api/feeds/{feedId}/likes` |
| 댓글 | `POST·GET /api/feeds/{feedId}/comments` · `DELETE /api/feeds/{feedId}/comments/{commentId}` |
| 공유 링크 | `POST /api/shares` · `DELETE /api/shares/{token}` · `GET /api/public/shares/{token}` |

## 구현

| 항목 | 내용 |
|---|---|
| 피드 저장 | 게시글과 이미지의 등록·수정·삭제를 트랜잭션 하나로 처리. 이미지 순서 저장 ([FeedMapper.xml](src/main/resources/mapper/FeedMapper.xml)) |
| 좋아요 | 한 API로 등록·취소하고 좋아요 수와 내 상태를 함께 반환 ([FeedLikeServiceImpl](src/main/java/com/example/demo/service/FeedLikeServiceImpl.java)) |
| 대댓글 | 댓글을 쿼리 1번으로 가져와 `HashMap`으로 트리 구성 ([FeedCommentServiceImpl](src/main/java/com/example/demo/service/FeedCommentServiceImpl.java)) |
| 공유 링크 | 32자 랜덤 토큰, 30일 후 만료. 없는 링크는 404, 만료·취소된 링크는 410. 만든 사람만 취소 가능 ([PublicShareController](src/main/java/com/example/demo/controller/PublicShareController.java)) |
| 공유 데이터 | 영양·운동·체중 기록을 테이블 하나에 `jsonb`로 저장. MyBatis TypeHandler 직접 구현 ([JsonbTypeHandler](src/main/java/com/example/demo/mapper/typehandler/JsonbTypeHandler.java)) |

## 테스트

단위 테스트 10개이며 팀 프로젝트 안에서 실행됩니다.

| 대상 | 확인하는 내용 |
|---|---|
| 공유 링크 조회 (4개) | 정상 200, 없는 링크 404, 만료 410, 취소 410 |
| 공유 링크 생성·취소 (3개) | 32자 토큰과 30일 만료, 허용하지 않는 종류 거부, 본인만 취소 |
| 피드 (2개) | 이미지를 쿼리 1번으로 조회, 게시글이 없으면 이미지 조회 생략 |
| 댓글 (1개) | 쿼리 1번으로 대댓글 트리 구성 |

## 범위와 한계

- 팀 저장소가 비공개라 제가 작성한 코드만 옮겼습니다. 빌드 파일·설정·공통 클래스가 빠져 있어 **단독으로는 실행되지 않습니다.** 회원가입·로그인·JWT·식사 기록 API는 팀원이 작성했습니다.
- 좋아요는 조회한 뒤 저장하는 방식이라 동시 요청을 안전하게 처리하지 못합니다.
- 피드 조회의 페이지 크기에 상한이 없습니다.
