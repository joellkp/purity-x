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
        permissions = {Executable.Permissions.ADMIN},
        description = "[ADMIN-Befehl]",
        optionType = {OptionType.USER, OptionType.STRING},
        optionName = {"user", "permission"},
        optionDesc = {"User", "Permission"},
        optionRequired = {true, true},
        embed = "Permit")
public class PermissionGiveCommand extends AdminCommand {

    private Permissions permission = null;

    public PermissionGiveCommand() {}

    public PermissionGiveCommand(SlashCommandInteractionEvent event) {
        super(event);
        String name = event.getOptionsByName("permission").get(0).getAsString();
        try {
            permission = Permissions.valueOf(name.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException unknownPermission) {
            permission = null;
        }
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
        var change = server.toggleStaffPermission(event.getGuild().getOwnerIdLong(), user, mentionedUser, permission);
        if (change == Server.PermissionChange.DENIED) {
            Messenger.respond(event, EmbedFactory.errorResponse(this, Messages.Errors.INSUFFICIENT_PERMISSIONS), true);
            return false;
        }
        String action = change == Server.PermissionChange.GRANTED ? "gegeben" : "entfernt";
        response = EmbedFactory.teamEmbed(
                this, Messages.Team.PERM, mentionedUserD.getAsMention(), permission.toString(), action);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
