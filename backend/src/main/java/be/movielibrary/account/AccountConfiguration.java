package be.movielibrary.account;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class AccountConfiguration {
    static final String ISSUER = "movie-library";
    static final String AUDIENCE = "movie-library-api";

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey jwtKey(@Value("${movie.jwt-secret}") String encodedKey) {
        byte[] key = Base64.getDecoder().decode(encodedKey);
        if (key.length < 32) {
            throw new IllegalStateException("Set MOVIE_JWT_SECRET to at least 32 random bytes, encoded in Base64.");
        }
        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key, AccountRepository accounts, AccountSettings settings) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        var claims = new DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer(ISSUER),
            new JwtClaimValidator<>("aud", (java.util.List<String> values) -> values != null && values.contains(AUDIENCE)),
            new JwtClaimValidator<>("exp", (java.time.Instant expiration) -> expiration != null),
            new JwtClaimValidator<>("sub", (String subject) -> subject != null && !subject.isBlank()));
        decoder.setJwtValidator(token -> {
            var validation = claims.validate(token);
            return validation.hasErrors() ? validation : currentSession(token, accounts, settings);
        });
        return decoder;
    }

    static OAuth2TokenValidatorResult currentSession(Jwt token, AccountRepository accounts, AccountSettings settings) {
        if (token.getClaims().get("uid") instanceof Number id
            && token.getClaims().get("version") instanceof Number version
            && token.getClaims().get("sid") instanceof String sid
            && accounts.findForSession(token.getSubject(), sid).filter(account ->
                account.id() == id.longValue() && account.sessionVersion() == version.longValue() && account.enabled()
                && (!settings.requireVerifiedEmail() || account.emailVerified())).isPresent()) {
            return OAuth2TokenValidatorResult.success();
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Sign in again.", null));
    }

    @Bean
    ThreadPoolTaskExecutor accountMailExecutor() {
        var executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(32);
        executor.setThreadNamePrefix("account-mail-");
        return executor;
    }

    @Bean
    SecurityFilterChain webSecurity(HttpSecurity http) throws Exception {
        return http
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // API calls use bearer tokens. Cookie endpoints require a same-origin custom header below.
            .csrf(AbstractHttpConfigurer::disable)
            .requestCache(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(requests -> requests
                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/index.html", "/styles.css", "/app.js",
                    "/assets/**", "/api/health", "/auth/options").permitAll()
                .requestMatchers(HttpMethod.POST, "/auth/refresh", "/auth/logout")
                    .access((authentication, context) -> {
                        var request = context.getRequest();
                        var site = request.getHeader("Sec-Fetch-Site");
                        return new AuthorizationDecision("1".equals(request.getHeader("X-Movie-Library"))
                            && (site == null || "same-origin".equals(site)));
                    })
                .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login", "/auth/verification/request",
                    "/auth/verification/confirm", "/auth/password/request", "/auth/password/reset").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(resource -> resource.jwt(Customizer.withDefaults()))
            .build();
    }
}
