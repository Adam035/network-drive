package io.github.adam035.networkdrive.domain.service;

import io.github.adam035.networkdrive.domain.exception.AccountTierDoesNotExistException;
import io.github.adam035.networkdrive.domain.model.AccountTier;
import io.github.adam035.networkdrive.domain.repository.AccountTierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountTierService {

    private final AccountTierRepository accountTierRepository;

    public AccountTier getFreeAccountTier() {
        return accountTierRepository.findByName("Free")
                .orElseThrow(AccountTierDoesNotExistException::new);
    }

}
