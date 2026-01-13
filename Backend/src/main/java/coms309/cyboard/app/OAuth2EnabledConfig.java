package coms309.cyboard.app;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(
        name = "spring.security.oauth2.client.registration.google.client-id",
        matchIfMissing = false
)
public class OAuth2EnabledConfig {


}