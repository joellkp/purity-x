package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clandemote",
        permissions = Permissions.USER,
        description = "Hinweis 176",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User",
        optionRequired = true
)
public class ClanDemoteCommand extends ClanCommand {

    private Long mentionedUserId;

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
                && userHasRank(ClanRoles.MOD, mentionedUserId);
    }

    @Override
    public boolean use() {
        clan.getClanMemberMap().put(mentionedUserId, ClanRoles.USER);
        event.replyEmbeds(EmbedFactory.dummy("Hinweis 177")).queue();
        return true;
    }

    @Override
    public void reply() {

    }
}
