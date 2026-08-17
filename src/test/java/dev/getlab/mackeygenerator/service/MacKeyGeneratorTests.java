package dev.getlab.mackeygenerator.service;

import dev.getlab.mackeygenerator.dto.MacKeyResponse;
import dev.getlab.mackeygenerator.mapper.MacKeyMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MacKeyGeneratorTests {

    @Mock
    private MacKeyMapper macKeyMapper;

    @InjectMocks
    private MacKeyGenerator macKeyGenerator;

    @Test
    void usesDefaultPrefixWhenPrefixIsNotProvided() {
        String expectedKey = "ce304708c7c6296a9ceed1bd417ff8aa";
        when(macKeyMapper.toResponse(expectedKey)).thenReturn(new MacKeyResponse(expectedKey));

        MacKeyResponse response = macKeyGenerator.generateMacKey("AA:BB:CC:DD:EE:FF", null);

        assertEquals(expectedKey, response.getMacKey());
    }

    @Test
    void usesCustomPrefixWhenProvided() {
        String expectedKey = "ade87a14262230a357514ed343d6aee7";
        when(macKeyMapper.toResponse(expectedKey)).thenReturn(new MacKeyResponse(expectedKey));

        MacKeyResponse response = macKeyGenerator.generateMacKey(
                "AA:BB:CC:DD:EE:FF",
                "custom-prefix"
        );

        assertEquals(expectedKey, response.getMacKey());
    }

    @Test
    void rejectsNonAsciiPrefix() {
        assertThrows(
                IllegalArgumentException.class,
                () -> macKeyGenerator.generateMacKey("AA:BB:CC:DD:EE:FF", "префикс")
        );
    }
}
