import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { VolumeAccessPanel } from "./VolumeAccessPanel.tsx";
import {
    getAccessibleVolumes,
    getVolumeAccesses,
    grantVolumeAccess,
    revokeVolumeAccess,
} from "../api/volume-access.ts";

vi.mock("../../../providers/auth-context.ts", () => ({
    useAuth: () => ({ accessToken: "access" }),
}));

vi.mock("../../auth/utils/extract-jwt-payload.ts", () => ({
    extractJwtPayload: () => ({ sub: "user-1" }),
}));

vi.mock("../api/volume-access.ts", () => ({
    getAccessibleVolumes: vi.fn(),
    getVolumeAccesses: vi.fn(),
    grantVolumeAccess: vi.fn(),
    revokeVolumeAccess: vi.fn(),
}));

describe("VolumeAccessPanel", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        vi.mocked(getAccessibleVolumes).mockResolvedValue([
            { volumeLabel: "alice", ownerUsername: "alice", owner: true },
            { volumeLabel: "shared", ownerUsername: "bob", owner: false },
        ]);
        vi.mocked(getVolumeAccesses).mockResolvedValue([]);
    });

    it("should grant access to trimmed username and refresh recipients", async () => {
        vi.mocked(grantVolumeAccess).mockResolvedValue();
        render(<VolumeAccessPanel />);
        await screen.findByText("/alice");

        fireEvent.change(screen.getByRole("textbox", { name: "Username to share with" }), {
            target: { value: "  charlie  " },
        });
        fireEvent.click(screen.getByRole("button", { name: "Share" }));

        await waitFor(() => expect(grantVolumeAccess).toHaveBeenCalledWith("alice", "charlie", "access"));
        await waitFor(() => expect(screen.getByRole("status")).toHaveTextContent("Volume access granted"));
        expect(vi.mocked(getVolumeAccesses).mock.calls.length).toBeGreaterThan(1);
    });

    it("should revoke current user's access when leaving shared volume", async () => {
        vi.mocked(revokeVolumeAccess).mockResolvedValue();
        render(<VolumeAccessPanel />);
        await screen.findByText("/shared");

        fireEvent.click(screen.getByRole("button", { name: "Leave volume /shared" }));

        await waitFor(() => expect(revokeVolumeAccess)
            .toHaveBeenCalledWith("shared", "user-1", "access"));
    });
});
