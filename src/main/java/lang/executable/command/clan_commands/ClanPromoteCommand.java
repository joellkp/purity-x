package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Clan;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clanpromote",
        permissions = Executable.Permissions.USER,
        description = "Befördere ein Mitglied von deinem Clan.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "Der User, der befördert werden soll",
        optionRequired = true,
        embed = "Clan Beförderung")
public class ClanPromoteCommand extends ClanCommand {

    private Long mentionedUserId;

    public ClanPromoteCommand() {}

    public ClanPromoteCommand(SlashCommandInteractionEvent event) {
        super(event);
        mentionedUserId = event.getOptionsByName("user").get(0).getAsUser().getIdLong();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanPromoteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId())
                && userInClan(mentionedUserId)
                && userHasNotRank(Clan.ClanRoles.MOD, mentionedUserId);
    }

    @Override
    public boolean use() {
        Clan.ClanRoles role = Clan.ClanRoles.getRoleByValue(
                clan.getClanMemberMap().get(mentionedUserId).getValue() + 1);
        clan.getClanMemberMap().put(mentionedUserId, role);
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this,
                        Messages.CLAN_PROMOTE_SUCCESS,
                        event.getGuild()
                                .retrieveMemberById(mentionedUserId)
                                .complete()
                                .getAsMention(),
                        role.getGerman(),
                        clan.getName()),
                false);
        return true;
    }
}
