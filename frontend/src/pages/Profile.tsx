import {UserDetailsPanel} from "../features/user/components/UserDetailsPanel.tsx";
import {VolumeAccessPanel} from "../features/volume/components/VolumeAccessPanel.tsx";
import {DevicesPanel} from "../features/device/components/DevicesPanel.tsx";
import {CredentialsPanel} from "../features/auth/components/CredentialsPanel.tsx";


export const Profile = () => {
    return (
        <div className="@container mx-auto grid w-full grid-cols-1 items-start gap-6 lg:w-[56.25vw] lg:grid-cols-3">
            <VolumeAccessPanel />
            <section className="space-y-4 min-w-0 lg:max-h-[56.25cqw] lg:overflow-y-auto" aria-label="Account details">
                <h2 className="text-2xl font-semibold">Account details</h2>
                <div className="card bg-base-200 shadow-sm border border-base-300">
                    <div className="card-body">
                        <UserDetailsPanel />
                    </div>
                </div>
            </section>
            <div className="min-w-0 space-y-6">
                <CredentialsPanel />
                <DevicesPanel />
            </div>
        </div>
    );
};
