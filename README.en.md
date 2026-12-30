# NutriSnap Backend: Feed, Comments, Likes, Share Links

[한국어](README.md) | **English**

The 14 endpoints I built for the Spring Boot backend of NutriSnap, a health-management app made by a team of two.

[Inference API repository](https://github.com/GangJiyeon/NutriSnap-ML) · [Case study](https://gangjiyeon.github.io/me.portfolio/nutrisnap.html)

**Stack:** Java 17, Spring Boot, MyBatis, PostgreSQL (Supabase)

```
Request → JWT interceptor (by my teammate) → Controller → Service (owner check, transaction) → MyBatis → PostgreSQL
Shared link (/api/public) → opened with a token, no login
```

## Layout

```
src/main/java/com/example/demo/
├── controller/              # takes the author from the token, overwrites the request value
├── service/                 # owner checks, transaction boundaries
├── mapper/                  # MyBatis interfaces
│   └── typehandler/         # jsonb ↔ object conversion, written by hand
├── domain/
└── common/                  # response format
src/main/resources/mapper/   # SQL
src/test/java/               # 10 unit tests
```

The team repository is private, so only the code I wrote is here. The build file, configuration, and
shared classes are missing, so it does not run on its own. Sign-up, login, JWT, and the meal-log API
were written by my teammate.

## Where to Start

| Topic | Files |
|---|---|
| Permissions | `FeedController` → `FeedServiceImpl` |
| Feed queries and N+1 | `FeedServiceImpl#getAllFeeds` → `FeedImageMapper.xml` |
| Share links | `ShareController` → `ShareServiceImpl` → `PublicShareController` |
| jsonb storage | `JsonbTypeHandler` → `ShareMapper.xml` |

## Endpoints

| Area | Paths |
|---|---|
| Feed | `POST /api/feeds` · `GET /api/feeds` · `GET /api/feeds/my` · `GET, PUT, DELETE /api/feeds/{feedId}` |
| Likes | `POST, GET /api/feeds/{feedId}/likes` |
| Comments | `POST, GET /api/feeds/{feedId}/comments` · `DELETE /api/feeds/{feedId}/comments/{commentId}` |
| Share links | `POST /api/shares` · `DELETE /api/shares/{token}` · `GET /api/public/shares/{token}` |

## Design

**Author fixed by the token**
Trusting the `userId` in the request body lets a caller act as another user. Every write endpoint
takes the author from the login token (`@RequestAttribute("loginUser")`) and overwrites whatever
the request sent.

**N+1 removed from image loading**
Fetching images per post means N+1 queries for N posts. Post IDs are collected and loaded with a
single `IN`, then grouped in memory — two queries per page, however many posts. Page size has no
upper limit.

**Share links that open without an account**
So a recipient can read the records without signing up, `/api/public` is a separate path reached
with a 32-character random token that expires after 30 days. Missing tokens return 404; expired and
revoked ones return 410. Only the creator can revoke.

**Shared data in one jsonb column**
Nutrition, exercise, and weight records have different fields. Instead of separate tables they go
into one column as `jsonb`, with a MyBatis TypeHandler I wrote.

## Implementation

| Item | Details |
|---|---|
| Saving posts | A post and its images are created, edited, or deleted in one transaction. Image order is kept ([FeedMapper.xml](src/main/resources/mapper/FeedMapper.xml)) |
| Likes | One endpoint adds or removes a like and returns the count and the user's own state. It reads then writes, so simultaneous requests are not safe ([FeedLikeServiceImpl](src/main/java/com/example/demo/service/FeedLikeServiceImpl.java)) |
| Replies | Comments are loaded in one query and built into a tree with a `HashMap` ([FeedCommentServiceImpl](src/main/java/com/example/demo/service/FeedCommentServiceImpl.java)) |
| Responses | The status in the body matches the real HTTP status code ([Responses](src/main/java/com/example/demo/common/Responses.java)) |

## Tests

Ten unit tests, run inside the team project.

| Target | What is checked |
|---|---|
| Opening share links (4) | 200 for a valid link, 404 for a missing one, 410 for expired and revoked |
| Creating and revoking share links (3) | 32-character token with 30-day expiry, unknown types rejected, only the owner can revoke |
| Feed (2) | Images loaded in one query, image query skipped when there are no posts |
| Comments (1) | Reply tree built from one query |
