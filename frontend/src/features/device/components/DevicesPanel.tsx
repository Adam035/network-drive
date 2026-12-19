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
        <section className="card bg-base-200 border border-base-300 shadow-sm min-w-0" aria-label="Devices">
            <div className="card-body">
                <h2 className="card-title">Your devices</h2>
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
        </section>
    );
};
