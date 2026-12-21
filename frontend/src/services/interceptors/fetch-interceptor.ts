import { useAuth } from "../../providers/auth-context.ts";

export const useFetchWithInterceptor = () => {
    const { refreshToken, rotateAuthTokens } = useAuth();

    return async (url: string, request: Request): Promise<Response> => {
        const response = await fetch(url, request);

        if (!refreshToken || response.status !== 401) return response;

        const authTokens = await rotateAuthTokens();
        if (!authTokens) return response;

        return fetch(url, {
            ...request,
            headers: {
                ...(request?.headers ?? {}),
                Authorization: `Bearer ${authTokens.accessToken}`,
            },
        });
    };
};
