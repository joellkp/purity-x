package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.clans.Clan;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@CommandProperties(
        names = "voiceremove",
        permissions = Permissions.USER,
        description = "Stell ein, wer deinen Voicechannel nicht betreten darf.",
        optionType = { OptionType.USER, OptionType.USER, OptionType.USER, OptionType.USER, OptionType.USER, OptionType.STRING },
        optionName = { "user1", "user2", "user3", "user4", "user5", "clan" },
        optionDesc = { "User", "User", "User", "User", "User", "Clan" },
        optionRequired = { false, false, false, false, false, false },
        embed = "Sprachchannel Zugriff Änderung"
)
public class VoiceDenyCommand extends VoiceCommand {

    private List<Member> users = new ArrayList<>();
    private Clan clan = null;

    public VoiceDenyCommand() {}

    public VoiceDenyCommand(SlashCommandEvent event) {
        super(event);
        for(int i = 1; i < 6; i++) {
            if(!event.getOptionsByName("user" + i).isEmpty()) {
                users.add(event.getOptionsByName("user" + i).get(0).getAsMember());
            }
        }
        if(!event.getOptionsByName("clan").isEmpty()) {
            String clanString = event.getOptionsByName("clan").get(0).getAsString();
            clan = server.getClanMap().getOrDefault(clanString, null);
            if(clan == null) {
                clan = server.getClanTagMap().getOrDefault(clanString, null);
            }
        }
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new VoiceDenyCommand(event);
    }

    @Override
    public boolean isEligible() {
        return hasVoiceChannel()
                && clanExists(clan)
                && userIsNotSelf(users)
                && userIsNotTeam(users);
    }

    @Override
    public boolean use() {
        if(clan != null) {
            for(Long userId : clan.getClanMemberMap().keySet()) {
                if(user.getUserId() != userId) {
                    users.add(event.getGuild().retrieveMemberById(userId).complete());
                }
            }
        }
        for(Member member : users) {
            voiceChannel.getManager().putMemberPermissionOverride(member.getIdLong(), null, EnumSet.of(Permission.VOICE_CONNECT, Permission.VOICE_MOVE_OTHERS)).queueAfter(500, TimeUnit.MILLISECONDS);
        }
        String userString = users.stream().map(Member::getAsMention).collect(Collectors.joining(", "));
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.VOICE_DENY_SUCCESS, userString, voiceChannel.getAsMention()), true);
        return true;
    }
}
