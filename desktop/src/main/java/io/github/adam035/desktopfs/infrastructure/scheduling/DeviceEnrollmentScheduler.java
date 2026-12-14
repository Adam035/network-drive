package io.github.adam035.desktopfs.infrastructure.scheduling;

import io.github.adam035.desktopfs.application.usecase.ProcessDeviceEnrollmentsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceEnrollmentScheduler {

    private final ProcessDeviceEnrollmentsUseCase processDeviceEnrollmentsUseCase;

    @Scheduled(initialDelay = 1, fixedDelay = 15, timeUnit = TimeUnit.MINUTES)
    public void processPendingDeviceEnrollments() {
        try {
            processDeviceEnrollmentsUseCase.processPendingDeviceEnrollments();
        } catch (RuntimeException e) {
            log.warn("Could not retrieve pending device enrollments", e);
        }
    }

}
