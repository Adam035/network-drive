import type { StartRegistrationResponse } from "../types/start-registration-response.ts";
import type { UserCredential } from "../types/user-credential.ts";

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL;
const CREDENTIALS_URL = `${BACKEND_URL}/api/user/me/credentials`;

const checkResponse = async (response: Response) => {
    if (!response.ok) {
        const error = await response.json().catch(() => null) as { message?: string } | null;
        throw new Error(error?.message ?? `Request failed (${response.status})`);
    }
};

export const getUserCredentials = async (accessToken: string): Promise<UserCredential[]> => {
    const response = await fetch(CREDENTIALS_URL, {
        method: "GET",
        credentials: "include",
        headers: { Authorization: `Bearer ${accessToken}` },
    });
    await checkResponse(response);
    return await response.json() as UserCredential[];
};

export const startCredentialRegistration = async (accessToken: string): Promise<StartRegistrationResponse> => {
    const response = await fetch(`${CREDENTIALS_URL}/start`, {
        method: "POST",
        credentials: "include",
        headers: { Authorization: `Bearer ${accessToken}` },
    });
    await checkResponse(response);
    return await response.json() as StartRegistrationResponse;
};

export const finishCredentialRegistration = async (
    accessToken: string,
    jwtToken: string,
    publicKeyCredential: Credential,
): Promise<UserCredential> => {
    const response = await fetch(`${CREDENTIALS_URL}/finish`, {
        method: "POST",
        credentials: "include",
        headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${accessToken}`,
        },
        body: JSON.stringify({ jwtToken, publicKeyCredential }),
    });
    await checkResponse(response);
    return await response.json() as UserCredential;
};

export const deleteCredential = async (accessToken: string, credentialId: string): Promise<void> => {
    const response = await fetch(`${CREDENTIALS_URL}/${encodeURIComponent(credentialId)}`, {
        method: "DELETE",
        credentials: "include",
        headers: { Authorization: `Bearer ${accessToken}` },
    });
    await checkResponse(response);
};
