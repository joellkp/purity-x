package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import lang.clans.Clan;
import lang.clans.ClanJobs;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "clancommand",
        permissions = Permissions.USER,
        description = "",
        embed = "Clanitem Verwendung"
)
public class ClanCommand extends Command {

    protected Clan clan = null;

    public ClanCommand() {}

    public ClanCommand(SlashCommandEvent event) {
        super(event);

        if (event.getOptionsByName("clan").isEmpty()) {
            if((clan = server.getClanIdMap().getOrDefault(user.getUserId(), null)) == null && user.getClans().size() >= 1) {
                clan = user.getClans().get(0);
            }
        } else {
            String clanStr = event.getOption("clan").getAsString();
            clan = server.getClanMap().getOrDefault(clanStr, null);
            if(clan == null) {
                clan = server.getClanTagMap().getOrDefault(clanStr, null);
            }
        }
    }

    public Command newInstance(SlashCommandEvent event) {
        return new ClanCommand(event);
    }

    public boolean isEligible() { return true; }

    public boolean use() { return true; }

    public boolean clanExists() {
        if(clan != null) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_NOT_EXIST);
        return false;
    }

    public boolean userOwnsClan(Long userId) {
        if(clan != null && clan.getOwnerId() == userId) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_NOT_OWNED);
        return false;
    }

    public boolean userInClan(Long userId) {
        if(clan.getClanMemberMap().containsKey(userId)) {
            return true;
        }
        Member member = event.getGuild().retrieveMemberById(userId).complete();
        response = EmbedFactory.errorResponse(this, ErrorMessages.USER_NOT_IN_CLAN, member.getAsMention(), clan.getName());
        return false;
    }

    public boolean userHasRank(ClanRoles clanRole, long userId) {
        if(clan.getClanMemberMap().get(userId).getValue() >= clanRole.getValue()) {
            return true;
        }
        String u = user.getUserId() == userId ? "Du musst" : event.getGuild().retrieveMemberById(userId).complete().getAsMention() + " muss";
        response = EmbedFactory.errorResponse(this, ErrorMessages.USER_NOT_CLAN_RANK, u, clanRole.getGerman());
        return false;
    }

    public boolean userHasNotRank(ClanRoles clanRole, long userId) {
        if(clan.getClanMemberMap().get(userId).getValue() < clanRole.getValue()) {
            return true;
        }
        String u = user.getUserId() == userId ? "Du darfst nicht" : event.getGuild().retrieveMemberById(userId).complete().getAsMention() + " darf nicht";
        response = EmbedFactory.errorResponse(this, ErrorMessages.USER_CLAN_RANK, u, clanRole.getGerman());
        return false;
    }

    public boolean clanHasJob() {
        if(!clan.getCurrentClanJob().equals(ClanJobs.DEFAULT)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_NOT_WORKING, clan.getName());
        return false;
    }

    public boolean clanHasUserCount(int userCount) {
        if(clan.getClanMemberMap().size() >= userCount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_NOT_ENOUGH_USER, userCount, clan.getName());
        return false;
    }

    public boolean usedQuarterLicense() {
        if(clan.getUserLimit() > 5) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.QUARTERLICENSE_NOT_USED, clan.getName());
        return false;
    }

    public boolean usedQuarterExpansion() {
        if(clan.getUserLimit() > 10) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.QUARTEREXPANSION_NOT_USED, clan.getName());
        return false;
    }

    public Clan getClan() {
        return clan;
    }

    public void setClan(Clan clan) {
        this.clan = clan;
    }
}
