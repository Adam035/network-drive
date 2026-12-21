import { useEffect, useState } from "react";
import { useAuth } from "../../../providers/AuthProvider.tsx";
import {
    deleteCredential,
    finishCredentialRegistration,
    getUserCredentials,
    startCredentialRegistration,
} from "../api/credentials.ts";
import { createPublicKeyCredential } from "../services/credential.ts";
import type { UserCredential } from "../types/user-credential.ts";
import { extractJwtPayload } from "../utils/extract-jwt-payload.ts";

export const CredentialsPanel = () => {
    const { accessToken } = useAuth();
    const [credentials, setCredentials] = useState<UserCredential[]>([]);
    const [loading, setLoading] = useState(true);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (!accessToken) return;

        void getUserCredentials(accessToken)
            .then(setCredentials)
            .catch(error => setError(error instanceof Error ? error.message : "Could not load credentials"))
            .finally(() => setLoading(false));
    }, [accessToken]);

    const handleAdd = async () => {
        setBusy(true);
        setError(null);
        try {
            const response = await startCredentialRegistration(accessToken);
            const payload = extractJwtPayload(response.jwtToken);
            const credential = await createPublicKeyCredential(JSON.parse(payload.request));
            if (!credential) return;

            await finishCredentialRegistration(accessToken, response.jwtToken, credential);
            setCredentials(await getUserCredentials(accessToken));
        } catch (error) {
            setError(error instanceof Error ? error.message : "Could not add credential");
        } finally {
            setBusy(false);
        }
    };

    const handleDelete = async (credentialId: string) => {
        setBusy(true);
        setError(null);
        try {
            await deleteCredential(accessToken, credentialId);
            setCredentials(await getUserCredentials(accessToken));
        } catch (error) {
            setError(error instanceof Error ? error.message : "Could not delete credential");
        } finally {
            setBusy(false);
        }
    };

    return (
        <section className="space-y-4 min-w-0 lg:max-h-[56.25cqw] lg:overflow-y-auto" aria-label="Credentials">
            <h2 className="text-2xl font-semibold">Credentials</h2>
            <div className="card bg-base-200 border border-base-300 shadow-sm">
                <div className="card-body">
                    <p className="text-sm opacity-70">Passkeys registered to your account.</p>

                    {error && <div role="alert" className="alert alert-error"><span>{error}</span></div>}

                    {loading ? (
                        <span className="loading loading-spinner loading-sm" aria-label="Loading credentials" />
                    ) : credentials.length === 0 ? (
                        <p>No credentials registered yet.</p>
                    ) : (
                        <ul className="list bg-base-100 rounded-box">
                            {credentials.map((credential, index) => (
                                <li className="list-row" key={credential.id}>
                                    <div className="min-w-0">
                                        <div className="font-medium">Credential {index + 1}</div>
                                        <div className="text-sm opacity-70 break-all">{credential.id}</div>
                                        <div className="text-sm opacity-70">
                                            {credential.createdAt ? new Date(credential.createdAt).toLocaleDateString() : "Registered"}
                                        </div>
                                    </div>
                                    {credentials.length > 1 && (
                                        <button
                                            type="button"
                                            className="btn btn-ghost btn-sm btn-square"
                                            aria-label={`Remove credential ${index + 1}`}
                                            disabled={busy}
                                            onClick={() => void handleDelete(credential.id)}
                                        >
                                            ×
                                        </button>
                                    )}
                                </li>
                            ))}
                        </ul>
                    )}

                    <div className="card-actions justify-end">
                        <button type="button" className="btn btn-primary btn-sm" disabled={busy || loading} onClick={() => void handleAdd()}>
                            Add credential
                        </button>
                    </div>
                </div>
            </div>
        </section>
    );
};
