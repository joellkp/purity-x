package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import lang.Clan;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.AutoCompleteQuery;
import net.dv8tion.jda.api.interactions.commands.Command.Choice;

@CommandProperties(
        names = "clancommand",
        permissions = Executable.Permissions.USER,
        description = "",
        embed = "Clanitem Verwendung")
public class ClanCommand extends Command implements Command.AutoComplete {

    protected Clan clan = null;

    public ClanCommand() {}

    public ClanCommand(SlashCommandInteractionEvent event) {
        super(event);

        if (event.getOptionsByName("clan").isEmpty()) {
            if ((clan = server.getClanIdMap().getOrDefault(user.getUserId(), null)) == null
                    && user.getClans().size() >= 1) {
                clan = user.getClans().get(0);
            }
        } else {
            String clanStr = event.getOption("clan").getAsString();
            clan = server.getClans().getOrDefault(clanStr, null);
            if (clan == null) {
                clan = server.getClanTagMap().getOrDefault(clanStr, null);
            }
        }
    }

    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanCommand(event);
    }

    public boolean isEligible() {
        return true;
    }

    public boolean use() {
        return true;
    }

    @Override
    public void autocomplete(CommandAutoCompleteInteractionEvent event, User user, Server server) {
        AutoCompleteQuery query = event.getFocusedOption();

        if (query.getName().equals("clan")) {
            Set<String> clanNames = server.getClans().keySet();
            Set<String> choices = new HashSet<>();
            if (user.getClans().size() >= 1) {
                Set<String> usersClans =
                        user.getClans().stream().map(Clan::getName).collect(Collectors.toSet());
                if (query.getValue().isBlank() || query.getValue().isEmpty()) {
                    choices.addAll(usersClans);
                } else {
                    for (String clanName : usersClans) {
                        if (clanName.toLowerCase(Locale.ROOT)
                                .startsWith(query.getValue().toLowerCase(Locale.ROOT))) {
                            choices.add(clanName);
                        }
                    }
                }
            }
            for (String clanName : clanNames) {
                if (clanName.toLowerCase(Locale.ROOT)
                        .startsWith(query.getValue().toLowerCase(Locale.ROOT))) {
                    choices.add(clanName);
                }
                if (choices.size() >= 25) {
                    break;
                }
            }

            event.replyChoices(choices.stream().map(x -> new Choice(x, x)).collect(Collectors.toList()))
                    .queue();
        }
    }

    public boolean clanExists() {
        if (clan != null) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_NOT_EXIST);
        return false;
    }

    public boolean userOwnsClan(Long userId) {
        if (clan != null && clan.getOwnerId() == userId) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_NOT_OWNED);
        return false;
    }

    public boolean userInClan(Long userId) {
        if (clan.getClanMemberMap().containsKey(userId)) {
            return true;
        }
        Member member = event.getGuild().retrieveMemberById(userId).complete();
        response = EmbedFactory.errorResponse(
                this, Messages.Errors.USER_NOT_IN_CLAN, member.getAsMention(), clan.getName());
        return false;
    }

    public boolean userHasRank(Clan.ClanRoles clanRole, long userId) {
        if (clan.getClanMemberMap().get(userId).getValue() >= clanRole.getValue()) {
            return true;
        }
        String u = user.getUserId() == userId
                ? "Du musst"
                : event.getGuild().retrieveMemberById(userId).complete().getAsMention() + " muss";
        response = EmbedFactory.errorResponse(this, Messages.Errors.USER_NOT_CLAN_RANK, u, clanRole.getGerman());
        return false;
    }

    public boolean userHasNotRank(Clan.ClanRoles clanRole, long userId) {
        if (clan.getClanMemberMap().get(userId).getValue() < clanRole.getValue()) {
            return true;
        }
        String u = user.getUserId() == userId
                ? "Du darfst nicht"
                : event.getGuild().retrieveMemberById(userId).complete().getAsMention() + " darf nicht";
        response = EmbedFactory.errorResponse(this, Messages.Errors.USER_CLAN_RANK, u, clanRole.getGerman());
        return false;
    }

    public boolean clanHasJob() {
        if (!clan.getCurrentClanJob().equals(Clan.ClanJobs.DEFAULT)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_NOT_WORKING, clan.getName());
        return false;
    }

    public boolean clanHasUserCount(int userCount) {
        if (clan.getClanMemberMap().size() >= userCount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_NOT_ENOUGH_USER, userCount, clan.getName());
        return false;
    }

    public boolean usedQuarterLicense() {
        if (clan.getUserLimit() > 5) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.QUARTERLICENSE_NOT_USED, clan.getName());
        return false;
    }

    public boolean usedQuarterExpansion() {
        if (clan.getUserLimit() > 10) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.QUARTEREXPANSION_NOT_USED, clan.getName());
        return false;
    }

    public boolean clanTagSet() {
        if (clan.getTag() != null) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_TAG_NOT_SET, clan.getName());
        return false;
    }

    public Clan getClan() {
        return clan;
    }

    public void setClan(Clan clan) {
        this.clan = clan;
    }
}
