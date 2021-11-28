package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

import java.util.EnumSet;

@CommandProperties(
        names = "voicelock",
        permissions = Permissions.USER,
        description = "Öffne oder schließe deinen Voicechannel.",
        embed = "Sprachchannel Änderung"
)
public class VoiceLockCommand extends VoiceCommand {

    public VoiceLockCommand() {}

    public VoiceLockCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new VoiceLockCommand(event);
    }

    @Override
    public boolean isEligible() {
        return hasVoiceChannel();
    }

    @Override
    public boolean use() {
        if(voiceChannel.getRolePermissionOverrides().isEmpty() || voiceChannel.getRolePermissionOverrides().get(0).getAllowed().contains(EnumSet.of(Permission.VOICE_CONNECT))) {
            voiceChannel.getManager().putRolePermissionOverride(event.getGuild().getPublicRole().getIdLong(), null, EnumSet.of(Permission.VOICE_CONNECT)).queue();
            Messenger.respond(event, EmbedFactory.successResponse(this, Messages.VOICE_LOCK_SUCCESS, voiceChannel.getAsMention(), "gelockt"), true);
        } else {
            voiceChannel.getManager().putRolePermissionOverride(event.getGuild().getPublicRole().getIdLong(), EnumSet.of(Permission.VOICE_CONNECT), null).queue();
            Messenger.respond(event, EmbedFactory.successResponse(this, Messages.VOICE_LOCK_SUCCESS, voiceChannel.getAsMention(), "entlockt"), true);
        }
        return true;
    }
}
