package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "profil",
        permissions = Executable.Permissions.USER,
        description = "Lass dir das Profil und Informationen von dir oder eines Users anzeigen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc =
                "(Optional) Die Informationen dieses Users anzeigen. Leer lassen, um deine Informationen anzuzeigen.",
        embed = "Profil und Informationen")
public class UserInfoCommand extends InfoCommand {

    public UserInfoCommand() {}

    public UserInfoCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new UserInfoCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.userInfo(this, mentionedUser, mentionedUserD), false);
        return true;
    }
}
