package com.fishyfinds.isa.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javax.crypto.SecretKey;
import io.jsonwebtoken.security.Keys;
import com.fishyfinds.isa.model.beans.users.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;

@Component
public class TokenUtils {

        // Izdavac tokena
        @Value("spring-security-example")
        private String APP_NAME;

        // Tajna koju samo backend aplikacija treba da zna kako bi mogla da generise i proveri JWT https://jwt.io/
        @Value("somesecret")
        public String SECRET;

        // Period vazenja
        @Value("300000")
        private int EXPIRES_IN;

        // Naziv headera kroz koji ce se prosledjivati JWT u komunikaciji server-klijent
        @Value("Authorization")
        private String AUTH_HEADER;

        // Moguce je generisati JWT za razlicite klijente (npr. web i mobilni klijenti nece imati isto trajanje JWT, JWT za mobilne klijente ce trajati duze jer se mozda aplikacija redje koristi na taj nacin)
        private static final String AUDIENCE_UNKNOWN = "unknown";
        private static final String AUDIENCE_WEB = "web";
        private static final String AUDIENCE_MOBILE = "mobile";
        private static final String AUDIENCE_TABLET = "tablet";


        // Funkcija za generisanje JWT token
        public String generateToken(String username) {
            return Jwts.builder()
                    .issuer(APP_NAME)
                    .subject(username)
                    .audience().add(generateAudience()).and()
                    .issuedAt(new Date())
                    .expiration(generateExpirationDate())
                    // .claim("key", value) //moguce je postavljanje proizvoljnih podataka u telo JWT tokena
                    .signWith(signingKey(), Jwts.SIG.HS512).compact();
        }

        private String generateAudience() {
//		Moze se iskoristiti org.springframework.mobile.device.Device objekat za odredjivanje tipa uredjaja sa kojeg je zahtev stigao.

//		String audience = AUDIENCE_UNKNOWN;
//		if (device.isNormal()) {
//			audience = AUDIENCE_WEB;
//		} else if (device.isTablet()) {
//			audience = AUDIENCE_TABLET;
//		} else if (device.isMobile()) {
//			audience = AUDIENCE_MOBILE;
//		}
            return AUDIENCE_WEB;
        }

        private Date generateExpirationDate() {
            return new Date(new Date().getTime() + EXPIRES_IN);
        }

        // Funkcija za refresh JWT tokena
        public String refreshToken(String token) {
            String refreshedToken;
            try {
                final Claims claims = this.getAllClaimsFromToken(token);
                refreshedToken = Jwts.builder()
                        .claims(claims)
                        .issuedAt(new Date())
                        .expiration(generateExpirationDate())
                        .signWith(signingKey(), Jwts.SIG.HS512).compact();
            } catch (Exception e) {
                refreshedToken = null;
            }
            return refreshedToken;
        }

        public boolean canTokenBeRefreshed(String token, Date lastPasswordReset) {
            final Date created = this.getIssuedAtDateFromToken(token);
            return (!(this.isCreatedBeforeLastPasswordReset(created, lastPasswordReset))
                    && (!(this.isTokenExpired(token)) || this.ignoreTokenExpiration(token)));
        }

        // Funkcija za validaciju JWT tokena
        public Boolean validateToken(String token, UserDetails userDetails) {
            User user = (User) userDetails;
            final String username = getUsernameFromToken(token);
            final Date created = getIssuedAtDateFromToken(token);

            return (username != null && username.equals(userDetails.getUsername())
                    && !isTokenExpired(token)
                 /*   && !isCreatedBeforeLastPasswordReset(created, user.getLastPasswordResetDate())*/);
        }

        public String getUsernameFromToken(String token) {
            String username;
            try {
                final Claims claims = this.getAllClaimsFromToken(token);
                username = claims.getSubject();
            } catch (Exception e) {
                username = null;
            }
            return username;
        }

        public Date getIssuedAtDateFromToken(String token) {
            Date issueAt;
            try {
                final Claims claims = this.getAllClaimsFromToken(token);
                issueAt = claims.getIssuedAt();
            } catch (Exception e) {
                issueAt = null;
            }
            return issueAt;
        }

        public String getAudienceFromToken(String token) {
            String audience;
            try {
                final Claims claims = this.getAllClaimsFromToken(token);
                audience = claims.getAudience() == null ? null : String.join(",", claims.getAudience());
            } catch (Exception e) {
                audience = null;
            }
            return audience;
        }

        public Date getExpirationDateFromToken(String token) {
            Date expiration;
            try {
                final Claims claims = this.getAllClaimsFromToken(token);
                expiration = claims.getExpiration();
            } catch (Exception e) {
                expiration = null;
            }
            return expiration;
        }

        public int getExpiredIn() {
            return EXPIRES_IN;
        }

        // Funkcija za preuzimanje JWT tokena iz zahteva
        public String getToken(HttpServletRequest request) {
            String authHeader = getAuthHeaderFromHeader(request);

            // JWT se prosledjuje kroz header Authorization u formatu:
            // Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
            if (authHeader != null) {
                final JSONObject obj;
                try {
                    obj = new JSONObject(authHeader);
                    authHeader = obj.getString("accessToken");
                    return authHeader;
                } catch (JSONException e) {
                }
            }
            return null;
        }

        public String getAuthHeaderFromHeader(HttpServletRequest request) {
            return request.getHeader(AUTH_HEADER);
        }

        private Boolean isCreatedBeforeLastPasswordReset(Date created, Date lastPasswordReset) {
            return (lastPasswordReset != null && created.before(lastPasswordReset));
        }

        private Boolean isTokenExpired(String token) {
            final Date expiration = this.getExpirationDateFromToken(token);
            return expiration == null || expiration.before(new Date());
        }

        private Boolean ignoreTokenExpiration(String token) {
            String audience = this.getAudienceFromToken(token);
            return (audience.equals(AUDIENCE_TABLET) || audience.equals(AUDIENCE_MOBILE));
        }

        // Funkcija za citanje svih podataka iz JWT tokena
        private Claims getAllClaimsFromToken(String token) {
            Claims claims;
            try {
                claims = Jwts.parser()
                        .verifyWith(signingKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();
            } catch (Exception e) {
                claims = null;
            }
            return claims;
        }
	// jjwt 0.12 requires an HMAC key of at least 512 bits for HS512, so the key is derived from SECRET with SHA-512.
	private SecretKey signingKey() {
		try {
			return Keys.hmacShaKeyFor(MessageDigest.getInstance("SHA-512").digest(SECRET.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
