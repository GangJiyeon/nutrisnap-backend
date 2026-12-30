# NutriSnap Backend: 피드·댓글·좋아요·공유 링크 API

**한국어** | [English](README.en.md)

건강관리 앱 NutriSnap(2인 팀)의 Spring Boot 백엔드 중 직접 구현한 API 14개입니다. 팀 저장소가 비공개라 제가 작성한 코드만 옮겼습니다. 빌드 파일과 공통 클래스가 빠져 있어 단독으로는 실행되지 않습니다.

[추론 API 저장소](https://github.com/GangJiyeon/NutriSnap-ML) · [프로젝트 소개](https://gangjiyeon.github.io/me.portfolio/nutrisnap.html)

**기술 스택:** Java 17, Spring Boot, MyBatis, PostgreSQL(Supabase)

```
요청 → JWT 인터셉터(팀원 구현) → Controller → Service(소유자 확인·트랜잭션) → MyBatis → PostgreSQL
공유 링크 조회(/api/public) → 로그인 없이 토큰으로 접근
```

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
| 피드 이미지 | 게시글 수와 관계없이 페이지당 쿼리 2번. 이미지를 `IN`으로 한 번에 조회 ([FeedServiceImpl](src/main/java/com/example/demo/service/FeedServiceImpl.java)) |
| 대댓글 | 댓글을 쿼리 1번으로 가져와 `HashMap`으로 트리 구성 ([FeedCommentServiceImpl](src/main/java/com/example/demo/service/FeedCommentServiceImpl.java)) |
| 공유 링크 | 32자 랜덤 토큰, 30일 후 만료. 없는 링크는 404, 만료·취소된 링크는 410 ([PublicShareController](src/main/java/com/example/demo/controller/PublicShareController.java)) |
| 공유 데이터 | 영양·운동·체중 기록을 테이블 하나에 `jsonb`로 저장. MyBatis TypeHandler 직접 구현 ([JsonbTypeHandler](src/main/java/com/example/demo/mapper/typehandler/JsonbTypeHandler.java)) |
| 권한 | 작성자를 로그인 토큰에서 가져오고, 수정·삭제는 본인만 가능 |

권한은 처음에 요청의 `userId`를 그대로 믿는 구조였습니다. 다른 사람 행세를 할 수 있어 토큰 기준으로 바꿨습니다.

## 테스트

단위 테스트 10개로 공유 링크 만료·취소, 본인 확인, 이미지 쿼리 횟수, 댓글 트리를 확인합니다. 팀 프로젝트 안에서 실행됩니다.

## 한계

- 좋아요는 조회한 뒤 저장하는 방식이라 동시 요청을 안전하게 처리하지 못합니다.
- 피드 조회의 페이지 크기에 상한이 없습니다.
