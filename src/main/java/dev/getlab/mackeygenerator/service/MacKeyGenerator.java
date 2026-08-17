package dev.getlab.mackeygenerator.service;

import dev.getlab.mackeygenerator.dto.MacKeyResponse;
import dev.getlab.mackeygenerator.mapper.MacKeyMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class MacKeyGenerator {

    public static final String DEFAULT_PREFIX = "hsgq1.9a";

    private final MacKeyMapper macKeyMapper;

    public MacKeyResponse generateMacKey(String mac, String prefix) {
        try {
            String normalizedMac = mac
                    .trim()
                    .replace(":", "")
                    .replace("-", "");

            if (!normalizedMac.matches("(?i)[0-9a-f]{12}")) {
                throw new IllegalArgumentException("Invalid MAC address: " + mac);
            }

            String resolvedPrefix = resolvePrefix(prefix);
            String value = resolvedPrefix + normalizedMac.toUpperCase();

            byte[] hash = MessageDigest
                    .getInstance("MD5")
                    .digest(value.getBytes(StandardCharsets.US_ASCII));

            var response = HexFormat.of().formatHex(hash);

            return macKeyMapper.toResponse(response);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 is not available", e);
        }
    }

    private String resolvePrefix(String prefix) {
        if (StringUtils.isBlank(prefix)) {
            return DEFAULT_PREFIX;
        }

        String trimmedPrefix = prefix.trim();
        if (trimmedPrefix.length() > 64 || !trimmedPrefix.matches("[\\x20-\\x7E]+")) {
            throw new IllegalArgumentException("Prefix must contain 1 to 64 printable ASCII characters");
        }

        return trimmedPrefix;
    }
}
