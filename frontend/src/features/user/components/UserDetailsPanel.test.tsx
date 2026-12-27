import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { UserDetailsPanel } from "./UserDetailsPanel.tsx";
import { getUserDetails } from "../api/get-user-details.ts";
import { updateUser } from "../api/update-user.ts";

const auth = vi.hoisted(() => ({ logout: vi.fn() }));

vi.mock("../../../providers/auth-context.ts", () => ({
    useAuth: () => ({ accessToken: "access", logout: auth.logout }),
}));

vi.mock("../../auth/utils/extract-jwt-payload.ts", () => ({
    extractJwtPayload: () => ({ sub: "user-1" }),
}));

vi.mock("../api/get-user-details.ts", () => ({ getUserDetails: vi.fn() }));
vi.mock("../api/update-user.ts", () => ({ updateUser: vi.fn() }));

describe("UserDetailsPanel", () => {
    beforeEach(() => {
        vi.clearAllMocks();
        vi.mocked(getUserDetails).mockResolvedValue({
            id: "user-1",
            username: "alice",
            email: "alice@example.com",
        });
    });

    it("should save changed account fields", async () => {
        vi.mocked(updateUser).mockResolvedValue({
            id: "user-1",
            username: "new-name",
            email: "alice@example.com",
        });
        render(<UserDetailsPanel />);
        fireEvent.click(await screen.findByRole("button", { name: "Edit" }));
        fireEvent.change(screen.getByRole("textbox", { name: "Username" }), {
            target: { value: "new-name" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Save" }));

        await waitFor(() => expect(updateUser).toHaveBeenCalledWith("user-1", "access", {
            username: "new-name",
            email: "alice@example.com",
        }));
        expect(await screen.findByRole("button", { name: "Edit" })).toBeInTheDocument();
    });

    it("should restore original values after canceling edit", async () => {
        render(<UserDetailsPanel />);
        fireEvent.click(await screen.findByRole("button", { name: "Edit" }));
        fireEvent.change(screen.getByRole("textbox", { name: "Username" }), {
            target: { value: "discarded" },
        });

        fireEvent.click(screen.getByRole("button", { name: "Cancel" }));

        expect(screen.getByTitle("alice")).toHaveTextContent("alice");
        expect(updateUser).not.toHaveBeenCalled();
    });
});
