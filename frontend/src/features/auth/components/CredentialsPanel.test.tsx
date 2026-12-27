import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { CredentialsPanel } from "./CredentialsPanel.tsx";
import { deleteCredential, getUserCredentials } from "../api/credentials.ts";

vi.mock("../../../providers/auth-context.ts", () => ({
    useAuth: () => ({ accessToken: "access" }),
}));

vi.mock("../api/credentials.ts", () => ({
    getUserCredentials: vi.fn(),
    deleteCredential: vi.fn(),
    startCredentialRegistration: vi.fn(),
    finishCredentialRegistration: vi.fn(),
}));

vi.mock("../services/credential.ts", () => ({
    createPublicKeyCredential: vi.fn(),
}));

describe("CredentialsPanel", () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it("should hide removal when account has one credential", async () => {
        vi.mocked(getUserCredentials).mockResolvedValue([{ id: "credential-1", createdAt: null }]);

        render(<CredentialsPanel />);

        expect(await screen.findByText("credential-1")).toBeInTheDocument();
        expect(screen.queryByRole("button", { name: /Remove credential/ })).not.toBeInTheDocument();
    });

    it("should remove selected credential and refresh the list", async () => {
        vi.mocked(getUserCredentials)
            .mockResolvedValueOnce([
                { id: "credential-1", createdAt: null },
                { id: "credential-2", createdAt: null },
            ])
            .mockResolvedValueOnce([{ id: "credential-2", createdAt: null }]);
        vi.mocked(deleteCredential).mockResolvedValue();
        render(<CredentialsPanel />);
        await screen.findByText("credential-1");

        fireEvent.click(screen.getByRole("button", { name: "Remove credential 1" }));

        await waitFor(() => expect(deleteCredential).toHaveBeenCalledWith("access", "credential-1"));
        await waitFor(() => expect(screen.queryByText("credential-1")).not.toBeInTheDocument());
        expect(screen.getByText("credential-2")).toBeInTheDocument();
    });
});
