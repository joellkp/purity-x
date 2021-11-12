package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.clans.Clan;
import lang.clans.ClanJobs;
import lang.clans.ClanRoles;
import lang.executable.command.Command;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public abstract class ClanCommand extends Command {

    protected Clan clan = null;

    public ClanCommand() {}

    public ClanCommand(SlashCommandEvent event) {
        super(event);

        if (event.getOptionsByName("clan").isEmpty()) {
            if((clan = server.getClanIdMap().getOrDefault(user.getUserId(), null)) == null && user.getClans().size() >= 1) {
                clan = user.getClans().get(0);
            }
        } else {
            String clanStr = event.getOptionsByName("clan").get(0).getAsString();
            clan = server.getClanMap().getOrDefault(clanStr, null);
            if(clan == null) {
                clan = server.getClanTagMap().getOrDefault(clanStr, null);
            }
        }
    }

    public abstract boolean isEligible();

    public abstract boolean use();

    public abstract void reply();

    public boolean clanExists() {
        if(clan != null) {
            return true;
        }
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 168"))
                .queue();
        return false;
    }

    public boolean userOwnsClan(Long userId) {
        if(clan != null && clan.getOwnerId() == userId) {
            return true;
        }
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 169")).queue();
        return false;
    }

    public boolean userInClan(Long userId) {
        if(clan.getClanMemberMap().containsKey(userId)) {
            return true;
        }
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 170")).queue();
        return false;
    }

    public boolean userHasRank(ClanRoles clanRole, Long userId) {
        if(clan.getClanMemberMap().get(userId).equals(clanRole)) {
            return true;
        }
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 171")).queue();
        return false;
    }

    public boolean clanHasJob() {
        if(!clan.getCurrentClanJob().equals(ClanJobs.DEFAULT)) {
            return true;
        }
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 172")).queue();
        return false;
    }
}
