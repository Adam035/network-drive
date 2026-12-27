import { render, screen } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { DevicesPanel } from "./DevicesPanel.tsx";
import { getUserDevices } from "../api/get-user-devices.ts";

vi.mock("../../../providers/auth-context.ts", () => ({
    useAuth: () => ({ accessToken: "access" }),
}));

vi.mock("../api/get-user-devices.ts", () => ({
    getUserDevices: vi.fn(),
}));

describe("DevicesPanel", () => {
    beforeEach(() => vi.clearAllMocks());

    it("should list devices returned for the signed-in user", async () => {
        vi.mocked(getUserDevices).mockResolvedValue([{ id: "device-1", createdAt: null }]);

        render(<DevicesPanel />);

        expect(await screen.findByText("device-1")).toBeInTheDocument();
        expect(getUserDevices).toHaveBeenCalledWith("access");
    });

    it("should display load failure", async () => {
        vi.mocked(getUserDevices).mockRejectedValue(new Error("Device API unavailable"));

        render(<DevicesPanel />);

        expect(await screen.findByRole("alert")).toHaveTextContent("Device API unavailable");
    });
});
