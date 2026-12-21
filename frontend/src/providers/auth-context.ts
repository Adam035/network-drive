import { createContext, useContext } from "react";
import type { AuthContextValue } from "../features/auth/types/auth-context-value.ts";

export const AuthContext = createContext<AuthContextValue | null>(null);

export const useAuth = () => {
    const context = useContext(AuthContext);

    if (!context) throw new Error("useAuth must be used inside AuthProvider");

    return context;
};
