package lang.executable.command.info_commands;

import io.messenger.EmbedFactoryOld;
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
        optionDesc = "(Optional) User, dessen Kontostand angezeigt werden soll."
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
        return true;
    }

    @Override
    public boolean use() {

        event.replyEmbeds(EmbedFactoryOld.embedDisplayUserBalance(mentionedUserD.getName(), mentionedUser, mentionedUserD.getAsMention()))
                .queue();

        return true;
    }
}
