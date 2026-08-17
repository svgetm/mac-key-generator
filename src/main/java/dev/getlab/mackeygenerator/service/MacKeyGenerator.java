package dev.getlab.mackeygenerator.service;

import dev.getlab.mackeygenerator.dto.MacKeyResponse;
import dev.getlab.mackeygenerator.mapper.MacKeyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class MacKeyGenerator {

    private final MacKeyMapper macKeyMapper;

    public MacKeyResponse generateMacKey(String mac) {
        try {
            String normalizedMac = mac
                    .trim()
                    .replace(":", "")
                    .replace("-", "");

            if (!normalizedMac.matches("(?i)[0-9a-f]{12}")) {
                throw new IllegalArgumentException("Invalid MAC address: " + mac);
            }

            String value = "hsgq1.9a" + normalizedMac.toUpperCase();

            byte[] hash = MessageDigest
                    .getInstance("MD5")
                    .digest(value.getBytes(StandardCharsets.US_ASCII));

            var response = HexFormat.of().formatHex(hash);

            return macKeyMapper.toResponse(response);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 is not available", e);
        }
    }
}
