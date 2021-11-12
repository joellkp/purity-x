package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clanpromote",
        permissions = Permissions.USER,
        description = "Hinweis 204",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User",
        optionRequired = true
)
public class ClanPromoteCommand extends ClanCommand {

    private Long mentionedUserId;

    public ClanPromoteCommand() {}

    public ClanPromoteCommand(SlashCommandEvent event) {
        super(event);
        mentionedUserId = event.getOptionsByName("user").get(0).getAsUser().getIdLong();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanPromoteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId())
                && userInClan(mentionedUserId)
                && userHasRank(ClanRoles.USER, mentionedUserId);
    }

    @Override
    public boolean use() {
        clan.getClanMemberMap().put(mentionedUserId, ClanRoles.MOD);
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 205")).queue();

        return true;
    }

    @Override
    public void reply() {

    }
}
