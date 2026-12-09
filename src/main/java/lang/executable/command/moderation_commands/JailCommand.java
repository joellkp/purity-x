package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "jail",
        permissions = {
            Executable.Permissions.ADMIN,
            Executable.Permissions.MODERATOR,
            Executable.Permissions.CHATSUPPORTER
        },
        description = "[MOD-Befehl]",
        optionType = {OptionType.USER, OptionType.STRING},
        optionName = {"user", "grund"},
        optionDesc = {"User", "Grund"},
        optionRequired = {true, true},
        embed = "Jail")
public class JailCommand extends ModerationCommand {

    private User jailUserD = null;
    private lang.User jailUser = null;
    private String reason = null;

    public JailCommand() {}

    public JailCommand(SlashCommandInteractionEvent event) {
        super(event);
        jailUserD = event.getOptionsByName("user").get(0).getAsUser();
        jailUser = server.getUsers().get(jailUserD.getIdLong());
        reason = event.getOptionsByName("grund").get(0).getAsString();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new JailCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Role jailRole = event.getGuild().getRoleById(server.getId(Server.IdKeys.JAIL_ROLE));
        String jl = "entjailt";
        if (event.getGuild().getMember(jailUserD).getRoles().contains(jailRole)) {
            if (!jailUser.getPermissions().contains(Permissions.USER)) {
                jailUser.addPermission(Permissions.USER);
            }
            jailUser.setJailed(false);
            jailUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                this, Messages.JAIL_DM, event.getGuild().getName(), "entjailt", reason))
                        .queue();
            });
            event.getGuild().removeRoleFromMember(jailUserD, jailRole).queue();
        } else {
            jl = "gejailt";
            jailUser.setJailed(true);
            jailUser.removePermission(Permissions.USER);
            jailUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                this, Messages.JAIL_DM, event.getGuild().getName(), "gejailt", reason))
                        .queue();
            });
            event.getGuild().addRoleToMember(jailUserD, jailRole).queue();
        }
        response = EmbedFactory.teamEmbed(
                this,
                Messages.Team.JAIL,
                mentionedUserD.getAsMention(),
                event.getUser().getAsMention(),
                jl,
                reason);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
