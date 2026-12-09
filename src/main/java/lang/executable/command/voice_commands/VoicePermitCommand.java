package lang.executable.command.voice_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;
import lang.Clan;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.managers.channel.concrete.VoiceChannelManager;

@CommandProperties(
        names = "voiceadd",
        permissions = Executable.Permissions.USER,
        description = "Stell ein, wer in deinen Voicechannel darf.",
        optionType = {
            OptionType.USER,
            OptionType.USER,
            OptionType.USER,
            OptionType.USER,
            OptionType.USER,
            OptionType.STRING
        },
        optionName = {"user1", "user2", "user3", "user4", "user5", "clan"},
        optionDesc = {"User", "User", "User", "User", "User", "Clan"},
        optionRequired = {false, false, false, false, false, false},
        embed = "Sprachchannel Zugriff Änderung")
public class VoicePermitCommand extends VoiceCommand {

    private final List<Member> users = new ArrayList<>();
    private Clan clan = null;

    public VoicePermitCommand() {}

    public VoicePermitCommand(SlashCommandInteractionEvent event) {
        super(event);
        for (int i = 1; i < 6; i++) {
            if (!event.getOptionsByName("user" + i).isEmpty()) {
                users.add(event.getOption("user" + i).getAsMember());
            }
        }
        if (!event.getOptionsByName("clan").isEmpty()) {
            String clanString = event.getOption("clan").getAsString();
            clan = server.getClans().getOrDefault(clanString, null);
            if (clan == null) {
                clan = server.getClanTagMap().getOrDefault(clanString, null);
            }
        }
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new VoicePermitCommand(event);
    }

    @Override
    public boolean isEligible() {
        return hasVoiceChannel() && clanExists(clan) && userIsNotSelf(users);
    }

    @Override
    public boolean use() {
        if (clan != null) {
            List<Long> memberIdList = event.getGuild().getMembers().stream()
                    .map(Member::getIdLong)
                    .collect(Collectors.toList());
            for (long userId : clan.getClanMemberMap().keySet()) {
                if (user.getUserId() != userId && memberIdList.contains(userId)) {
                    users.add(event.getGuild().retrieveMemberById(userId).complete());
                }
            }
        }
        String userString = users.stream().map(Member::getAsMention).collect(Collectors.joining(", "));
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this, Messages.VOICE_PERMIT_SUCCESS, userString, voiceChannel.getAsMention()),
                true);

        VoiceChannelManager manager = voiceChannel.getManager();
        for (Member member : users) {
            manager.putMemberPermissionOverride(member.getIdLong(), EnumSet.of(Permission.VOICE_CONNECT), null);
        }
        manager.queue();
        return true;
    }
}
