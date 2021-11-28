package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "cooldowns",
        permissions = Permissions.USER,
        description = "Lasse deine Cooldowns oder die eines anderen Users anzeigen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "(Optional) User, dessen Cooldowns angezeigt werden soll.",
        embed = "Cooldowns"
)
public class CooldownsShowCommand extends InfoCommand {

    public CooldownsShowCommand() {}

    public CooldownsShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new CooldownsShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.displayResponse(this, mentionedUserD, Messages.BALANCE_SHOW, mentionedUserD.getAsMention(), mentionedUser.getBalance()), false);
        return true;
    }
}
