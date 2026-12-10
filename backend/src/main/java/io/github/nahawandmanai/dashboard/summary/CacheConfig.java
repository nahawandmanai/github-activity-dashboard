package io.github.nahawandmanai.dashboard.summary;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Caching lives in its own configuration class rather than on the application class, so
 * test slices such as @WebMvcTest (which don't load cache auto-configuration) still start.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
