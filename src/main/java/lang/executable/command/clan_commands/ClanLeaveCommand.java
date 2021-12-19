package lang.executable.command.clan_commands;

import io.messenger.*;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clanleave",
        permissions = Permissions.USER,
        description = "Verlasse einen deiner Clans.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Der Clan, den du verlassen willst",
        optionRequired = true,
        embed = "Clan Verlassen"
)
public class ClanLeaveCommand extends ClanCommand {

    public ClanLeaveCommand() {}

    public ClanLeaveCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanLeaveCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists()
                && userInClan(user.getUserId())
                && userIsNotClanOwner();
    }

    @Override
    public boolean use() {
        Messenger.respond(this, event, EmbedFactory.askResponse(this, Messages.CLAN_LEAVE_QUESTION, clan.getName()), ActionRowFactory.acceptButtons("Verlassen", null), SessionResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            clan.getClanMemberMap().remove(user.getUserId());
            user.getClans().remove(clan);

            if(clan.getRoleId() != 0) {
                Role role = newEvent.getGuild().getRoleById(clan.getRoleId());
                newEvent.getGuild().removeRoleFromMember(user.getUserId(), role).complete();
            }
            Messenger.edit(newEvent,
                    EmbedFactory.successResponse(this, Messages.CLAN_LEAVE_SUCCESS, clan.getName()),
                    ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));
        } else {
            Messenger.edit(newEvent,
                    EmbedFactory.cancelResponse(this),
                    ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));
        }
        return true;
    }

    public boolean userIsNotClanOwner() {
        if(clan.getOwnerId() != user.getUserId()) {
            return true;
        }
        Messenger.respond(event, EmbedFactory.errorResponse(this, ErrorMessages.CLAN_OWNER_NOT_LEAVE), false);
        return false;
    }
}