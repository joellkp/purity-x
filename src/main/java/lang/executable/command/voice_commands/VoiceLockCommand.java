package lang.executable.command.voice_commands;

import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

import java.util.EnumSet;

@CommandProperties(
        names = {"voicelock"},
        permissions = Permissions.USER,
        description = "Hinweis 244"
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
        return true;
    }

    @Override
    public boolean use() {

        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        if(user.getVoiceChannelId() != 0) {

            try {
                VoiceChannel voiceChannel = event.getGuild().getVoiceChannelById(user.getVoiceChannelId());

                if(voiceChannel.getRolePermissionOverrides().isEmpty() || voiceChannel.getRolePermissionOverrides().get(0).getAllowed().contains(EnumSet.of(Permission.VOICE_CONNECT))) {
                    voiceChannel.getManager().putRolePermissionOverride(event.getGuild().getPublicRole().getIdLong(), null, EnumSet.of(Permission.VOICE_CONNECT)).queue();
                    event.reply("Hinweis 245").queue();
                } else {
                    voiceChannel.getManager().putRolePermissionOverride(event.getGuild().getPublicRole().getIdLong(), EnumSet.of(Permission.VOICE_CONNECT), null).queue();
                    event.reply("Hinweis 246").queue();
                }

            } catch (Exception e) {

                System.err.println(e.getStackTrace().toString());
                event.reply("Fehler").queue();

            }
        } else {
            event.reply("Hinweis 240").queue();
        }
        return true;
    }

    @Override
    public void reply() {

    }
}
