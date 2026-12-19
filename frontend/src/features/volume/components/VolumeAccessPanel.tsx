import { useCallback, useEffect, useState } from "react";
import type { FormEvent } from "react";
import { useAuth } from "../../../providers/AuthProvider.tsx";
import { extractJwtPayload } from "../../auth/utils/extract-jwt-payload.ts";
import {
    getAccessibleVolumes,
    getVolumeAccesses,
    grantVolumeAccess,
    revokeVolumeAccess,
} from "../api/volume-access.ts";
import type { AccessibleVolume } from "../types/accessible-volume.ts";
import type { VolumeAccess } from "../types/volume-access.ts";

const errorMessage = (error: unknown): string =>
    error instanceof Error ? error.message : "Something went wrong";

export const VolumeAccessPanel = () => {
    const { accessToken } = useAuth();
    const [volumes, setVolumes] = useState<AccessibleVolume[]>([]);
    const [recipients, setRecipients] = useState<VolumeAccess[]>([]);
    const [username, setUsername] = useState("");
    const [loadingVolumes, setLoadingVolumes] = useState(true);
    const [loadingRecipients, setLoadingRecipients] = useState(false);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [message, setMessage] = useState<string | null>(null);

    const ownVolumeLabel = volumes.find(volume => volume.owner)?.volumeLabel;

    const loadVolumes = useCallback(async () => {
        if (!accessToken) return;
        setLoadingVolumes(true);
        try {
            setVolumes(await getAccessibleVolumes(accessToken));
        } finally {
            setLoadingVolumes(false);
        }
    }, [accessToken]);

    const loadRecipients = useCallback(async (volumeLabel: string) => {
        setLoadingRecipients(true);
        try {
            setRecipients(await getVolumeAccesses(volumeLabel, accessToken));
        } finally {
            setLoadingRecipients(false);
        }
    }, [accessToken]);

    useEffect(() => {
        void loadVolumes().catch(error => setError(errorMessage(error)));
    }, [loadVolumes]);

    useEffect(() => {
        if (!ownVolumeLabel) return;
        void loadRecipients(ownVolumeLabel).catch(error => setError(errorMessage(error)));
    }, [ownVolumeLabel, loadRecipients]);

    const handleGrant = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        if (!ownVolumeLabel || !username.trim()) return;

        setBusy(true);
        setError(null);
        setMessage(null);
        try {
            await grantVolumeAccess(ownVolumeLabel, username.trim(), accessToken);
            await loadRecipients(ownVolumeLabel);
            setUsername("");
            setMessage("Volume access granted");
        } catch (error) {
            setError(errorMessage(error));
        } finally {
            setBusy(false);
        }
    };

    const handleRevoke = async (volumeLabel: string, userId: string) => {
        setBusy(true);
        setError(null);
        setMessage(null);
        try {
            await revokeVolumeAccess(volumeLabel, userId, accessToken);
            if (volumeLabel === ownVolumeLabel) {
                await loadRecipients(volumeLabel);
            } else {
                await loadVolumes();
            }
            setMessage("Volume access removed");
        } catch (error) {
            setError(errorMessage(error));
        } finally {
            setBusy(false);
        }
    };

    const handleLeave = (volumeLabel: string) => {
        const { sub: userId } = extractJwtPayload(accessToken);
        void handleRevoke(volumeLabel, userId);
    };

    return (
        <section className="space-y-4 min-w-0 lg:max-h-[56.25cqw] lg:overflow-y-auto" aria-label="Volume access">
            <h2 className="text-2xl font-semibold">Volume access</h2>

            {error && <div role="alert" className="alert alert-error"><span>{error}</span></div>}
            {message && <div role="status" className="alert alert-success"><span>{message}</span></div>}

            <div className="grid gap-6">
                <div className="card bg-base-200 border border-base-300 shadow-sm">
                    <div className="card-body">
                        <h3 className="card-title">Shared by you</h3>
                        <p className="text-sm opacity-70">People who can access your entire volume.</p>

                        {loadingVolumes || loadingRecipients ? (
                            <span className="loading loading-spinner loading-sm" aria-label="Loading shared users" />
                        ) : !ownVolumeLabel ? (
                            <p>No owned volume found.</p>
                        ) : recipients.length === 0 ? (
                            <p>You have not shared this volume yet.</p>
                        ) : (
                            <ul className="list bg-base-100 rounded-box">
                                {recipients.map(recipient => (
                                    <li className="list-row" key={recipient.userId}>
                                        <span>{recipient.username}</span>
                                        <button
                                            type="button"
                                            className="btn btn-ghost btn-square btn-sm"
                                            aria-label={`Remove access for ${recipient.username}`}
                                            title={`Remove access for ${recipient.username}`}
                                            disabled={busy}
                                            onClick={() => void handleRevoke(ownVolumeLabel, recipient.userId)}
                                        >
                                            ×
                                        </button>
                                    </li>
                                ))}
                            </ul>
                        )}

                        {ownVolumeLabel && (
                            <form className="join w-full" onSubmit={event => void handleGrant(event)}>
                                <input
                                    className="input input-bordered join-item min-w-0 flex-1"
                                    aria-label="Username to share with"
                                    placeholder="Username"
                                    value={username}
                                    onChange={event => setUsername(event.target.value)}
                                    required
                                />
                                <button className="btn btn-primary join-item shrink-0" type="submit" disabled={busy || !username.trim()}>
                                    Share
                                </button>
                            </form>
                        )}
                    </div>
                </div>

                <div className="card bg-base-200 border border-base-300 shadow-sm">
                    <div className="card-body">
                        <h3 className="card-title">Your volumes</h3>
                        <p className="text-sm opacity-70">All volumes you can access.</p>

                        {loadingVolumes ? (
                            <span className="loading loading-spinner loading-sm" aria-label="Loading volumes" />
                        ) : volumes.length === 0 ? (
                            <p>No accessible volumes found.</p>
                        ) : (
                            <ul className="list bg-base-100 rounded-box">
                                {volumes.map(volume => (
                                    <li className="list-row" key={volume.volumeLabel}>
                                        <div>
                                            <div className="font-medium">/{volume.volumeLabel}</div>
                                            <div className="text-sm opacity-70">Owned by {volume.ownerUsername}</div>
                                        </div>
                                        {volume.owner ? (
                                            <span className="badge badge-outline">Owner</span>
                                        ) : (
                                            <button
                                                type="button"
                                                className="btn btn-ghost btn-square btn-sm"
                                                aria-label={`Leave volume /${volume.volumeLabel}`}
                                                title={`Leave volume /${volume.volumeLabel}`}
                                                disabled={busy}
                                                onClick={() => handleLeave(volume.volumeLabel)}
                                            >
                                                ×
                                            </button>
                                        )}
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>
                </div>
            </div>
        </section>
    );
};
