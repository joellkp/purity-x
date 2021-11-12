package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clankick",
        permissions = Permissions.USER,
        description = "Kicke einen Member aus deinem Clan.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "User",
        optionRequired = true
)
public class ClanKickCommand extends ClanCommand {

    private Long mentionedUserId;
    private User mentionedUser;

    public ClanKickCommand() {}

    public ClanKickCommand(SlashCommandEvent event) {
        super(event);
        mentionedUserId = event.getOptionsByName("user").get(0).getAsUser().getIdLong();
        mentionedUser = server.getUsers().get(mentionedUserId);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanKickCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId())
                && userIsNotSelf(mentionedUserId)
                && userInClan(mentionedUserId);
    }

    @Override
    public boolean use() {
        clan.getClanMemberMap().remove(mentionedUserId);
        mentionedUser.getClans().remove(clan);

        if(clan.getRoleId() != 0) {
            Role role = event.getGuild().getRoleById(clan.getRoleId());
            event.getGuild().removeRoleFromMember(mentionedUserId, role).complete();
        }

        event.replyEmbeds(EmbedFactory.dummy("Hinweis 199")).queue();
        return true;
    }

    @Override
    public void reply() {

    }
}
