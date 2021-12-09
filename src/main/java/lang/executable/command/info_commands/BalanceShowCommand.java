package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "balance",
        permissions = Permissions.USER,
        description = "Lasse deinen Kontostand oder den eines anderen Users anzeigen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "(Optional) User, dessen Kontostand angezeigt werden soll.",
        embed = "Kontostand"
)
public class BalanceShowCommand extends InfoCommand {

    public BalanceShowCommand() {}

    public BalanceShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new BalanceShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.displayResponse(this, mentionedUserD, Messages.BALANCE_SHOW, EmbedFactory.CURRENCY_EMOTE, mentionedUserD.getAsMention(), mentionedUser.getBalance()), false);
        return true;
    }
}
