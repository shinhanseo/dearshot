import assert from "node:assert/strict";
import { randomUUID } from "node:crypto";
import { after, before, beforeEach, describe, it } from "node:test";
import { eq, sql } from "drizzle-orm";
import pino from "pino";
import request from "supertest";
import { createApp } from "../../src/app.js";
import { AuthService } from "../../src/auth/auth-service.js";
import { FakeGoogleIdentityVerifier } from "../../src/auth/google/fake-google-identity-verifier.js";
import { GoogleAuthService } from "../../src/auth/google/google-auth-service.js";
import type { VerifiedGoogleIdentity } from "../../src/auth/google/google-identity-verifier.js";
import { FakeKakaoIdentityVerifier } from "../../src/auth/kakao/fake-kakao-identity-verifier.js";
import { KakaoAuthService } from "../../src/auth/kakao/kakao-auth-service.js";
import type { VerifiedKakaoIdentity } from "../../src/auth/kakao/kakao-identity-verifier.js";
import { SocialIdentityAuthService } from "../../src/auth/social-identity-auth-service.js";
import { TokenService } from "../../src/auth/token-service.js";
import type { AuthConfig, DatabaseConfig } from "../../src/config/environment.js";
import {
  closeDatabaseConnection,
  createDatabaseConnection,
  type DatabaseConnection,
  verifyDatabaseConnection,
} from "../../src/db/client.js";
import {
  accountDeletionRequests,
  authIdentities,
  oauthNonceUses,
  refreshSessions,
  userPreferences,
  users,
} from "../../src/db/schema/identity.js";

const databaseUrl = process.env.TEST_DATABASE_URL;
if (!databaseUrl) throw new Error("TEST_DATABASE_URL is required for database tests.");

const databaseConfig: DatabaseConfig = {
  connectionString: databaseUrl,
  maxConnections: 8,
  connectionTimeoutMillis: 5_000,
  idleTimeoutMillis: 5_000,
};

const authConfig: AuthConfig = {
  accessTokenSecret: "database-test-secret-with-at-least-32-characters",
  issuer: "dearshot-api-database-test",
  audience: "dearshot-android-database-test",
  accessTokenTtlSeconds: 900,
  refreshTokenTtlSeconds: 2_592_000,
};

const guestLimits = {
  sceneAnalysesPerDay: 7,
  photoFeedbacksPerDay: 13,
};

const logger = pino({ level: "silent" });
let connection: DatabaseConnection;
let authService: AuthService;
let tokenService: TokenService;
let googleAuthService: GoogleAuthService;
let kakaoAuthService: KakaoAuthService;
const googleIdentities = new Map<string, VerifiedGoogleIdentity>();
const kakaoIdentities = new Map<string, VerifiedKakaoIdentity>();

function createTestApp() {
  return createApp({
    logger,
    checkDatabase: () => verifyDatabaseConnection(connection.pool),
    auth: { authService, googleAuthService, kakaoAuthService, tokenService },
  });
}

async function createGuest(installationId = randomUUID()) {
  const response = await request(createTestApp()).post("/api/v1/auth/guest").send({
    installationId,
    locale: "ko-KR",
    appVersion: "1.0.0",
  });
  assert.equal(response.status, 201, JSON.stringify(response.body));
  assert.equal(response.headers["cache-control"], "no-store");
  assert.equal(response.headers.pragma, "no-cache");
  return response.body;
}

