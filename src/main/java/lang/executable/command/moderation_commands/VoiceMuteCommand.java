package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import java.time.OffsetDateTime;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "vcmute",
        permissions = {Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR, Executable.Permissions.TEAM},
        description = "[MOD-Befehl]",
        optionType = {OptionType.USER, OptionType.INTEGER},
        optionName = {"user", "dauer"},
        optionDesc = {"User", "Dauer (in Min)"},
        optionRequired = {true, false},
        optionRange = {"", ""},
        embed = "Voice Mute")
public class VoiceMuteCommand extends ModerationCommand {

    private User muteUser = null;
    private Duration duration = null;

    public VoiceMuteCommand() {}

    public VoiceMuteCommand(SlashCommandInteractionEvent event) {
        super(event);
        muteUser = event.getOptionsByName("user").get(0).getAsUser();
        duration = event.getOptionsByName("dauer").isEmpty()
                ? Cooldown.Type.VC_MUTE.getDuration()
                : Duration.ofMinutes(event.getOptionsByName("dauer").get(0).getAsInt());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new VoiceMuteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if (mentionedUser.getCooldowns().containsKey(Cooldown.Type.VC_MUTE)) {
            if (event.getGuild()
                    .retrieveMemberById(mentionedUserD.getIdLong())
                    .complete()
                    .getVoiceState()
                    .inAudioChannel()) {
                event.getGuild()
                        .retrieveMemberById(mentionedUserD.getIdLong())
                        .complete()
                        .mute(false)
                        .complete();
            }
            mentionedUser.getCooldowns().remove(Cooldown.Type.VC_MUTE);
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                this, Messages.VC_UNMUTE_DM, event.getGuild().getName()))
                        .queue();
            });

            response = EmbedFactory.teamEmbed(
                    this,
                    Messages.Team.VC_UNMUTE,
                    mentionedUserD.getAsMention(),
                    event.getUser().getAsMention());
        } else {
            OffsetDateTime expire = OffsetDateTime.now().plus(duration);
            if (event.getGuild()
                    .retrieveMemberById(mentionedUserD.getIdLong())
                    .complete()
                    .getVoiceState()
                    .inAudioChannel()) {
                event.getGuild()
                        .retrieveMemberById(mentionedUserD.getIdLong())
                        .complete()
                        .mute(true)
                        .complete();
            }
            mentionedUser.getCooldowns().put(Cooldown.Type.VC_MUTE, new Cooldown(Cooldown.Type.VC_MUTE, duration));
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(
                                this, Messages.VC_MUTE_DM, event.getGuild().getName(), expire.toEpochSecond()))
                        .queue();
            });

            response = EmbedFactory.teamEmbed(
                    this,
                    Messages.Team.VC_MUTE,
                    mentionedUserD.getAsMention(),
                    event.getUser().getAsMention(),
                    expire.toEpochSecond());
        }
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
