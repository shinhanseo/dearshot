import { eq } from "drizzle-orm";
import type { Database, DatabaseTransaction } from "../db/client.js";
import { userPreferences } from "../db/schema/identity.js";
import { ApiError } from "../http/api-error.js";

export const AI_ANALYSIS_NOTICE_VERSION = "camera-ai-v2";

export async function requireAiAnalysisConsent(
  database: Database | DatabaseTransaction,
  userId: string,
  lock?: "share",
): Promise<void> {
  const query = database
    .select({ version: userPreferences.aiProcessingConsentVersion })
    .from(userPreferences)
    .where(eq(userPreferences.userId, userId));
  const [preference] = await (lock ? query.for(lock) : query);
  if (preference?.version !== AI_ANALYSIS_NOTICE_VERSION) {
    throw new ApiError({
      statusCode: 403,
      code: "AI_CONSENT_REQUIRED",
      message: "Consent to the current AI analysis notice is required",
    });
  }
}
