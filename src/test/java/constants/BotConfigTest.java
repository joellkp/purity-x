package constants;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BotConfigTest {
    @Test
    void emojiSettingsValidateWithoutDiscord() {
        assertDoesNotThrow(() -> BotConfig.validateEmoji("pin", "📌"));
        assertDoesNotThrow(() -> BotConfig.validateEmoji("pin", "<:pin:123>"));
        assertThrows(IllegalArgumentException.class, () -> BotConfig.validateEmoji("pin", "not an emoji"));
    }

    @Test
    void templateOverridesPreserveArgumentTypes() {
        assertDoesNotThrow(() -> BotConfig.validateTemplate("result", "%s bekommt %d", "%s erhält %d"));
        assertThrows(IllegalArgumentException.class, () -> BotConfig.validateTemplate("result", "%d %s", "%s %d"));
        assertThrows(IllegalArgumentException.class, () -> BotConfig.validateTemplate("result", "%s %", "%s"));
    }
}
