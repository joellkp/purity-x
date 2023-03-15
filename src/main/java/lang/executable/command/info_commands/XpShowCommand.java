package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "rank",
        permissions = Executable.Permissions.USER,
        description = "Lass dir das Ansehen und den Rang von dir oder eines Users anzeigen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "(Optional) Das Ansehen dieses Users anzeigen. Leer lassen, um dein Ansehen anzuzeigen.",
        embed = "Rang und Stufen Ansehen"
)
public class XpShowCommand extends InfoCommand {

    public XpShowCommand() {}

    public XpShowCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new XpShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.xpDisplay(this, mentionedUser, mentionedUserD), false);
        return true;
    }
}
