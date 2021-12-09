package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.Duration;
import java.time.OffsetDateTime;

@CommandProperties(
        names = "mute",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR, Permissions.TEAM },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.INTEGER },
        optionName = { "user", "dauer" },
        optionDesc = { "User", "Dauer (in Min)" },
        optionRequired = { true, false },
        embed = "Mute"
)
public class MuteCommand extends ModerationCommand {

    private User muteUser = null;
    private Duration duration = null;

    public MuteCommand() {}

    public MuteCommand(SlashCommandEvent event) {
        super(event);
        muteUser = event.getOptionsByName("user").get(0).getAsUser();
        duration = event.getOptionsByName("dauer").isEmpty() ? CooldownType.MUTE.getDuration() : Duration.ofMinutes(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new MuteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Role muteRole = event.getGuild().getRoleById(server.getMuteRoleId());

        if(mentionedUser.getCooldowns().containsKey(CooldownType.MUTE)) {
            event.getGuild().removeRoleFromMember(muteUser.getIdLong(), muteRole).complete();
            mentionedUser.getCooldowns().remove(CooldownType.MUTE);
            if(!mentionedUser.getPermissions().contains(Permissions.USER)) {
                mentionedUser.addPermission(Permissions.USER);
            }
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.UNMUTE_DM, event.getGuild().getName())).queue();
            });
            response = EmbedFactory.teamEmbed(this, TeamMessages.UNMUTE, mentionedUserD.getAsMention(), event.getUser().getAsMention());
            Messenger.respond(event, response, true);
        } else {
            OffsetDateTime expire = OffsetDateTime.now().plus(duration);
            event.getGuild().addRoleToMember(muteUser.getIdLong(), muteRole).complete();
            mentionedUser.getCooldowns().put(CooldownType.MUTE, new Cooldown(CooldownType.MUTE, duration));
            mentionedUser.removePermission(Permissions.USER);
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.MUTE_DM, event.getGuild().getName(), expire.toEpochSecond())).queue();
            });
            response = EmbedFactory.teamEmbed(this, TeamMessages.MUTE, mentionedUserD.getAsMention(), event.getUser().getAsMention(), expire.toEpochSecond());
            Messenger.respond(event, response, true);
        }
        Messenger.log(server, response);
        return true;
    }
}
