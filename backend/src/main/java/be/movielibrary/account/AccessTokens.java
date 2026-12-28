package be.movielibrary.account;

import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

@Component
class AccessTokens {
    private final JwtEncoder tokens;

    AccessTokens(JwtEncoder tokens) {
        this.tokens = tokens;
    }

    String issue(Account account, String sessionId) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(AccountConfiguration.ISSUER)
            .audience(List.of(AccountConfiguration.AUDIENCE)).subject(account.email())
            .claim("uid", account.id()).claim("version", account.sessionVersion()).claim("sid", sessionId)
            .issuedAt(now).expiresAt(now.plusSeconds(1800)).build();
        return tokens.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    }
}