describe("authentication database flows", { concurrency: 1 }, () => {
  before(async () => {
    connection = createDatabaseConnection(databaseConfig, logger);
    tokenService = new TokenService(authConfig);
    authService = new AuthService(connection.db, tokenService, authConfig, guestLimits);
    const socialIdentityAuthService = new SocialIdentityAuthService(
      connection.db,
      tokenService,
      authConfig,
    );
    googleAuthService = new GoogleAuthService(
      new FakeGoogleIdentityVerifier(googleIdentities),
      socialIdentityAuthService,
    );
    kakaoAuthService = new KakaoAuthService(
      new FakeKakaoIdentityVerifier(kakaoIdentities),
      socialIdentityAuthService,
    );
    await verifyDatabaseConnection(connection.pool);
  });

  beforeEach(async () => {
    googleIdentities.clear();
    kakaoIdentities.clear();
    await connection.db.execute(
      sql`truncate table account_deletion_requests, oauth_nonce_uses, auth_identities, refresh_sessions, user_preferences, users restart identity cascade`,
    );
  });

  after(async () => {
    await closeDatabaseConnection(connection.pool);
  });

  it("restores a pre-existing guest with its saved refresh token alongside a new guest", async () => {
    const installationId = randomUUID();
    const existingUserId = randomUUID();
    const existingFamilyId = randomUUID();
    const savedRefreshToken = tokenService.createRefreshToken();
    await connection.db.insert(users).values({ id: existingUserId, accountType: "GUEST" });
    await connection.db.insert(userPreferences).values({ userId: existingUserId, locale: "en-US" });
    await connection.db.insert(refreshSessions).values({
      id: randomUUID(),
      userId: existingUserId,
      installationId,
      tokenHash: savedRefreshToken.hash,
      tokenFamilyId: existingFamilyId,
      expiresAt: new Date(Date.now() + authConfig.refreshTokenTtlSeconds * 1_000),
    });

    const newGuest = await createGuest(installationId);
    assert.notEqual(newGuest.principal.id, existingUserId);

    const restored = await refreshToken(savedRefreshToken.plaintext);
    assert.equal(restored.status, 200);
    assert.notEqual(restored.body.refreshToken, savedRefreshToken.plaintext);
    const restoredPrincipal = await tokenService.verifyAccessToken(restored.body.accessToken);
    assert.equal(restoredPrincipal.sub, existingUserId);
    assert.equal(restoredPrincipal.principalType, "GUEST");

    const profile = await request(createTestApp())
      .get("/api/v1/me")
      .set("Authorization", `Bearer ${restored.body.accessToken}`);
    assert.equal(profile.status, 403);
    assert.equal(profile.body.code, "AUTH_REQUIRED");

    const [preferences] = await connection.db
      .select()
      .from(userPreferences)
      .where(eq(userPreferences.userId, existingUserId));
    assert.equal(preferences.locale, "en-US");

    const storedSessions = await connection.db.select().from(refreshSessions);
    assert.equal(storedSessions.length, 3);
    const rotatedTokenHash = tokenService.hashRefreshToken(restored.body.refreshToken);
    const newTokenHash = tokenService.hashRefreshToken(newGuest.refreshToken);
    const restoredSession = storedSessions.find((session) => session.tokenHash === rotatedTokenHash);
    const newSession = storedSessions.find((session) => session.tokenHash === newTokenHash);
    assert.equal(restoredSession?.tokenFamilyId, existingFamilyId);
    assert.ok(newSession);
    assert.notEqual(newSession.tokenFamilyId, existingFamilyId);
  });

  it("returns guest limits from the configured usage policy", async () => {
    const guest = await createGuest();

    assert.deepEqual(guest.limits, {
      sceneAnalysesRemainingToday: guestLimits.sceneAnalysesPerDay,
      photoFeedbacksRemainingToday: guestLimits.photoFeedbacksPerDay,
    });
  });

  it("creates independent guest sessions for concurrent sign-ups", async () => {
    const installationId = randomUUID();
    const responses = await Promise.all([
      createGuest(installationId),
      createGuest(installationId),
      createGuest(installationId),
    ]);

    assert.equal(new Set(responses.map((response) => response.principal.id)).size, 3);
    const storedUsers = await connection.db.select().from(users);
    assert.equal(storedUsers.length, 3);
    const storedSessions = await connection.db.select().from(refreshSessions);
    assert.ok(storedSessions.every((session) => session.revokedAt === null));
  });

  it("rotates refresh tokens and revokes the whole family when an old token is reused", async () => {
    const guest = await createGuest();
    const rotated = await request(createTestApp())
      .post("/api/v1/auth/refresh")
      .send({ refreshToken: guest.refreshToken });
    assert.equal(rotated.status, 200, JSON.stringify(rotated.body));

    const replay = await request(createTestApp())
      .post("/api/v1/auth/refresh")
      .send({ refreshToken: guest.refreshToken });
    assert.equal(replay.status, 401);
    assert.equal(replay.body.code, "INVALID_TOKEN");

    const familyToken = await request(createTestApp())
      .post("/api/v1/auth/refresh")
      .send({ refreshToken: rotated.body.refreshToken });
    assert.equal(familyToken.status, 401);
  });

  it("allows only one concurrent refresh and invalidates its family after replay detection", async () => {
    const guest = await createGuest();
    const refresh = () =>
      request(createTestApp())
        .post("/api/v1/auth/refresh")
        .send({ refreshToken: guest.refreshToken });

    const responses = await Promise.all([refresh(), refresh()]);
    const success = responses.find((response) => response.status === 200);
    const rejected = responses.find((response) => response.status === 401);
    assert.ok(success);
    assert.ok(rejected);

    const nextAttempt = await refreshToken(success.body.refreshToken);
    assert.equal(nextAttempt.status, 401);
  });

  it("revokes the current session on logout", async () => {
    const guest = await createGuest();
    const logout = await request(createTestApp())
      .post("/api/v1/auth/logout")
      .set("Authorization", `Bearer ${guest.accessToken}`)
      .send({ refreshToken: guest.refreshToken });
    assert.equal(logout.status, 204, JSON.stringify(logout.body));

    const afterLogout = await refreshToken(guest.refreshToken);
    assert.equal(afterLogout.status, 401);
  });

  it("does not allow one access token to log out another user's refresh session", async () => {
    const first = await createGuest();
    const second = await createGuest();
    const mismatch = await request(createTestApp())
      .post("/api/v1/auth/logout")
      .set("Authorization", `Bearer ${first.accessToken}`)
      .send({ refreshToken: second.refreshToken });

    assert.equal(mismatch.status, 401);
    const secondStillWorks = await refreshToken(second.refreshToken);
    assert.equal(secondStillWorks.status, 200, JSON.stringify(secondStillWorks.body));
  });

  it("rejects expired sessions and sessions owned by deleted users", async () => {
    const expiredGuest = await createGuest();
    await connection.db
      .update(refreshSessions)
      .set({ expiresAt: new Date(Date.now() - 1_000) })
      .where(eq(refreshSessions.tokenHash, tokenService.hashRefreshToken(expiredGuest.refreshToken)));

    const expired = await refreshToken(expiredGuest.refreshToken);
    assert.equal(expired.status, 401);
    assert.equal(expired.body.code, "TOKEN_EXPIRED");

    const deletedGuest = await createGuest();
    await connection.db
      .update(users)
      .set({ status: "DELETED", deletedAt: new Date() })
      .where(eq(users.id, deletedGuest.principal.id));

    const deletedRefresh = await refreshToken(deletedGuest.refreshToken);
    assert.equal(deletedRefresh.status, 401);
    const deletedProfile = await request(createTestApp())
      .get("/api/v1/me")
      .set("Authorization", `Bearer ${deletedGuest.accessToken}`);
    assert.equal(deletedProfile.status, 401);
  });

  it("requires member authentication for GET /me", async () => {
    const guest = await createGuest();
    const response = await request(createTestApp())
      .get("/api/v1/me")
      .set("Authorization", `Bearer ${guest.accessToken}`);

    assert.equal(response.status, 403);
    assert.equal(response.body.code, "AUTH_REQUIRED");
  });

  it("promotes the same guest user after verifying Google identity", async () => {
    const installationId = randomUUID();
    const guest = await createGuest(installationId);
    registerGoogle("google-token-promote", "google-subject-promote", "nonce-for-promote-1234");

    const response = await googleLogin({
      idToken: "google-token-promote",
      nonce: "nonce-for-promote-1234",
      installationId,
      guestAccessToken: guest.accessToken,
    });

    assert.equal(response.status, 200, JSON.stringify(response.body));
    assert.equal(response.headers["cache-control"], "no-store");
    assert.equal(response.headers.pragma, "no-cache");
    assert.equal(response.body.isNewUser, true);
    assert.equal(response.body.user.id, guest.principal.id);
    assert.deepEqual(response.body.user.providers, ["GOOGLE"]);

    const [storedUser] = await connection.db
      .select()
      .from(users)
      .where(eq(users.id, guest.principal.id));
    assert.equal(storedUser.accountType, "MEMBER");
    assert.equal(storedUser.status, "ACTIVE");
    assert.doesNotMatch(
      JSON.stringify({
        identities: await connection.db.select().from(authIdentities),
        nonces: await connection.db.select().from(oauthNonceUses),
        sessions: await connection.db.select().from(refreshSessions),
      }),
      /google-token-promote|nonce-for-promote-1234/,
    );

    const oldGuestRefresh = await refreshToken(guest.refreshToken);
    assert.equal(oldGuestRefresh.status, 401);

    const profile = await request(createTestApp())
      .get("/api/v1/me")
      .set("Authorization", `Bearer ${response.body.accessToken}`);
    assert.equal(profile.status, 200, JSON.stringify(profile.body));
    assert.deepEqual(profile.body.providers, ["GOOGLE"]);
  });

  it("rejects a nonce replay and stores only its hash", async () => {
    const nonce = "one-time-google-nonce-1234";
    registerGoogle("google-token-first", "google-subject-first", nonce);
    registerGoogle("google-token-replay", "google-subject-first", nonce);

    const first = await googleLogin({ idToken: "google-token-first", nonce });
    const replay = await googleLogin({ idToken: "google-token-replay", nonce });

    assert.equal(first.status, 200, JSON.stringify(first.body));
    assert.equal(replay.status, 401);
    assert.equal(replay.body.code, "INVALID_TOKEN");
    const nonces = await connection.db.select().from(oauthNonceUses);
    assert.equal(nonces.length, 1);
    assert.notEqual(nonces[0].nonceHash, nonce);
    assert.equal(nonces[0].nonceHash.length, 64);
  });

  it("authenticates the identity owner and schedules an unrelated guest for cleanup", async () => {
    registerGoogle("google-token-owner", "shared-google-subject", "owner-google-nonce-1234");
    const owner = await googleLogin({
      idToken: "google-token-owner",
      nonce: "owner-google-nonce-1234",
    });
    assert.equal(owner.status, 200, JSON.stringify(owner.body));

    const installationId = randomUUID();
    const guest = await createGuest(installationId);
    registerGoogle("google-token-collision", "shared-google-subject", "collision-nonce-12345");
    const collision = await googleLogin({
      idToken: "google-token-collision",
      nonce: "collision-nonce-12345",
      installationId,
      guestAccessToken: guest.accessToken,
    });

    assert.equal(collision.status, 200, JSON.stringify(collision.body));
    assert.equal(collision.body.isNewUser, false);
    assert.equal(collision.body.user.id, owner.body.user.id);
    assert.notEqual(collision.body.user.id, guest.principal.id);

    const [guestAfterCollision] = await connection.db
      .select()
      .from(users)
      .where(eq(users.id, guest.principal.id));
    assert.equal(guestAfterCollision.status, "DELETION_PENDING");
    const [guestCleanup] = await connection.db.select().from(accountDeletionRequests)
      .where(eq(accountDeletionRequests.userId, guest.principal.id));
    assert.equal(guestCleanup.status, "PENDING");
    const identities = await connection.db.select().from(authIdentities);
    assert.equal(identities.length, 1);
    assert.equal(identities[0].userId, owner.body.user.id);
  });

  it("serializes concurrent first logins for the same Google subject", async () => {
    registerGoogle("google-token-concurrent-a", "concurrent-subject", "concurrent-nonce-a-1234");
    registerGoogle("google-token-concurrent-b", "concurrent-subject", "concurrent-nonce-b-1234");

    const [first, second] = await Promise.all([
      googleLogin({
        idToken: "google-token-concurrent-a",
        nonce: "concurrent-nonce-a-1234",
      }),
      googleLogin({
        idToken: "google-token-concurrent-b",
        nonce: "concurrent-nonce-b-1234",
      }),
    ]);

    assert.equal(first.status, 200, JSON.stringify(first.body));
    assert.equal(second.status, 200, JSON.stringify(second.body));
    assert.equal(first.body.user.id, second.body.user.id);
    assert.deepEqual([first.body.isNewUser, second.body.isNewUser].sort(), [false, true]);
    assert.equal((await connection.db.select().from(users)).length, 1);
    assert.equal((await connection.db.select().from(authIdentities)).length, 1);
  });

  it("rejects a guest token presented from another installation", async () => {
    const guest = await createGuest();
    registerGoogle("google-token-device", "device-subject", "device-bound-nonce-1234");
    const response = await googleLogin({
      idToken: "google-token-device",
      nonce: "device-bound-nonce-1234",
      installationId: randomUUID(),
      guestAccessToken: guest.accessToken,
    });

    assert.equal(response.status, 401);
    assert.equal(response.body.code, "INVALID_TOKEN");
    assert.equal((await connection.db.select().from(authIdentities)).length, 0);
    assert.equal((await connection.db.select().from(oauthNonceUses)).length, 0);
  });

  it("promotes the same guest user with a server-verified Kakao identity", async () => {
    const installationId = randomUUID();
    const guest = await createGuest(installationId);
    registerKakao("kakao-access-token-promote", "9223372036854775807");

    const response = await kakaoLogin({
      accessToken: "kakao-access-token-promote",
      installationId,
      guestAccessToken: guest.accessToken,
    });

    assert.equal(response.status, 200, JSON.stringify(response.body));
    assert.equal(response.headers["cache-control"], "no-store");
    assert.equal(response.headers.pragma, "no-cache");
    assert.equal(response.body.isNewUser, true);
    assert.equal(response.body.user.id, guest.principal.id);
    assert.deepEqual(response.body.user.providers, ["KAKAO"]);
    const [identity] = await connection.db.select().from(authIdentities);
    assert.equal(identity.providerSubject, "9223372036854775807");
    assert.doesNotMatch(JSON.stringify(identity), /kakao-access-token-promote/);
    assert.equal((await refreshToken(guest.refreshToken)).status, 401);
  });

  it("does not merge a Kakao identity owner with an unrelated guest", async () => {
    registerKakao("kakao-owner-token", "kakao-shared-subject");
    const owner = await kakaoLogin({ accessToken: "kakao-owner-token" });
    assert.equal(owner.status, 200, JSON.stringify(owner.body));

    const installationId = randomUUID();
    const guest = await createGuest(installationId);
    registerKakao("kakao-collision-token", "kakao-shared-subject");
    const collision = await kakaoLogin({
      accessToken: "kakao-collision-token",
      installationId,
      guestAccessToken: guest.accessToken,
    });

    assert.equal(collision.status, 200, JSON.stringify(collision.body));
    assert.equal(collision.body.isNewUser, false);
    assert.equal(collision.body.user.id, owner.body.user.id);
    assert.notEqual(collision.body.user.id, guest.principal.id);
    const [guestAfterCollision] = await connection.db
      .select()
      .from(users)
      .where(eq(users.id, guest.principal.id));
    assert.equal(guestAfterCollision.status, "DELETION_PENDING");
  });

  it("serializes concurrent first Kakao logins for one provider subject", async () => {
    registerKakao("kakao-concurrent-a", "kakao-concurrent-subject");
    registerKakao("kakao-concurrent-b", "kakao-concurrent-subject");

    const [first, second] = await Promise.all([
      kakaoLogin({ accessToken: "kakao-concurrent-a" }),
      kakaoLogin({ accessToken: "kakao-concurrent-b" }),
    ]);

    assert.equal(first.status, 200, JSON.stringify(first.body));
    assert.equal(second.status, 200, JSON.stringify(second.body));
    assert.equal(first.body.user.id, second.body.user.id);
    assert.deepEqual([first.body.isNewUser, second.body.isNewUser].sort(), [false, true]);
    assert.equal((await connection.db.select().from(users)).length, 1);
    assert.equal((await connection.db.select().from(authIdentities)).length, 1);
  });

  it("rejects an unverified Kakao token without creating a user", async () => {
    const response = await kakaoLogin({ accessToken: "unknown-kakao-token" });

    assert.equal(response.status, 401);
    assert.equal(response.body.code, "INVALID_TOKEN");
    assert.equal((await connection.db.select().from(users)).length, 0);
  });
});

