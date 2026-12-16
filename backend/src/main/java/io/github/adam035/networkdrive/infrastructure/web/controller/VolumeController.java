package io.github.adam035.networkdrive.infrastructure.web.controller;

import io.github.adam035.networkdrive.application.dto.VolumeResult;
import io.github.adam035.networkdrive.application.dto.VolumeKeyEnvelopeResult;
import io.github.adam035.networkdrive.application.dto.VolumeAccessResult;
import io.github.adam035.networkdrive.application.dto.GrantVolumeAccessCommand;
import io.github.adam035.networkdrive.application.usecase.GetAvailableVolumeLabelsUseCase;
import io.github.adam035.networkdrive.application.usecase.GetVolumeUseCase;
import io.github.adam035.networkdrive.application.usecase.GetVolumeKeyEnvelopeUseCase;
import io.github.adam035.networkdrive.application.usecase.GrantVolumeAccessUseCase;
import io.github.adam035.networkdrive.application.usecase.RevokeVolumeAccessUseCase;
import io.github.adam035.networkdrive.application.usecase.GetVolumeAccessesUseCase;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.Collection;

@RestController
@AllArgsConstructor
@RequestMapping("/api/volumes")
public class VolumeController {

    private final GetVolumeUseCase getVolumeUseCase;

    private final GetAvailableVolumeLabelsUseCase getAvailableVolumeLabelsUseCase;

    private final GetVolumeKeyEnvelopeUseCase getVolumeKeyEnvelopeUseCase;

    private final GrantVolumeAccessUseCase grantVolumeAccessUseCase;

    private final RevokeVolumeAccessUseCase revokeVolumeAccessUseCase;

    private final GetVolumeAccessesUseCase getVolumeAccessesUseCase;

    @PostMapping("/{volumeLabel}/access")
    @ResponseStatus(HttpStatus.CREATED)
    public void grantVolumeAccessByUsername(
            @PathVariable String volumeLabel,
            @RequestBody GrantVolumeAccessCommand command
    ) {
        grantVolumeAccessUseCase.grantVolumeAccessByUsername(volumeLabel, command.username());
    }

    @GetMapping("/{volumeLabel}/access")
    public Collection<VolumeAccessResult> getVolumeAccesses(@PathVariable String volumeLabel) {
        return getVolumeAccessesUseCase.getVolumeAccesses(volumeLabel);
    }

    @PostMapping("/{volumeLabel}/access/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void grantVolumeAccess(@PathVariable String volumeLabel, @PathVariable String userId) {
        grantVolumeAccessUseCase.grantVolumeAccess(volumeLabel, userId);
    }

    @DeleteMapping("/{volumeLabel}/access/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeVolumeAccess(@PathVariable String volumeLabel, @PathVariable String userId) {
        revokeVolumeAccessUseCase.revokeVolumeAccess(volumeLabel, userId);
    }

    @GetMapping("/{volumeLabel}/key-envelope")
    public VolumeKeyEnvelopeResult getVolumeKeyEnvelope(
            @PathVariable String volumeLabel,
            @RequestHeader("X-Device-Id") String deviceId
    ) {
        return getVolumeKeyEnvelopeUseCase.getVolumeKeyEnvelope(volumeLabel, deviceId);
    }

    @GetMapping("/{volumeLabel}")
    public VolumeResult getVolume(@PathVariable String volumeLabel) {
        return getVolumeUseCase.getVolume(volumeLabel);
    }

    @GetMapping
    public Set<String> getAvailableVolumeLabels() {
        return getAvailableVolumeLabelsUseCase.getAvailableVolumeLabels();
    }

}
