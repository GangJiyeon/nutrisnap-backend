# NutriSnap Backend: Feed, Comment, Like, and Share Link APIs

[한국어](README.md) | **English**

The 14 APIs I built for the Spring Boot backend of NutriSnap, a health-management app made by a team of two.

[Inference API repository](https://github.com/GangJiyeon/NutriSnap-ML) · [Case study](https://gangjiyeon.github.io/me.portfolio/nutrisnap.html)

**Stack:** Java 17, Spring Boot, MyBatis, PostgreSQL (Supabase)

```
Request → JWT interceptor (by my teammate) → Controller → Service (owner check, transaction) → MyBatis → PostgreSQL
Shared link (/api/public) → opened with a token, no login
```

## What I Fixed

**Permissions** — At first the API trusted the `userId` sent in the request body, so a caller could
act as another user. Every write endpoint now takes the author from the login token
(`@RequestAttribute("loginUser")`) and overwrites whatever the request sent.
([FeedController](src/main/java/com/example/demo/controller/FeedController.java))

**Query count** — Images were fetched per post, so N posts meant N+1 queries. They are now loaded
together with `IN`, fixing it at two queries per page.
([FeedServiceImpl](src/main/java/com/example/demo/service/FeedServiceImpl.java) ·
[FeedImageMapper.xml](src/main/resources/mapper/FeedImageMapper.xml))

**Responses** — The status in the body did not match the real HTTP status code. The two are now
aligned. ([Responses](src/main/java/com/example/demo/common/Responses.java))

## API

| Area | Endpoints |
|---|---|
| Feed | `POST /api/feeds` · `GET /api/feeds` · `GET /api/feeds/my` · `GET, PUT, DELETE /api/feeds/{feedId}` |
| Likes | `POST, GET /api/feeds/{feedId}/likes` |
| Comments | `POST, GET /api/feeds/{feedId}/comments` · `DELETE /api/feeds/{feedId}/comments/{commentId}` |
| Share links | `POST /api/shares` · `DELETE /api/shares/{token}` · `GET /api/public/shares/{token}` |

## Implementation

| Item | Details |
|---|---|
| Saving posts | Creating, editing, or deleting a post and its images happens in one transaction. Image order is saved ([FeedMapper.xml](src/main/resources/mapper/FeedMapper.xml)) |
| Likes | One API adds or removes a like and returns the count and the user's own status ([FeedLikeServiceImpl](src/main/java/com/example/demo/service/FeedLikeServiceImpl.java)) |
| Replies | Comments are loaded in one query and built into a tree with a `HashMap` ([FeedCommentServiceImpl](src/main/java/com/example/demo/service/FeedCommentServiceImpl.java)) |
| Share links | 32-character random token that expires after 30 days. Missing links return 404; expired or revoked links return 410. Only the creator can revoke a link ([PublicShareController](src/main/java/com/example/demo/controller/PublicShareController.java)) |
| Shared data | Nutrition, exercise, and weight records are stored in one table as `jsonb`, using a MyBatis TypeHandler I wrote ([JsonbTypeHandler](src/main/java/com/example/demo/mapper/typehandler/JsonbTypeHandler.java)) |

## Tests

There are ten unit tests, which run inside the team project.

| Target | What is checked |
|---|---|
| Opening share links (4) | 200 for a valid link, 404 for a missing one, 410 for expired and revoked ones |
| Creating and revoking share links (3) | 32-character token with 30-day expiry, unknown types rejected, only the owner can revoke |
| Feed (2) | Images loaded in one query, image query skipped when there are no posts |
| Comments (1) | Reply tree built from one query |

## Scope and Limitations

- The team repository is private, so only the code I wrote is here. The build file, configuration, and shared classes are not included, so **it does not run on its own.** Sign-up, login, JWT, and the meal-log API were written by my teammate.
- The like toggle reads first and then writes, so it does not handle simultaneous requests safely.
- The feed API has no upper limit on page size.
