# Endpoints

All requests to non-public endpoints include: `Authorization: Bearer <token>`.

The JWT should contain at least the `user_id` and role (`ADMIN` or `USER`).

Use ISO 8601 strings for `datetime` values.

`401 Unauthorized` is used for invalid JWT, `403 Forbidden` for when the user lacks required role(for example not an admin).

## Error responses

To keep things simple, error responses return just an HTTP error status code and a body with a single `error` string field. For example:

HTTP 401 Unauthorized
```json
{
  "error": "A valid bearer token is required."
}
```

HTTP 400 Bad Request
```json
{
  "error": "Password does not meet the requirements."
}
```

HTTP 409 Conflict
```json
{
  "error": "User with this id already exists."
}
```

etc.

## Public endpoints(No JWT required in header)

| Method | Path | Purpose | Request | Successful response | Possible errors |
|---|---|---|---|---|---|
| POST | `/api/auth/login` | Log in with username and password | `{ username: text, password: text }` | `200 OK`: `{ token: text }` | `400` invalid request; `401` invalid username or password |

## Auth endpoints

| Method | Path | Purpose | Request | Successful response | Possible errors |
|---|---|---|---|---|---|
| GET | `/api/auth/me` | Get the current authenticated user | - | `200 OK`: `{ userId: text, isAdmin: boolean, createdAt: datetime }` | `401` missing or invalid token |
| POST | `/api/auth/logout` | Log out the current user (JWT in header; no body) | - | `204 No Content` | `401` missing or invalid token |

## Admin/User endpoints

| Method | Path | Purpose | Request | Successful response | Possible errors |
|---|---|---|---|---|---|
| GET | `/api/materials` | List materials visible to the current user | - | `200 OK`: `[{ materialId: text, materialType: text, displayName: text, content: text, createdAt: datetime }]` | `401` missing or invalid token |
| GET | `/api/materials/{materialId}` | Fetch one material by id | `materialId` in the path | `200 OK`: `{ materialId: text, materialType: text, displayName: text, content: text, createdAt: datetime }` | `401` missing or invalid token; `404` not found or not accessible |
| POST | `/api/users/me/password` | Change the current user's password | `{ newPassword: text }` | `204 No Content` | `400` malformed body or invalid password; `401` missing or invalid token |

## Only Admin endpoints

| Method | Path | Purpose | Request | Successful response | Possible errors |
|---|---|---|---|---|---|
| GET | `/api/admin/users` | Get a list of all users | - | `200 OK`: `[{ userId: text, isAdmin: boolean, createdAt: datetime }]` | `401` missing or invalid token; `403` not an admin |
| GET | `/api/admin/users/{userId}` | Get one user by id | `userId` in the path | `200 OK`: `{ userId: text, isAdmin: boolean, createdAt: datetime }` | `401` missing or invalid token; `403` not an admin; `404` user not found |
| POST | `/api/admin/users` | Create a new user | `{ userId: text, temporaryPassword: text }` | `201 Created`: `{ userId: text, isAdmin: boolean, createdAt: datetime }` | `400` malformed body or invalid values; `401` missing or invalid token; `403` not an admin; `409` user ID already exists |
| DELETE | `/api/admin/users/{userId}` | Delete a user | `userId` in the path | `204 No Content` | `401` missing or invalid token; `403` not an admin; `404` user not found |
| PUT | `/api/admin/users/{userId}/password` | Change a user's password | `{ newPassword: text }`; `userId` in the path | `204 No Content` | `400` malformed body or invalid password; `401` missing or invalid token; `403` not an admin; `404` user not found |
| POST | `/api/admin/materials` | Create a material | `{ materialId: text, materialType: text, displayName: text, content: text }` | `201 Created`: `{ materialId: text, materialType: text, displayName: text, content: text, createdAt: datetime }` | `400` malformed body or invalid material fields/content; `401` missing or invalid token; `403` not an admin; `409` material ID already exists |
| PUT | `/api/admin/materials/{materialId}` | Update a material | `{ materialType: text, displayName: text, content: text }`; `materialId` in the path | `200 OK`: `{ materialId: text, materialType: text, displayName: text, content: text, createdAt: datetime }` | `400` malformed body or invalid material fields/content; `401` missing or invalid token; `403` not an admin; `404` material not found |
| DELETE | `/api/admin/materials/{materialId}` | Delete a material | `materialId` in the path | `204 No Content` | `401` missing or invalid token; `403` not an admin; `404` material not found |
| GET | `/api/admin/materials/{materialId}/access` | Read material access grants | `materialId` in the path | `200 OK`: `[{ userId: text, isAdmin: boolean, createdAt: datetime }]` | `401` missing or invalid token; `403` not an admin; `404` material not found |
| PUT | `/api/admin/materials/{materialId}/access` | Set material access | `{ userIds: [text] }`; `materialId` in the path | `204 No Content` | `400` malformed body or invalid/nonexistent user IDs; `401` missing or invalid token; `403` not an admin; `404` material not found |
