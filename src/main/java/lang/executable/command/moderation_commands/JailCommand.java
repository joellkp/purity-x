package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "jail",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR, Permissions.TEAM },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "grund" },
        optionDesc = { "User", "Grund" },
        optionRequired = { true, true },
        embed = "Jail"
)
public class JailCommand extends ModerationCommand {

    private User jailUserD = null;
    private lang.User jailUser = null;
    private String reason = null;

    public JailCommand() {}

    public JailCommand(SlashCommandEvent event) {
        super(event);
        jailUserD = event.getOptionsByName("user").get(0).getAsUser();
        jailUser = server.getUsers().get(jailUserD.getIdLong());
        reason = event.getOptionsByName("grund").get(0).getAsString();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new JailCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Role jailRole = event.getGuild().getRoleById(server.getJailRoleId());
        String jl = "entjailt";
        if(event.getGuild().getMember(jailUserD).getRoles().contains(jailRole)) {
            if(!jailUser.getPermissions().contains(Permissions.USER)) {
                jailUser.addPermission(Permissions.USER);
            }
            jailUser.setJailed(false);
            jailUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.JAIL_DM, event.getGuild().getName(), "entjailt", reason)).queue();
            });
            event.getGuild().removeRoleFromMember(jailUserD.getIdLong(), jailRole).queue();
        } else {
            jl = "gejailt";
            jailUser.setJailed(true);
            jailUser.removePermission(Permissions.USER);
            jailUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.JAIL_DM, event.getGuild().getName(), "gejailt", reason)).queue();
            });
            event.getGuild().addRoleToMember(jailUserD.getIdLong(), jailRole).queue();
        }
        response = EmbedFactory.teamEmbed(this, TeamMessages.JAIL, mentionedUserD.getAsMention(), event.getUser().getAsMention(), jl, reason);
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
