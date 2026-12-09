package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.EnumSet;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.PermissionOverride;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

@CommandProperties(
        names = "voicelock",
        permissions = Executable.Permissions.USER,
        description = "Öffne oder schließe deinen Voicechannel.",
        embed = "Sprachchannel Änderung")
public class VoiceLockCommand extends VoiceCommand {

    public VoiceLockCommand() {}

    public VoiceLockCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new VoiceLockCommand(event);
    }

    @Override
    public boolean isEligible() {
        return hasVoiceChannel();
    }

    @Override
    public boolean use() {
        boolean isLocked = false;
        for (PermissionOverride r : voiceChannel.getRolePermissionOverrides()) {
            if (r.getRole() == event.getGuild().getPublicRole()) {
                if (!(r.isRoleOverride() && r.getAllowed().contains(Permission.VOICE_CONNECT))) {
                    isLocked = true;
                }
                break;
            }
        }

        if (!isLocked) {
            voiceChannel
                    .getManager()
                    .putRolePermissionOverride(
                            event.getGuild().getPublicRole().getIdLong(), null, EnumSet.of(Permission.VOICE_CONNECT))
                    .queue();
            Messenger.respond(
                    event,
                    EmbedFactory.successResponse(
                            this, Messages.VOICE_LOCK_SUCCESS, voiceChannel.getAsMention(), "gelockt"),
                    true);
        } else {
            voiceChannel
                    .getManager()
                    .putRolePermissionOverride(
                            event.getGuild().getPublicRole().getIdLong(), EnumSet.of(Permission.VOICE_CONNECT), null)
                    .queue();
            Messenger.respond(
                    event,
                    EmbedFactory.successResponse(
                            this, Messages.VOICE_LOCK_SUCCESS, voiceChannel.getAsMention(), "entlockt"),
                    true);
        }
        return true;
    }
}
