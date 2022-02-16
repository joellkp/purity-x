package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@Deprecated
@CommandProperties(
        names = "clantag",
        permissions = Permissions.USER,
        description = "Setze oder ändere den Tag deines Clans.",
        optionType = OptionType.STRING,
        optionName = "tag",
        optionDesc = "Der Tag, welcher dein Clan und der Name der Clanrolle haben soll. (2-5 Zeichen, a-zäöü.-)",
        optionRequired = true,
        embed = "Clantag Änderung"
)
public class ClanSetTagCommand extends ClanCommand {

    private String tag = null;

    public ClanSetTagCommand() {}

    public ClanSetTagCommand(SlashCommandEvent event) {
        super(event);
        tag = event.getOptionsByName("tag").get(0).getAsString();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanSetTagCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId())
                && tagIsValid();
    }

    @Override
    public boolean use() {
        if(clan.getTag() == null) {
            Role role = event.getGuild().createRole().setName(tag).setMentionable(false).setHoisted(false).complete();
            clan.setRoleId(role.getIdLong());
            for (Long id : clan.getClanMemberMap().keySet()) {
                event.getGuild().addRoleToMember(id, role).complete();
            }
            event.getGuild().modifyRolePositions().selectPosition(role).moveTo(event.getGuild().getRoles().size() - (20 + server.getRoleColorMap().size())).complete();
        } else {
            server.getClanTagMap().remove(clan.getTag());
            Role role = event.getGuild().getRoleById(clan.getRoleId());
            role.getManager().setName(tag).complete();
        }
        clan.setTag(tag);
        server.getClanTagMap().put(tag, clan);
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.CLAN_TAG_SUCCESS, clan.getName(), tag), false);
        return true;
    }

    public boolean tagIsValid() {
        if(server.getClanMap().containsKey(tag) || server.getClanTagMap().containsKey(tag)) {
            response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_TAG_NOT_AVAILABLE, tag);
            return false;
        } else if(tag.length() > 5 || tag.length() < 2 || !tag.matches("[a-zA-Z0-9äöüÄÖÜ.-]*")) {
            response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_TAG_WRONG_FORMAT);
            return false;
        } else {
            return true;
        }
    }
}
