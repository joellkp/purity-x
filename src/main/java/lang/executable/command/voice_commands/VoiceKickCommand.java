package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.EnumSet;
import java.util.concurrent.TimeUnit;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "voicekick",
        permissions = Executable.Permissions.USER,
        description = "Kicke jemanden aus deinem Voicechannel und sperre seinen Zugriff, zu joinen.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "Der User, der aus deinem Voicechannel gekickt werden soll",
        optionRequired = true,
        embed = "Sprachchannel Kick")
public class VoiceKickCommand extends VoiceCommand {

    private Member kickMember = null;

    public VoiceKickCommand() {}

    public VoiceKickCommand(SlashCommandInteractionEvent event) {
        super(event);
        kickMember = event.getOptionsByName("user").get(0).getAsMember();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new VoiceKickCommand(event);
    }

    @Override
    public boolean isEligible() {
        return hasVoiceChannel()
                && userIsNotSelf(kickMember.getIdLong())
                && userInVoiceChannel(kickMember)
                && userIsNotTeam(kickMember);
    }

    @Override
    public boolean use() {
        event.getGuild().kickVoiceMember(kickMember).queue();
        voiceChannel
                .getManager()
                .putMemberPermissionOverride(
                        kickMember.getIdLong(),
                        null,
                        EnumSet.of(Permission.VOICE_CONNECT, Permission.VOICE_MOVE_OTHERS))
                .queueAfter(500, TimeUnit.MILLISECONDS);
        Messenger.respond(
                event,
                EmbedFactory.successResponse(this, Messages.VOICE_KICK_SUCCESS, kickMember.getAsMention()),
                true);
        return true;
    }
}
