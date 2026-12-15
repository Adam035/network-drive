package io.github.adam035.desktopfs.infrastructure.cache.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@EnableCaching
@Configuration
public class CacheConfiguration {

    @Value("${network-drive.cache.storage-resources.expire-after-write}")
    private long storageResourcesExpireAfterWrite;

    @Value("${network-drive.cache.storage-resources.maximum-size}")
    private long storageResourcesMaximumSize;

    @Value("${network-drive.cache.directory-listings.expire-after-write}")
    private long directoryListingsExpireAfterWrite;

    @Value("${network-drive.cache.directory-listings.maximum-size}")
    private long directoryListingsMaximumSize;

    @Value("${network-drive.cache.volume-key-envelopes.expire-after-write}")
    private long volumeKeyEnvelopesExpireAfterWrite;

    @Value("${network-drive.cache.volume-key-envelopes.maximum-size}")
    private long volumeKeyEnvelopesMaximumSize;

    @Value("${network-drive.cache.file-chunks.expire-after-write}")
    private long fileChunksExpireAfterWrite;

    @Value("${network-drive.cache.file-chunks.maximum-size}")
    private long fileChunksMaximumSize;

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();

        CaffeineCache storageResources = new CaffeineCache(
                "storageResources",
                Caffeine.newBuilder()
                        .expireAfterWrite(Duration.ofSeconds(storageResourcesExpireAfterWrite))
                        .maximumSize(storageResourcesMaximumSize)
                        .build()
        );

        CaffeineCache directoryListings = new CaffeineCache(
                "directoryListings",
                Caffeine.newBuilder()
                        .expireAfterWrite(Duration.ofSeconds(directoryListingsExpireAfterWrite))
                        .maximumSize(directoryListingsMaximumSize)
                        .build()
        );

        CaffeineCache volumeKeyEnvelopes = new CaffeineCache(
                "volumeKeyEnvelopes",
                Caffeine.newBuilder()
                        .expireAfterWrite(Duration.ofSeconds(volumeKeyEnvelopesExpireAfterWrite))
                        .maximumSize(volumeKeyEnvelopesMaximumSize)
                        .build()
        );

        CaffeineCache fileChunks = new CaffeineCache(
                "fileChunks",
                Caffeine.newBuilder()
                        .expireAfterWrite(Duration.ofSeconds(fileChunksExpireAfterWrite))
                        .maximumSize(fileChunksMaximumSize)
                        .build()
        );

        cacheManager.setCaches(List.of(storageResources, directoryListings, volumeKeyEnvelopes, fileChunks));

        return cacheManager;
    }

}
