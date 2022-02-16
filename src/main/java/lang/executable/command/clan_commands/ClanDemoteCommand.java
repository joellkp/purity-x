package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clandemote",
        permissions = Permissions.USER,
        description = "Degradiere ein Mitglied von deinem Clan.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "Der User, der degradiert werden soll",
        optionRequired = true,
        embed = "Clan Degradierung"
)
public class ClanDemoteCommand extends ClanCommand {

    private long mentionedUserId;

    public ClanDemoteCommand() {}

    public ClanDemoteCommand(SlashCommandEvent event) {
        super(event);
        mentionedUserId = event.getOptionsByName("user").get(0).getAsUser().getIdLong();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanDemoteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId())
                && userInClan(mentionedUserId)
                && userHasRank(ClanRoles.SUPP, mentionedUserId);
    }

    @Override
    public boolean use() {
        ClanRoles role = ClanRoles.getRoleByValue(clan.getClanMemberMap().get(mentionedUserId).getValue() - 1);
        clan.getClanMemberMap().put(mentionedUserId, role);
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.CLAN_DEMOTE_SUCCESS, event.getGuild().retrieveMemberById(mentionedUserId).complete().getAsMention(), role.getGerman(), clan.getName()), false);
        return true;
    }
}
