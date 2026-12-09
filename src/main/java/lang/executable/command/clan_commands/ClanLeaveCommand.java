package lang.executable.command.clan_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.EnumSet;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Session;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clanleave",
        permissions = Executable.Permissions.USER,
        description = "Verlasse einen deiner Clans.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Der Clan, den du verlassen willst",
        optionRequired = true,
        optionAutocomplete = {true},
        embed = "Clan Verlassen")
public class ClanLeaveCommand extends ClanCommand {

    public ClanLeaveCommand() {}

    public ClanLeaveCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanLeaveCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists() && userInClan(user.getUserId()) && userIsNotClanOwner();
    }

    @Override
    public boolean use() {
        Messenger.respond(
                this,
                event,
                EmbedFactory.askResponse(this, Messages.CLAN_LEAVE_QUESTION, clan.getName()),
                List.of(ActionRowFactory.acceptButtons("Verlassen", null)),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y")) {
            clan.getClanMemberMap().remove(user.getUserId());
            user.getClans().remove(clan);

            if (clan.getRoleId() != 0) {
                Role role = newEvent.getGuild().getRoleById(clan.getRoleId());
                newEvent.getGuild()
                        .removeRoleFromMember(UserSnowflake.fromId(user.getUserId()), role)
                        .complete();
            }
            if (clan.getTextMessageChannelId() != 0) {
                event.getGuild()
                        .getTextChannelById(clan.getTextMessageChannelId())
                        .getManager()
                        .putMemberPermissionOverride(
                                user.getUserId(), null, EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND))
                        .complete();
            }
            Messenger.edit(
                    newEvent,
                    EmbedFactory.successResponse(this, Messages.CLAN_LEAVE_SUCCESS, clan.getName()),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        } else {
            Messenger.edit(
                    newEvent,
                    EmbedFactory.cancelResponse(this),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        }
        return true;
    }

    public boolean userIsNotClanOwner() {
        if (clan.getOwnerId() != user.getUserId()) {
            return true;
        }
        Messenger.respond(event, EmbedFactory.errorResponse(this, Messages.Errors.CLAN_OWNER_NOT_LEAVE), false);
        return false;
    }
}
