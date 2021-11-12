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
        names = {"voiceadd"},
        permissions = Permissions.USER,
        description = "Hinweis 247",
        optionType = { OptionType.USER, OptionType.USER, OptionType.USER, OptionType.USER, OptionType.USER, OptionType.STRING },
        optionName = { "user1", "user2", "user3", "user4", "user5", "clan" },
        optionDesc = { "User", "User", "User", "User", "User", "Clan" },
        optionRequired = { false, false, false, false, false, false }
)
public class VoicePermitCommand extends VoiceCommand {

    public VoicePermitCommand() {}

    public VoicePermitCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new VoicePermitCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(user.getVoiceChannelId() != 0) {

            List<Member> addList = new ArrayList<>();

            try {
                VoiceChannel voiceChannel = event.getGuild().getVoiceChannelById(user.getVoiceChannelId());

                for(int i = 1; i < 6; i++) {
                    if(!event.getOptionsByName("user" + i).isEmpty()) {
                        Member member = event.getOptionsByName("user" + i).get(0).getAsMember();

                        addList.add(member);
                        voiceChannel.getManager().putMemberPermissionOverride(member.getIdLong(), EnumSet.of(Permission.VOICE_CONNECT, Permission.VOICE_MOVE_OTHERS), null).queueAfter(500, TimeUnit.MILLISECONDS);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                event.reply("Hinweis 162" + addList.stream().map(Member::getEffectiveName).collect(Collectors.joining(", ")) + "Hinweis 248").queue();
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
