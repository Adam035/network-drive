import { useEffect, useState } from "react";
import { useAuth } from "../../../providers/AuthProvider.tsx";
import { getUserDevices } from "../api/get-user-devices.ts";
import type { Device } from "../types/device.ts";

export const DevicesPanel = () => {
    const { accessToken } = useAuth();
    const [devices, setDevices] = useState<Device[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (!accessToken) return;

        void getUserDevices(accessToken)
            .then(setDevices)
            .catch(error => setError(error instanceof Error ? error.message : "Could not load devices"))
            .finally(() => setLoading(false));
    }, [accessToken]);

    return (
        <section className="space-y-4 min-w-0 lg:max-h-[56.25cqw] lg:overflow-y-auto" aria-label="Enrolled devices">
            <h2 className="text-2xl font-semibold">Enrolled devices</h2>
            <div className="card bg-base-200 border border-base-300 shadow-sm">
                <div className="card-body">
                    <p className="text-sm opacity-70">Devices registered to your account.</p>

                    {loading ? (
                        <span className="loading loading-spinner loading-sm" aria-label="Loading devices" />
                    ) : error ? (
                        <div role="alert" className="alert alert-error"><span>{error}</span></div>
                    ) : devices.length === 0 ? (
                        <p>No devices registered yet.</p>
                    ) : (
                        <ul className="list bg-base-100 rounded-box">
                            {devices.map((device, index) => (
                                <li className="list-row" key={device.id}>
                                    <div>
                                        <div className="font-medium">Device {index + 1}</div>
                                        <div className="text-sm opacity-70 break-all">{device.id}</div>
                                    </div>
                                    <span className="badge badge-outline">
                                        {device.createdAt ? new Date(device.createdAt).toLocaleDateString() : "Registered"}
                                    </span>
                                </li>
                            ))}
                        </ul>
                    )}
                </div>
            </div>
        </section>
    );
};
