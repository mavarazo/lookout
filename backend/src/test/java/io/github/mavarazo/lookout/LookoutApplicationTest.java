package io.github.mavarazo.lookout;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class LookoutApplicationTest extends AbstractIntegrationTests {

    @Autowired
    private CacheManager cacheManager;

    @Test
    void contextLoads() {}

    @Test
    void cacheManager_provides_caffeine_caches_for_tmdb_data() {
        Set.of(
                        "tmdb_series_genre_cache",
                        "tmdb_series_popular_cache",
                        "tmdb_series_search_cache",
                        "tmdb_series_trending_cache")
                .forEach(cacheName -> {
                    assertThat(cacheManager.getCache(cacheName)).isInstanceOf(CaffeineCache.class);
                });
    }
}
