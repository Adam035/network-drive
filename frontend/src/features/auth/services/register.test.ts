import { beforeEach, describe, expect, it, vi } from "vitest";
import { register } from "./register.ts";
import { finishRegistration, startRegistration } from "../api/register.ts";
import { createPublicKeyCredential } from "./credential.ts";
import { extractJwtPayload } from "../utils/extract-jwt-payload.ts";

vi.mock("../api/register.ts", () => ({ startRegistration: vi.fn(), finishRegistration: vi.fn() }));
vi.mock("./credential.ts", () => ({ createPublicKeyCredential: vi.fn() }));
vi.mock("../utils/extract-jwt-payload.ts", () => ({ extractJwtPayload: vi.fn() }));

describe("register", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        vi.mocked(startRegistration).mockResolvedValue({ jwtToken: "challenge" });
        vi.mocked(extractJwtPayload).mockReturnValue({ request: "{}" });
    });

    it("should finish registration after creating passkey", async () => {
        const user = { username: "alice", email: "alice@example.com" };
        const credential = {} as Credential;
        vi.mocked(createPublicKeyCredential).mockResolvedValue(credential);
        vi.mocked(finishRegistration).mockResolvedValue({ message: "Registered" });

        await expect(register(user)).resolves.toEqual({ message: "Registered" });
        expect(finishRegistration).toHaveBeenCalledWith({
            user,
            jwtToken: "challenge",
            publicKeyCredential: credential,
        });
    });

    it("should stop registration when passkey prompt is canceled", async () => {
        vi.mocked(createPublicKeyCredential).mockResolvedValue(null);

        await expect(register({ username: "alice", email: "alice@example.com" })).resolves.toBeUndefined();
        expect(finishRegistration).not.toHaveBeenCalled();
    });
});
