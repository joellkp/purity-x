package lang.executable.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lang.executable.command.moderation_commands.BadReputationCommand;
import lang.executable.command.user_commands.BuyCommand;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.junit.jupiter.api.Test;

class CommandRegistrationTest {
    @Test
    void allRegisteredNamesBuildOffline() {
        for (CommandFactory factory : CommandHandler.commandList) {
            var properties = factory.getClass().getAnnotation(CommandProperties.class);
            for (String name : properties.names()) {
                var command = CommandHandler.buildCommand(name, properties);
                assertEquals(name, command.getName());
                assertEquals(properties.description(), command.getDescription());
                assertEquals(
                        properties.optionType().length, command.getOptions().size(), name);
            }
        }
    }

    @Test
    void choicesAutocompleteAndBoundsStayOnTheirDeclaredOptions() {
        var buy = BuyCommand.class.getAnnotation(CommandProperties.class);
        var shopOptions = CommandHandler.buildCommand("buy", buy).getOptions();
        OptionData item = shopOptions.get(0);
        assertEquals("item", item.getName());
        assertTrue(item.isRequired());
        assertFalse(item.isAutoComplete());
        assertEquals("Junk", item.getChoices().get(0).getAsString());

        OptionData quantity = shopOptions.get(1);
        assertFalse(quantity.isRequired());
        assertTrue(quantity.isAutoComplete());
        assertEquals(1, quantity.getMinValue().doubleValue());
        assertEquals(250, quantity.getMaxValue().doubleValue());

        var reputation = BadReputationCommand.class.getAnnotation(CommandProperties.class);
        var moderationOptions =
                CommandHandler.buildCommand("badrep", reputation).getOptions();
        OptionData level = moderationOptions.get(1);
        assertNull(level.getMinValue());
        assertEquals(50, level.getMaxValue().doubleValue());
        OptionData duration = moderationOptions.get(2);
        assertEquals(1, duration.getMinValue().doubleValue());
        assertNull(duration.getMaxValue());
    }
}
