package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.clans.Clan;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clantag",
        permissions = { Permissions.USER },
        description = "Setze oder ändere den Tag deines Clans.",
        optionType = { OptionType.STRING },
        optionName = { "tag" },
        optionDesc = { "Tag" },
        optionRequired = { true }
)
public class ClanSetTagCommand extends ClanCommand {

    public ClanSetTagCommand() {}

    public ClanSetTagCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanSetTagCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {

        String tag = event.getOptionsByName("tag").get(0).getAsString();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if(verifyClanTag(event, tag, server)) {
            return true;
        }
        if(server.getClanIdMap().containsKey(event.getUser().getIdLong())) {

            Clan clan = server.getClanIdMap().get(event.getUser().getIdLong());
            if (clan.getTag() == null) {

                Role role = event.getGuild().createRole().setName(tag).setMentionable(false).setHoisted(false).complete();
                clan.setRoleId(role.getIdLong());

                for (Long id : clan.getClanMemberMap().keySet()) {
                    event.getGuild().addRoleToMember(id, role).complete();
                }

            } else {

                server.getClanTagMap().remove(clan.getTag());
                Role role = event.getGuild().getRoleById(clan.getRoleId());
                role.getManager().setName(tag).complete();

            }

            clan.setTag(tag);
            server.getClanTagMap().put(tag, clan);
            event.replyEmbeds(EmbedFactory.embedSetClantagSuccess(clan, event.getUser())).queue();

        } else {
            event.replyEmbeds(EmbedFactory.embedNotOwnClan(event.getUser())).queue();
        }
        return true;
    }

    @Override
    public void reply() {

    }

    public boolean verifyClanTag(SlashCommandEvent event, String tag, Server server) {

        if(server.getClanMap().containsKey(tag) || server.getClanTagMap().containsKey(tag)) {
            event.replyEmbeds(EmbedFactory.embedClanTagNotAvailable()).queue();
            return true;
        } else if(tag.length() > 5 || tag.length() < 2 || !tag.matches("[a-zA-Z0-9äöüÄÖÜ]*")) {
            event.replyEmbeds(EmbedFactory.embedClanTagNotInFormat()).queue();
            return true;
        } else {
            return false;
        }

    }
}
