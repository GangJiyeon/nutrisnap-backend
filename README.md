# NutriSnap Backend: feed, comments, likes, share links

My part of the Spring Boot backend of NutriSnap, a health-management app for tracking meals, exercise, weight, and water intake. Two developers built it.
The team repository is private, so this repository contains only the code I wrote.

**It does not run on its own.** The build file, configuration, and shared classes such as `ResponseClass`, `UserAccount`, and the JWT interceptor stay in the team repository. Sign-up, login, JWT, and the meal-log API were written by my teammate.

**Stack:** Java 17, Spring Boot, MyBatis, PostgreSQL

## API (14 endpoints)

| Area | Endpoints |
| --- | --- |
| Feed | `POST /api/feeds` · `GET /api/feeds` · `GET /api/feeds/my` · `GET /api/feeds/{feedId}` · `PUT /api/feeds/{feedId}` · `DELETE /api/feeds/{feedId}` |
| Likes | `POST /api/feeds/{feedId}/likes` (toggle) · `GET /api/feeds/{feedId}/likes` |
| Comments | `POST /api/feeds/{feedId}/comments` · `GET /api/feeds/{feedId}/comments` · `DELETE /api/feeds/{feedId}/comments/{commentId}` |
| Share links | `POST /api/shares` · `DELETE /api/shares/{token}` · `GET /api/public/shares/{token}` (no login) |

## Design notes

- **Feed images without N+1:** a page of posts is loaded first, then all of its images in one `IN` query. Two queries per page, whatever the number of posts.
- **Comment tree in one query:** all comments of a post come back at once and are linked to their parents through a `HashMap`.
- **Share links:** a 32-character random token, valid for 30 days and revocable only by its owner. A missing link returns 404; an expired or revoked link returns 410.
- **One table for three record types:** nutrition, exercise, and weight snapshots are stored as PostgreSQL `jsonb` through a custom MyBatis type handler.
- **Ownership:** the author comes from the login token, not from a user ID in the request.

## Known limitation

The like toggle checks and then inserts, so two concurrent requests can both insert. It needs a unique constraint on `(feed_id, user_id)`.

## Tests

Unit tests under `src/test` cover share expiry and revocation, owner checks, the single image query, and the comment tree. They run inside the team project.

## Related

- Inference API and model: https://github.com/GangJiyeon/NutriSnap-ML
- Case study: https://gangjiyeon.github.io/me.portfolio/nutrisnap.html