function refreshToken(token: string) {
  return request(createTestApp()).post("/api/v1/auth/refresh").send({ refreshToken: token });
}

function registerGoogle(idToken: string, subject: string, nonce: string) {
  googleIdentities.set(idToken, {
    subject,
    nonce,
    displayName: "Verified Google User",
    profileImageUrl: "https://example.com/profile.jpg",
    locale: "ko-KR",
    tokenExpiresAt: new Date(Date.now() + 60_000),
  });
}

function googleLogin({
  idToken,
  nonce,
  installationId = randomUUID(),
  guestAccessToken,
}: {
  idToken: string;
  nonce: string;
  installationId?: string;
  guestAccessToken?: string;
}) {
  return request(createTestApp())
    .post("/api/v1/auth/google")
    .send({
      idToken,
      nonce,
      ...(guestAccessToken ? { guestAccessToken } : {}),
      device: { installationId, platform: "ANDROID", appVersion: "1.0.0" },
    });
}

function registerKakao(accessToken: string, subject: string) {
  kakaoIdentities.set(accessToken, {
    subject,
    displayName: "Verified Kakao User",
    profileImageUrl: "https://example.com/kakao-profile.jpg",
    locale: null,
  });
}

function kakaoLogin({
  accessToken,
  installationId = randomUUID(),
  guestAccessToken,
}: {
  accessToken: string;
  installationId?: string;
  guestAccessToken?: string;
}) {
  return request(createTestApp())
    .post("/api/v1/auth/kakao")
    .send({
      accessToken,
      ...(guestAccessToken ? { guestAccessToken } : {}),
      device: { installationId, platform: "ANDROID", appVersion: "1.0.0" },
    });
}
