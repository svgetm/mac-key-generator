package dev.getlab.mackeygenerator.controller;

import dev.getlab.mackeygenerator.dto.MacKeyResponse;
import dev.getlab.mackeygenerator.service.MacKeyGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MacKeyController.class)
class MacKeyControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MacKeyGenerator macKeyGenerator;

    @Test
    void returnsGeneratedMacKey() throws Exception {
        when(macKeyGenerator.generateMacKey("AA:BB:CC:DD:EE:FF"))
                .thenReturn(new MacKeyResponse("generated-key"));

        mockMvc.perform(get("/api/mac-key")
                        .param("mac", "AA:BB:CC:DD:EE:FF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.macKey").value("generated-key"));
    }

    @Test
    void returnsBadRequestForInvalidMac() throws Exception {
        when(macKeyGenerator.generateMacKey("invalid"))
                .thenThrow(new IllegalArgumentException("Invalid MAC address: invalid"));

        mockMvc.perform(get("/api/mac-key")
                        .param("mac", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid MAC address: invalid"))
                .andExpect(jsonPath("$.path").value("/api/mac-key"));
    }
}
