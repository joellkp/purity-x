package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "permit",
        permissions = { Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "permission" },
        optionDesc = { "User", "Permission" },
        optionRequired = { true, true },
        embed = "Permit"
)
public class PermissionGiveCommand extends AdminCommand {

    private String permission = null;

    public PermissionGiveCommand() {}

    public PermissionGiveCommand(SlashCommandEvent event) {
        super(event);

    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new PermissionGiveCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        String g = "gegeben";
        Permissions permission = Permissions.valueOf(event.getOptionsByName("permission").get(0).getAsString().toUpperCase());
        if(mentionedUser.getPermissions().contains(permission)) {
            mentionedUser.removePermission(permission);
            if(permission.equals(Permissions.TEAM)) {
                server.getTeamMemberIds().remove(mentionedUser.getUserId());
            }
            g = "entfernt";
        } else {
            mentionedUser.addPermission(permission);
            if(permission.equals(Permissions.TEAM) && !server.getTeamMemberIds().contains(mentionedUser.getUserId())) {
                server.getTeamMemberIds().add(mentionedUser.getUserId());
            }
        }
        response = EmbedFactory.teamEmbed(this, TeamMessages.PERM, mentionedUserD.getAsMention(), permission.toString(), g);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
