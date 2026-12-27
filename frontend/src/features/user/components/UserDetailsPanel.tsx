import React, { useEffect, useState } from "react";
import type { UserDetails } from "../types/user-details";
import { useAuth } from "../../../providers/auth-context.ts";
import { getUserDetails } from "../api/get-user-details";
import { extractJwtPayload } from "../../auth/utils/extract-jwt-payload";
import {updateUser} from "../api/update-user.ts";

export const UserDetailsPanel = () => {
    const { accessToken, logout } = useAuth();
    const [userDetails, setUserDetails] = useState<Omit<UserDetails, "id"> | null>(null);
    const [userForm, setUserForm] = useState<Omit<UserDetails, "id">>({ username: "", email: "" });
    const [isEditing, setIsEditing] = useState(false);
    const [isLoggingOut, setIsLoggingOut] = useState(false);
    const [logoutError, setLogoutError] = useState<string | null>(null);

    useEffect(() => {
        if (!accessToken) return;

        const { sub: userId } = extractJwtPayload(accessToken);
        let active = true;
        void getUserDetails(userId, accessToken).then(data => {
            if (!active || !data) return;
            const details = { username: data.username, email: data.email };
            setUserDetails(details);
            setUserForm(details);
        });

        return () => { active = false; };
    }, [accessToken]);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        setUserForm((previous) => ({ ...previous, [e.target.name]: e.target.value }));
    };

    const handleSave = async () => {
        const { sub: userId } = extractJwtPayload(accessToken);
        const updated = await updateUser(userId, accessToken, userForm);
        const details = { username: updated.username, email: updated.email };
        setUserDetails(details);
        setUserForm(details);
        setIsEditing(false);
    };

    const handleCancel = () => {
        if (userDetails) setUserForm(userDetails);
        setIsEditing(false);
    };

    const handleLogout = async () => {
        setIsLoggingOut(true);
        setLogoutError(null);
        try {
            await logout();
        } catch (error) {
            setLogoutError(error instanceof Error ? error.message : "Could not log out");
            setIsLoggingOut(false);
        }
    };

    if (!userDetails) return;

    return (
        <>
            <div className="flex items-center justify-between">
                <h2 className="text-xl font-semibold">{userDetails.username}</h2>
                <span className="badge badge-outline">Details</span>
            </div>
            <div className="divider my-2"></div>
            <div className="space-y-3">
                <label className="flex h-8 items-center gap-3">
                    <span className="w-20 shrink-0 text-sm font-medium">Username</span>
                    {isEditing ? (
                        <input
                            name="username"
                            className="input input-bordered input-sm min-w-0 flex-1 [--font-size:0.875rem]"
                            value={userForm.username}
                            onChange={handleChange}
                        />
                    ) : (
                        <span className="min-w-0 flex-1 truncate pl-[calc(0.75rem+var(--border))] text-sm opacity-70" title={userDetails.username}>{userDetails.username}</span>
                    )}
                </label>
                <label className="flex h-8 items-center gap-3">
                    <span className="w-20 shrink-0 text-sm font-medium">e-mail</span>
                    {isEditing ? (
                        <input
                            name="email"
                            className="input input-bordered input-sm min-w-0 flex-1 [--font-size:0.875rem]"
                            value={userForm.email}
                            onChange={handleChange}
                        />
                    ) : (
                        <span className="min-w-0 flex-1 truncate pl-[calc(0.75rem+var(--border))] text-sm opacity-70" title={userDetails.email}>{userDetails.email}</span>
                    )}
                </label>
            </div>

            {logoutError && <div role="alert" className="alert alert-error mt-4"><span>{logoutError}</span></div>}

            <div className="card-actions justify-between mt-4">
                <button className="btn btn-ghost btn-sm" disabled={isLoggingOut} onClick={() => void handleLogout()}>
                    Log out
                </button>
                {isEditing ? (
                    <>
                        <button className="btn btn-ghost btn-sm" onClick={handleCancel}>
                            Cancel
                        </button>
                        <button className="btn btn-primary btn-sm" onClick={handleSave}>
                            Save
                        </button>
                    </>
                ) : (
                    <button className="btn btn-primary btn-sm" onClick={() => setIsEditing(true)}>
                        Edit
                    </button>
                )}
            </div>
        </>
    );
};
