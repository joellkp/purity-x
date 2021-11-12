package lang.executable.command.voice_commands;

import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.VoiceChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@CommandProperties(
        names = {"voiceremove"},
        permissions = Permissions.USER,
        description = "Hinweis 238",
        optionType = { OptionType.USER, OptionType.USER, OptionType.USER, OptionType.USER, OptionType.USER, OptionType.STRING },
        optionName = { "user1", "user2", "user3", "user4", "user5", "clan" },
        optionDesc = { "User", "User", "User", "User", "User", "Clan" },
        optionRequired = { false, false, false, false, false, false }
)
public class VoiceDenyCommand extends VoiceCommand {

    public VoiceDenyCommand() {}

    public VoiceDenyCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new VoiceDenyCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(user.getVoiceChannelId() != 0) {

            List<Member> removeList = new ArrayList<>();

            try {
                VoiceChannel voiceChannel = event.getGuild().getVoiceChannelById(user.getVoiceChannelId());

                for(int i = 1; i < 6; i++) {
                    if(!event.getOptionsByName("user" + i).isEmpty()) {
                        Member member = event.getOptionsByName("user" + i).get(0).getAsMember();
                        voiceChannel.getManager().putMemberPermissionOverride(member.getIdLong(), null, EnumSet.of(Permission.VOICE_CONNECT, Permission.VOICE_MOVE_OTHERS)).queueAfter(500, TimeUnit.MILLISECONDS);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                event.reply("Hinweis 162" + removeList.stream().map(Member::getEffectiveName).collect(Collectors.joining(", ")) + "Hinweis 239").queue();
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
