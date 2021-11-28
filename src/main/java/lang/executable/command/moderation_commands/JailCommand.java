package lang.executable.command.moderation_commands;

import io.messenger.*;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "jail",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "grund" },
        optionDesc = { "User", "Grund" },
        optionRequired = { true, true },
        embed = "Jail"
)
public class JailCommand extends ModerationCommand {

    private User jailUser = null;
    private String reason = null;

    public JailCommand() {}

    public JailCommand(SlashCommandEvent event) {
        super(event);
        jailUser = event.getOptionsByName("user").get(0).getAsUser();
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
        if(event.getGuild().getMember(jailUser).getRoles().contains(jailRole)) {

            jailUser.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.JAIL_DM, event.getGuild().getName(), "entjailt", reason)).queue();
            });
            event.getGuild().removeRoleFromMember(jailUser.getIdLong(), jailRole).queue();
        } else {
            jl = "gejailt";
            jailUser.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.JAIL_DM, event.getGuild().getName(), "gejailt", reason)).queue();
            });
            event.getGuild().addRoleToMember(jailUser.getIdLong(), jailRole).queue();
        }
        Messenger.respond(event, EmbedFactory.teamEmbed(this, TeamMessages.JAIL, mentionedUserD.getAsMention(), event.getUser().getAsMention(), jl, reason), true);
        return true;
    }
}
