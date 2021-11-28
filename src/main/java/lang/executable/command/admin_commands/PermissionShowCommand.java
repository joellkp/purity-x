package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.stream.Collectors;

@CommandProperties(
        names = "perms",
        permissions = { Permissions.ADMIN, Permissions.TESTER },
        description = "[ADMIN-Befehl]",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User",
        embed = "Permissions"
)
public class PermissionShowCommand extends AdminCommand {

    public PermissionShowCommand() {}

    public PermissionShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new PermissionShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        String permissions = mentionedUser.getPermissions().stream().map(Permissions::toString).collect(Collectors.joining("`, `"));
        Messenger.respond(event, EmbedFactory.teamEmbed(this, TeamMessages.PERMS, mentionedUserD.getAsMention(), permissions), true);
        return true;
    }
}
