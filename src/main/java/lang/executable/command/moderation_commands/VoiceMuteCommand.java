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
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.Duration;
import java.time.OffsetDateTime;

@CommandProperties(
        names = "vcmute",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR, Permissions.TEAM },
        description = "[MOD-Befehl]",
        optionType = { OptionType.USER, OptionType.INTEGER },
        optionName = { "user", "dauer" },
        optionDesc = { "User", "Dauer (in Min)" },
        optionRequired = { true, false },
        embed = "Voice Mute"
)
public class VoiceMuteCommand extends ModerationCommand {

    private User muteUser = null;
    private Duration duration = null;

    public VoiceMuteCommand() {}

    public VoiceMuteCommand(SlashCommandEvent event) {
        super(event);
        muteUser = event.getOptionsByName("user").get(0).getAsUser();
        duration = event.getOptionsByName("dauer").isEmpty() ? CooldownType.VC_MUTE.getDuration() : Duration.ofMinutes(event.getOptionsByName("dauer").get(0).getAsLong());
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new VoiceMuteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(mentionedUser.getCooldowns().containsKey(CooldownType.VC_MUTE)) {
            if(event.getGuild().retrieveMemberById(mentionedUserD.getIdLong()).complete().getVoiceState().inVoiceChannel()) {
                event.getGuild().retrieveMemberById(mentionedUserD.getIdLong()).complete().mute(false).complete();
            }
            mentionedUser.getCooldowns().remove(CooldownType.VC_MUTE);
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.VC_UNMUTE_DM, event.getGuild().getName())).queue();
            });

            response = EmbedFactory.teamEmbed(this, TeamMessages.VC_UNMUTE, mentionedUserD.getAsMention(), event.getUser().getAsMention());
        } else {
            OffsetDateTime expire = OffsetDateTime.now().plus(duration);
            if(event.getGuild().retrieveMemberById(mentionedUserD.getIdLong()).complete().getVoiceState().inVoiceChannel()) {
                event.getGuild().retrieveMemberById(mentionedUserD.getIdLong()).complete().mute(true).complete();
            }
            mentionedUser.getCooldowns().put(CooldownType.VC_MUTE, new Cooldown(CooldownType.VC_MUTE, duration));
            mentionedUserD.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(EmbedFactory.privateMessage(this, Messages.VC_MUTE_DM, event.getGuild().getName(), expire.toEpochSecond())).queue();
            });

            response = EmbedFactory.teamEmbed(this, TeamMessages.VC_MUTE, mentionedUserD.getAsMention(), event.getUser().getAsMention(), expire.toEpochSecond());
        }
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}