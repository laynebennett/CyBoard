package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // IMPORTANT: required = false makes these optional
    // This prevents errors when OAuth is disabled
    @Autowired(required = false)
    private CustomOAuth2UserService oauth2UserService;

    @Autowired(required = false)
    private OAuth2LoginSuccessHandler successHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login**",
                                "/oauth2/**",
                                "/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui-custom.html",
                                "/users/signup",
                                "/users/login",
                                "/ws/**",
                                "/error"
                        ).permitAll()
                        //.requestMatchers("/api/admin/**", "/admins/**").hasRole("ADMIN")
                        .requestMatchers("/users/**").permitAll()
                        // Changed: All other endpoints are now accessible without authentication
                        // This makes OAuth completely optional - users can access the app with or without it
                        .anyRequest().permitAll()
                );

        // Only configure OAuth if the components are available
        if (oauth2UserService != null && successHandler != null) {
            http.oauth2Login(oauth2 -> oauth2
                    .loginPage("/login")
                    .userInfoEndpoint(userInfo -> userInfo
                            .userService(oauth2UserService)
                    )
                    .successHandler(successHandler)
                    .failureUrl("/login?error=true")
            );
        }

        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}