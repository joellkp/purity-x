package lang.executable.command.voice_commands;

import lang.Server;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.EnumSet;
import java.util.concurrent.TimeUnit;

@CommandProperties(
        names = {"voicekick"},
        permissions = Permissions.USER,
        description = "Hinweis 241",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User",
        optionRequired = true
)
public class VoiceKickCommand extends VoiceCommand {

    public VoiceKickCommand() {}

    public VoiceKickCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new VoiceKickCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(user.getVoiceChannelId() != 0) {

            try {
                VoiceChannel voiceChannel = event.getGuild().getVoiceChannelById(user.getVoiceChannelId());
                Member kickMember = event.getOptionsByName("user").get(0).getAsMember();

                if(voiceChannel.getMembers().contains(kickMember)) {
                    event.getGuild().kickVoiceMember(kickMember).queue();
                    voiceChannel.getManager().putMemberPermissionOverride(kickMember.getIdLong(), null, EnumSet.of(Permission.VOICE_CONNECT, Permission.VOICE_MOVE_OTHERS)).queueAfter(500, TimeUnit.MILLISECONDS);
                    event.reply("Hinweis 242").queue();
                } else {
                    event.reply("Hinweis 243").queue();
                }

            } catch (Exception ignored) {

                event.reply("Hinweis 240").queue();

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
