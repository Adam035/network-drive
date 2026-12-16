import type { AccessibleVolume } from "../types/accessible-volume.ts";
import type { VolumeAccess } from "../types/volume-access.ts";

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL;

const request = async (path: string, accessToken: string, options: RequestInit = {}): Promise<Response> => {
    const response = await fetch(`${BACKEND_URL}${path}`, {
        ...options,
        credentials: "include",
        headers: {
            "Authorization": `Bearer ${accessToken}`,
            ...(options.body ? { "Content-Type": "application/json" } : {}),
        },
    });

    if (!response.ok) {
        const error = await response.json().catch(() => null) as { message?: string } | null;
        throw new Error(error?.message ?? `Request failed (${response.status})`);
    }

    return response;
};

export const getAccessibleVolumes = async (accessToken: string): Promise<AccessibleVolume[]> => {
    const response = await request("/api/user/me/volumes", accessToken);
    return await response.json() as AccessibleVolume[];
};

export const getVolumeAccesses = async (volumeLabel: string, accessToken: string): Promise<VolumeAccess[]> => {
    const response = await request(`/api/volumes/${encodeURIComponent(volumeLabel)}/access`, accessToken);
    return await response.json() as VolumeAccess[];
};

export const grantVolumeAccess = async (volumeLabel: string, username: string, accessToken: string): Promise<void> => {
    await request(`/api/volumes/${encodeURIComponent(volumeLabel)}/access`, accessToken, {
        method: "POST",
        body: JSON.stringify({ username }),
    });
};

export const revokeVolumeAccess = async (volumeLabel: string, userId: string, accessToken: string): Promise<void> => {
    await request(`/api/volumes/${encodeURIComponent(volumeLabel)}/access/${encodeURIComponent(userId)}`, accessToken, {
        method: "DELETE",
    });
};
