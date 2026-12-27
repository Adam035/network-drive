package io.github.adam035.desktopfs.infrastructure.winfsp.service;

import com.github.jnrwinfspteam.jnrwinfsp.api.*;
import io.github.adam035.desktopfs.application.usecase.GetSecurityDescriptorUseCase;
import io.github.adam035.desktopfs.application.usecase.UpdateSecurityDescriptorUseCase;
import io.github.adam035.desktopfs.domain.registry.OpenFileStateRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class SecurityService {

    private static final String DEFAULT_DESCRIPTOR = "O:BAG:BAD:PAR(A;OICI;FA;;;SY)(A;OICI;FA;;;BA)(A;OICI;FA;;;WD)";

    private final OpenFileStateRegistry openFileStateRegistry;

    private final OpenService openService;

    private final GetSecurityDescriptorUseCase getSecurityDescriptorUseCase;

    private final UpdateSecurityDescriptorUseCase updateSecurityDescriptorUseCase;

    public Optional<SecurityResult> getSecurityByName(String path, String volumeLabel) throws NTStatusException {
        Optional<FileInfo> fileInfo = openService.findFileInfo(path, volumeLabel);

        if (fileInfo.isEmpty()) {
            return Optional.empty();
        }

        Set<FileAttributes> fileAttributes = fileInfo.get().getFileAttributes();
        byte[] securityDescriptor = getSecurityDescriptor(path, volumeLabel);

        return Optional.of(new SecurityResult(securityDescriptor, fileAttributes));
    }

    public byte[] getSecurity(OpenContext openContext, String volumeLabel) throws NTStatusException {
        String path = getOpenFilePath(openContext);
        return getSecurityDescriptor(path, volumeLabel);
    }

    public void setSecurity(OpenContext openContext, byte[] securityDescriptor, String volumeLabel) throws NTStatusException {
        String path = getOpenFilePath(openContext);

        if (!isValidSecurityDescriptor(securityDescriptor)) {
            log.warn("Ignoring invalid security descriptor for {}", path);
            return;
        }

        updateSecurityDescriptorUseCase.updateSecurityDescriptor(path, securityDescriptor, volumeLabel);
    }

    private byte[] getSecurityDescriptor(String path, String volumeLabel) throws NTStatusException {
        Optional<byte[]> stored = getSecurityDescriptorUseCase.getSecurityDescriptor(path, volumeLabel);

        if (stored.isPresent()) {
            if (isValidSecurityDescriptor(stored.get())) {
                return stored.get();
            }

            log.warn("Invalid stored security descriptor for {}", path);
        }

        return SecurityDescriptorHandler.securityDescriptorToBytes(DEFAULT_DESCRIPTOR);
    }

    private boolean isValidSecurityDescriptor(byte[] securityDescriptor) {
        if (securityDescriptor == null || securityDescriptor.length < 20
                || securityDescriptor[0] != 1 || (securityDescriptor[3] & 0x80) == 0) {
            return false;
        }

        try {
            SecurityDescriptorHandler.securityDescriptorToString(securityDescriptor);
            return true;
        } catch (NTStatusException e) {
            return false;
        }
    }

    private String getOpenFilePath(OpenContext openContext) {
        return openFileStateRegistry.require(openContext.getFileHandle()).getPath();
    }

}
