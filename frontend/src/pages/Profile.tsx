import {UserDetailsPanel} from "../features/user/components/UserDetailsPanel.tsx";
import {VolumeAccessPanel} from "../features/volume/components/VolumeAccessPanel.tsx";
import {DevicesPanel} from "../features/device/components/DevicesPanel.tsx";


export const Profile = () => {
    return (
        <div className="grid grid-cols-1 items-start gap-6 lg:grid-cols-3">
            <VolumeAccessPanel />
            <div className="card bg-base-200 shadow-sm border border-base-300 min-w-0">
                <div className="card-body">
                    <UserDetailsPanel />
                </div>
            </div>
            <DevicesPanel />
        </div>
    );
};
