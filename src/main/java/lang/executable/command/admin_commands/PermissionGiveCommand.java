package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "permit",
        permissions = { Executable.Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "permission" },
        optionDesc = { "User", "Permission" },
        optionRequired = { true, true },
        embed = "Permit"
)
public class PermissionGiveCommand extends AdminCommand {

    private Permissions permission = null;

    public PermissionGiveCommand() {}

    public PermissionGiveCommand(SlashCommandInteractionEvent event) {
        super(event);
        permission = Permissions.valueOf(event.getOptionsByName("permission").get(0).getAsString().toUpperCase());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new PermissionGiveCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        String g = "gegeben";
        if(mentionedUser.getPermissions().contains(permission)) {
            mentionedUser.removePermission(permission);
            if(permission.equals(Permissions.TEAM)) {
                server.getIds(Server.IdKeys.TEAM_MEMBER).remove(mentionedUser.getUserId());
            }
            g = "entfernt";
        } else {
            mentionedUser.addPermission(permission);
            if(permission.equals(Permissions.TEAM) && !server.getIds(Server.IdKeys.TEAM_MEMBER).contains(mentionedUser.getUserId())) {
                server.getIds(Server.IdKeys.TEAM_MEMBER).add(mentionedUser.getUserId());
            }
        }
        response = EmbedFactory.teamEmbed(this, Messages.Team.PERM, mentionedUserD.getAsMention(), permission.toString(), g);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
