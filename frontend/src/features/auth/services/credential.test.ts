import { afterEach, describe, expect, it, vi } from "vitest";
import { createPublicKeyCredential, getPublicKeyCredential } from "./credential.ts";

describe("credential service", () => {
    afterEach(() => {
        vi.unstubAllGlobals();
        Reflect.deleteProperty(navigator, "credentials");
    });

    it("should create credential from parsed browser options", async () => {
        const options = {} as PublicKeyCredentialCreationOptions;
        const credential = {} as Credential;
        const parse = vi.fn().mockReturnValue(options);
        const create = vi.fn().mockResolvedValue(credential);
        vi.stubGlobal("PublicKeyCredential", { parseCreationOptionsFromJSON: parse });
        Object.defineProperty(navigator, "credentials", { configurable: true, value: { create } });
        const json = {} as PublicKeyCredentialCreationOptionsJSON;

        await expect(createPublicKeyCredential(json)).resolves.toBe(credential);
        expect(parse).toHaveBeenCalledWith(json);
        expect(create).toHaveBeenCalledWith({ publicKey: options });
    });

    it("should request credential from parsed browser options", async () => {
        const options = {} as PublicKeyCredentialRequestOptions;
        const credential = {} as Credential;
        const parse = vi.fn().mockReturnValue(options);
        const get = vi.fn().mockResolvedValue(credential);
        vi.stubGlobal("PublicKeyCredential", { parseRequestOptionsFromJSON: parse });
        Object.defineProperty(navigator, "credentials", { configurable: true, value: { get } });
        const json = {} as PublicKeyCredentialRequestOptionsJSON;

        await expect(getPublicKeyCredential(json)).resolves.toBe(credential);
        expect(parse).toHaveBeenCalledWith(json);
        expect(get).toHaveBeenCalledWith({ publicKey: options });
    });
});
