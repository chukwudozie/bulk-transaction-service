package dev.emeka.bulktransactionservice.security;

import io.jsonwebtoken.*;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.*;

import static dev.emeka.bulktransactionservice.utility.RSAKeyPairGenerator.*;

@Component
@Slf4j
@DependsOn("keyPairInitializer")  // ← Wait for keys to be generated first!
@Order(2)
public class JwtUtil {


    @Value("${jwt.expiration:86400000}") // 24 hours
    private Long expiration;

    @Value("${jwt.private-key-path}")
    private Resource privateKeyFile;
    @Value("${jwt.public-key-path}")
    private Resource publicKeyFile;

    private PrivateKey privateKey;
    private PublicKey publicKey;

    @PostConstruct
    public void init() throws Exception {
        log.info("🔐 Loading RSA keys from resources...");
        this.privateKey = loadPrivateKeyFromResource(privateKeyFile.getContentAsByteArray());
        log.info("   ✅ Private key loaded from: {}", privateKeyFile.getFilename());
        this.publicKey = loadPublicKeyFromResource(publicKeyFile.getContentAsByteArray());
        log.info("   ✅ Public key loaded from: {}", publicKeyFile.getFilename());

        log.info("🎉 JWT Utility initialized successfully!");
    }


    public String generateToken(String username, List<String> roles) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .issuer("bulk-txn-service")
                .signWith(SignatureAlgorithm.RS256, privateKey)
                .compact();
        

    }
    
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }
    
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        return (List<String>) claims.get("roles");
    }
    
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(publicKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(publicKey)  // ← Uses public key
                    .build()
                    .parseClaimsJws(token);

            log.debug("Token validated successfully");
            return true;

        } catch (ExpiredJwtException e) {
            log.warn("Token expired: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            log.error("Invalid token format: {}", e.getMessage());
            return false;
        } catch (SignatureException e) {
            log.error("Invalid token signature: {}", e.getMessage());
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    public boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }
}