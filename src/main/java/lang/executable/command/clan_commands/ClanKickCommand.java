package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.EnumSet;
import lang.Clan;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clankick",
        permissions = Executable.Permissions.USER,
        description = "Kicke einen Member aus deinem Clan.",
        optionType = OptionType.USER,
        optionName = "user",
        optionDesc = "Der User, der aus deinen Clan entfernt werden soll.",
        optionRequired = true,
        embed = "Clankick")
public class ClanKickCommand extends ClanCommand {

    private Long mentionedUserId;
    private User mentionedUser;

    public ClanKickCommand() {}

    public ClanKickCommand(SlashCommandInteractionEvent event) {
        super(event);
        mentionedUserId = event.getOptionsByName("user").get(0).getAsUser().getIdLong();
        mentionedUser = server.getUsers().get(mentionedUserId);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanKickCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userHasRank(Clan.ClanRoles.MOD, user.getUserId())
                && userHasNotRank(Clan.ClanRoles.SUPP, mentionedUserId)
                && userIsNotSelf(mentionedUserId)
                && userInClan(mentionedUserId);
    }

    @Override
    public boolean use() {
        clan.getClanMemberMap().remove(mentionedUserId);
        mentionedUser.getClans().remove(clan);

        if (clan.getRoleId() != 0) {
            Role role = event.getGuild().getRoleById(clan.getRoleId());
            event.getGuild()
                    .removeRoleFromMember(UserSnowflake.fromId(mentionedUserId), role)
                    .complete();
        }
        if (clan.getTextMessageChannelId() != 0) {
            event.getGuild()
                    .getTextChannelById(clan.getTextMessageChannelId())
                    .getManager()
                    .putMemberPermissionOverride(
                            mentionedUser.getUserId(),
                            null,
                            EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND))
                    .complete();
        }

        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this,
                        Messages.CLAN_KICK_SUCCESS,
                        event.getGuild()
                                .retrieveMemberById(mentionedUserId)
                                .complete()
                                .getAsMention(),
                        clan.getName()),
                false);
        return true;
    }
}
