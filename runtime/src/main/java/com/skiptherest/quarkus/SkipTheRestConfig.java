package com.skiptherest.quarkus;

import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import java.net.URI;
import java.time.Duration;

/** Where the tools ask, and how long they wait. */
@ConfigMapping(prefix = "quarkus.skip-the-rest")
@ConfigRoot(phase = ConfigPhase.RUN_TIME)
public interface SkipTheRestConfig {

    /** Where the API stands, with a slash at the end. Change it for a proxy or a test. */
    @WithDefault("https://skiptherest.com/api/")
    URI url();

    /** How long connecting may take. */
    @WithDefault("10s")
    Duration connectTimeout();

    /** How long one question may take. */
    @WithDefault("30s")
    Duration timeout();
}
