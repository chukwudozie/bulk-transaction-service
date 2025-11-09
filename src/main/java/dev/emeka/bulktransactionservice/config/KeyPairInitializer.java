package dev.emeka.bulktransactionservice.config;

import dev.emeka.bulktransactionservice.utility.RSAKeyPairGenerator;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;

@Configuration
@Order(1)
@Slf4j
public class KeyPairInitializer {

    @Value("${jwt.private-key-path}")
    private String privateKeyFile;
    @Value("${jwt.public-key-path}")
    private String publicKeyFile;

    @PostConstruct
    public void initializeKeys() {


        try {
            Path privateKeyPath = Paths.get(privateKeyFile.replace("file:", ""));
            Path publicKeyPath = Paths.get(publicKeyFile.replace("file:", ""));

            log.info("🔍 Checking for RSA keys:");
            log.info("   📁 Private key (relative): {}", privateKeyPath);
            log.info("   📁 Private key (absolute): {}", privateKeyPath.toAbsolutePath());
            log.info("   📁 Public key (relative): {}", publicKeyPath);
            log.info("   📁 Public key (absolute): {}", publicKeyPath.toAbsolutePath());
            log.info("   ✓ Private key exists? {}", Files.exists(privateKeyPath));
            log.info("   ✓ Public key exists? {}", Files.exists(publicKeyPath));

            if (!Files.exists(privateKeyPath) || !Files.exists(publicKeyPath)) {
                log.info("RSA keys not found. Generating new key pair...");

                Files.createDirectories(privateKeyPath.getParent());
                KeyPair keyPair = RSAKeyPairGenerator.generateKeyPair();
                RSAKeyPairGenerator.savePrivateKey(keyPair.getPrivate(),
                        privateKeyPath.toString());
                RSAKeyPairGenerator.savePublicKey(keyPair.getPublic(),
                        publicKeyPath.toString());

                log.info("✅ Generated new RSA key pair");
                log.info("   📁 Private key saved to: {}", privateKeyPath.toAbsolutePath());
                log.info("   📁 Public key saved to: {}", publicKeyPath.toAbsolutePath());

            }else {
                log.info("✅ RSA keys already exist at:");
                log.info("   📁 {}", privateKeyPath.toAbsolutePath());
                log.info("   📁 {}", publicKeyPath.toAbsolutePath());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate keys", e);
        }
    }
}