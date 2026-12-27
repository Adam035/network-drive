import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { isOAuth2, runOAuth2Flow } from "./oauth2.ts";
import { authorize } from "../api/oauth2.ts";

vi.mock("../api/oauth2.ts", () => ({ authorize: vi.fn() }));

describe("OAuth2 service", () => {
    beforeEach(() => vi.clearAllMocks());
    afterEach(() => window.history.replaceState({}, "", "/"));

    it.each([
        ["?client_id=desktop&redirect_uri=callback&response_type=code&code_challenge=x&code_challenge_method=S256&state=y", true],
        ["?client_id=desktop&state=y", false],
    ])("should recognize complete authorization query", (query, expected) => {
        window.history.replaceState({}, "", `/${query}`);

        expect(isOAuth2()).toBe(expected);
    });

    it("should preserve authorization state in result", async () => {
        window.history.replaceState({}, "", "/?state=state-1");
        vi.mocked(authorize).mockResolvedValue({ code: "code-1", state: "state-1" });

        await expect(runOAuth2Flow("access")).resolves.toEqual({ code: "code-1", state: "state-1" });
        expect(authorize).toHaveBeenCalledWith(expect.any(URLSearchParams), "access");
    });
});
