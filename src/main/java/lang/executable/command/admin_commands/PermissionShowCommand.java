package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.stream.Collectors;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "perms",
        permissions = {Executable.Permissions.ADMIN, Executable.Permissions.TESTER},
        description = "[ADMIN-Befehl]",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User",
        embed = "Permissions")
public class PermissionShowCommand extends AdminCommand {

    public PermissionShowCommand() {}

    public PermissionShowCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new PermissionShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        String permissions = mentionedUser.getPermissions().stream()
                .map(Permissions::toString)
                .collect(Collectors.joining("`, `"));
        Messenger.respond(
                event,
                EmbedFactory.teamEmbed(this, Messages.Team.PERMS, mentionedUserD.getAsMention(), permissions),
                true);
        return true;
    }
}
