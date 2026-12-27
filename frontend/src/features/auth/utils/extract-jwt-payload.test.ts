import { describe, expect, it } from "vitest";
import { extractJwtPayload } from "./extract-jwt-payload.ts";

describe("extractJwtPayload", () => {
    it("should decode payload from a JWT", () => {
        const payload = btoa(JSON.stringify({ sub: "user-1", request: "{}" }));

        expect(extractJwtPayload(`header.${payload}.signature`)).toEqual({
            sub: "user-1",
            request: "{}",
        });
    });

    it.each(["invalid", "header.%.signature"])(
        "should reject malformed JWT %s",
        jwt => {
            expect(() => extractJwtPayload(jwt)).toThrow("Failed to extract credential options from JWT");
        },
    );
});
