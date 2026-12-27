import { afterEach, describe, expect, it, vi } from "vitest";
import { isAuthenticated } from "./authentication.ts";
import { extractJwtPayload } from "../utils/extract-jwt-payload.ts";

vi.mock("../utils/extract-jwt-payload.ts", () => ({ extractJwtPayload: vi.fn() }));

describe("isAuthenticated", () => {
    afterEach(() => vi.useRealTimers());

    it.each([
        ["access", 1_700_000_001, true],
        ["access", 1_700_000_000, false],
        ["refresh", 1_700_000_001, false],
    ])("should validate token type and expiration for %s at %i", (type, expiresAt, expected) => {
        vi.useFakeTimers();
        vi.setSystemTime(new Date(1_700_000_000_000));
        vi.mocked(extractJwtPayload).mockReturnValue({ token_type: type, exp: expiresAt });

        expect(isAuthenticated("token")).toBe(expected);
    });
});
