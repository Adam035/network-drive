import {UserDetailsPanel} from "../features/user/components/UserDetailsPanel.tsx";
import {VolumeAccessPanel} from "../features/volume/components/VolumeAccessPanel.tsx";
import {DevicesPanel} from "../features/device/components/DevicesPanel.tsx";


export const Profile = () => {
    return (
        <div className="space-y-6">
            <div className="card bg-base-200 shadow-sm border border-base-300">
                <div className="card-body">
                    <UserDetailsPanel />
                </div>
            </div>
            <VolumeAccessPanel />
            <DevicesPanel />
        </div>
    );
};
