import { beforeEach, describe, expect, it, vi } from "vitest";
import { login } from "./login.ts";
import { finishLogin, startLogin } from "../api/login.ts";
import { getPublicKeyCredential } from "./credential.ts";
import { extractJwtPayload } from "../utils/extract-jwt-payload.ts";

vi.mock("../api/login.ts", () => ({ startLogin: vi.fn(), finishLogin: vi.fn() }));
vi.mock("./credential.ts", () => ({ getPublicKeyCredential: vi.fn() }));
vi.mock("../utils/extract-jwt-payload.ts", () => ({ extractJwtPayload: vi.fn() }));

describe("login", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        vi.mocked(startLogin).mockResolvedValue({ jwtToken: "challenge" });
        vi.mocked(extractJwtPayload).mockReturnValue({
            request: JSON.stringify({ publicKeyCredentialRequestOptions: { challenge: "x" } }),
        });
    });

    it("should finish login after receiving passkey assertion", async () => {
        const credential = {} as Credential;
        vi.mocked(getPublicKeyCredential).mockResolvedValue(credential);
        vi.mocked(finishLogin).mockResolvedValue({ message: "Logged in" });

        await expect(login()).resolves.toEqual({ message: "Logged in" });
        expect(finishLogin).toHaveBeenCalledWith({
            publicKeyCredential: credential,
            jwtToken: "challenge",
        });
    });

    it("should stop login when passkey prompt is canceled", async () => {
        vi.mocked(getPublicKeyCredential).mockResolvedValue(null);

        await expect(login()).resolves.toBeUndefined();
        expect(finishLogin).not.toHaveBeenCalled();
    });
});
