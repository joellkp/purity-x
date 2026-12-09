package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import java.time.OffsetDateTime;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "mute",
        permissions = {
            Executable.Permissions.ADMIN,
            Executable.Permissions.MODERATOR,
            Executable.Permissions.CHATSUPPORTER
        },
        description = "[MOD-Befehl]",
        optionType = {OptionType.USER, OptionType.INTEGER},
        optionName = {"user", "dauer"},
        optionDesc = {"User", "Dauer (in Min)"},
        optionRequired = {true, false},
        optionRange = {"", ""},
        embed = "Mute")
public class MuteCommand extends ModerationCommand {

    private User muteUser = null;
    private Duration duration = null;

    public MuteCommand() {}

    public MuteCommand(SlashCommandInteractionEvent event) {
        super(event);
        muteUser = event.getOptionsByName("user").get(0).getAsUser();
        duration = event.getOptionsByName("dauer").isEmpty()
                ? Cooldown.Type.MUTE.getDuration()
                : Duration.ofMinutes(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new MuteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Role muteRole = event.getGuild().getRoleById(server.getId(Server.IdKeys.MUTE_ROLE));

        if (mentionedUser.getCooldowns().containsKey(Cooldown.Type.MUTE)) {
            event.getGuild().removeRoleFromMember(muteUser, muteRole).complete();
            mentionedUser.getCooldowns().remove(Cooldown.Type.MUTE);
            if (!mentionedUser.getPermissions().contains(Permissions.USER)) {
                mentionedUser.addPermission(Permissions.USER);
            }
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                this, Messages.UNMUTE_DM, event.getGuild().getName()))
                        .queue();
            });
            response = EmbedFactory.teamEmbed(
                    this,
                    Messages.Team.UNMUTE,
                    mentionedUserD.getAsMention(),
                    event.getUser().getAsMention());
        } else {
            OffsetDateTime expire = OffsetDateTime.now().plus(duration);
            event.getGuild().addRoleToMember(muteUser, muteRole).complete();
            mentionedUser.getCooldowns().put(Cooldown.Type.MUTE, new Cooldown(Cooldown.Type.MUTE, duration));
            mentionedUser.removePermission(Permissions.USER);
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                this, Messages.MUTE_DM, event.getGuild().getName(), expire.toEpochSecond()))
                        .queue();
            });
            response = EmbedFactory.teamEmbed(
                    this,
                    Messages.Team.MUTE,
                    mentionedUserD.getAsMention(),
                    event.getUser().getAsMention(),
                    expire.toEpochSecond());
        }
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
