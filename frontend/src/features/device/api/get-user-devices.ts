import type { Device } from "../types/device.ts";

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL;

export const getUserDevices = async (accessToken: string): Promise<Device[]> => {
    const response = await fetch(`${BACKEND_URL}/api/device`, {
        method: "GET",
        credentials: "include",
        headers: {
            "Authorization": `Bearer ${accessToken}`,
        },
    });

    if (!response.ok) {
        const error = await response.json().catch(() => null) as { message?: string } | null;
        throw new Error(error?.message ?? `Request failed (${response.status})`);
    }

    return await response.json() as Device[];
};
