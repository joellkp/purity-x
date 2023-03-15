package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = { "inventar", "i" },
        permissions = Executable.Permissions.USER,
        description = "Lasse dein Inventar oder das eines anderen Users anzeigen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User",
        embed = "Inventar"
)
public class InventoryShowCommand extends InfoCommand {

    public InventoryShowCommand() {}

    public InventoryShowCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new InventoryShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.inventoryShow(this, mentionedUser, mentionedUserD), false);
        return true;

    }
}
