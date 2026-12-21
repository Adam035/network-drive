import React, { useCallback, useEffect, useMemo, useState} from "react";
import type { LoginResponse } from "../features/auth/types/finish-login-response.ts";
import type { AuthTokensResponse } from "../features/auth/types/auth-tokens-response.ts";
import type { AuthContextValue } from "../features/auth/types/auth-context-value.ts";
import { login as loginRequest } from "../features/auth/services/login.ts";
import { logout as logoutApi, rotateAuthTokens as rotateAuthTokensApi } from "../features/auth/api/auth-tokens.ts";
import { extractJwtPayload } from "../features/auth/utils/extract-jwt-payload.ts";
import { AuthContext } from "./auth-context.ts";

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
    const [accessToken, setAccessToken] = useState<string>("");
    const [refreshToken, setRefreshToken] = useState<string>("");
    const [isInitializing, setIsInitializing] = useState(true);

    const clearTokens = useCallback(() => {
        setAccessToken("");
        setRefreshToken("");
    }, []);

    const logout = useCallback(async () => {
        if (navigator.locks) {
            await navigator.locks.request("network-drive-token-rotation", logoutApi);
        } else {
            await logoutApi();
        }
        clearTokens();
    }, [clearTokens]);

    const rotateAuthTokens = useCallback(async (): Promise<AuthTokensResponse | undefined> => {
        try {
            const response = navigator.locks
                ? await navigator.locks.request("network-drive-token-rotation", rotateAuthTokensApi)
                : await rotateAuthTokensApi();
            if (!response) return;

            setAccessToken(response.accessToken);
            setRefreshToken(response.refreshToken);

            return response;
        } catch (error) {
            console.error("Failed to rotate auth tokens:", error);
            clearTokens();
        }
    }, [clearTokens]);

    useEffect(() => {
        const init = async () => {
            try {
                await rotateAuthTokens();
            } finally {
                setIsInitializing(false);
            }
        };
        void init();
    }, [rotateAuthTokens]);

    useEffect(() => {
        if (!accessToken) return;

        const { exp } = extractJwtPayload(accessToken);
        const delay = Math.max(0, exp * 1000 - Date.now() - 30_000);
        const timeout = window.setTimeout(() => void rotateAuthTokens(), delay);
        return () => window.clearTimeout(timeout);
    }, [accessToken, rotateAuthTokens]);

    const login = useCallback(async (): Promise<LoginResponse | undefined> => {
        try {
            const response = await loginRequest();
            if (!response) return;

            setAccessToken(response.authTokens?.accessToken ?? "");
            setRefreshToken(response.authTokens?.refreshToken ?? "");

            return response;
        } catch (error) {
            console.error("Login failed:", error);
        }
    }, []);

    const value = useMemo<AuthContextValue>(
        () => ({ accessToken, refreshToken, rotateAuthTokens, login, logout, isInitializing }),
        [accessToken, refreshToken, rotateAuthTokens, login, logout, isInitializing],
    );

    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
};
