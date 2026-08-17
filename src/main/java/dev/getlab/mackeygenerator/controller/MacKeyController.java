package dev.getlab.mackeygenerator.controller;

import dev.getlab.mackeygenerator.dto.MacKeyResponse;
import dev.getlab.mackeygenerator.service.MacKeyGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static dev.getlab.mackeygenerator.controller.MacKeyController.ROOT;

@RestController
@RequestMapping(ROOT)
@RequiredArgsConstructor
public class MacKeyController {
    public static final String ROOT = "/api";
    public static final String MAC_KEY = "/mac-key";

    private final MacKeyGenerator macKeyGenerator;

    @GetMapping(value = MAC_KEY)
    public ResponseEntity<MacKeyResponse> generate(
            @RequestParam String mac,
            @RequestParam(required = false) String prefix
    ) {
        return ResponseEntity.ok(macKeyGenerator.generateMacKey(mac, prefix));
    }
}
