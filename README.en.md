# NutriSnap Backend: Feed, Comment, Like, and Share Link APIs

[한국어](README.md) | **English**

The 14 APIs I built for the Spring Boot backend of NutriSnap, a health-management app made by a team of two. The team repository is private, so only the code I wrote is here. It does not run on its own because the build file and shared classes are not included.

[Inference API repository](https://github.com/GangJiyeon/NutriSnap-ML) · [Case study](https://gangjiyeon.github.io/me.portfolio/nutrisnap.html)

**Stack:** Java 17, Spring Boot, MyBatis, PostgreSQL (Supabase)

```
Request → JWT interceptor (by my teammate) → Controller → Service (owner check, transaction) → MyBatis → PostgreSQL
Shared link (/api/public) → opened with a token, no login
```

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
| Feed images | Two queries per page, however many posts it has. Images are loaded together with `IN` ([FeedServiceImpl](src/main/java/com/example/demo/service/FeedServiceImpl.java)) |
| Replies | Comments are loaded in one query and built into a tree with a `HashMap` ([FeedCommentServiceImpl](src/main/java/com/example/demo/service/FeedCommentServiceImpl.java)) |
| Share links | 32-character random token that expires after 30 days. Missing links return 404; expired or revoked links return 410 ([PublicShareController](src/main/java/com/example/demo/controller/PublicShareController.java)) |
| Shared data | Nutrition, exercise, and weight records are stored in one table as `jsonb`, using a MyBatis TypeHandler I wrote ([JsonbTypeHandler](src/main/java/com/example/demo/mapper/typehandler/JsonbTypeHandler.java)) |
| Permissions | The author comes from the login token, and only the owner can edit or delete |

At first, the API trusted the `userId` sent in the request, so a caller could act as another user. I changed it to use the login token.

## Tests

Ten unit tests cover share link expiry and revocation, owner checks, the number of image queries, and the comment tree. They run inside the team project.

## Limitations

- The like toggle reads first and then writes, so it does not handle simultaneous requests safely.
- The feed API has no upper limit on page size.
