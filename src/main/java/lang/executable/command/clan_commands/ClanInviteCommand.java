package lang.executable.command.clan_commands;

import io.messenger.*;
import lang.User;
import lang.clans.ClanRoles;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.EnumSet;

@CommandProperties(
        names = "claninvite",
        permissions = { Permissions.USER },
        description = "Lade jemanden in deinen Clan ein.",
        optionType = { OptionType.USER, OptionType.STRING },
        optionName = { "user", "clan" },
        optionDesc = { "Der User, der eingeladen werden soll", "(Optional) Der Clan, in den der User eingeladen werden soll. (Benötigt Clanrang MOD)" },
        optionRequired = { true, false },
        embed = "Clan Einladung"
)
public class ClanInviteCommand extends ClanCommand {

    private User mentionedUser = null;
    private net.dv8tion.jda.api.entities.User mentionedUserD = null;

    public ClanInviteCommand() {}

    public ClanInviteCommand(SlashCommandEvent event) {
        super(event);
        long id = event.getOptionsByName("user").get(0).getAsUser().getIdLong();
        mentionedUser = server.getUsers().get(id);
        mentionedUserD = event.getGuild().retrieveMemberById(id).complete().getUser();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanInviteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists()
                && userIsNotBot()
                && userInClan(user.getUserId())
                && (userOwnsClan(user.getUserId()) || userHasRank(ClanRoles.MOD, user.getUserId()))
                && isNotAlreadyInClan()
                && isNotInThreeClans()
                && clanNotFull();
    }

    @Override
    public boolean use() {
        response = EmbedFactory.askResponse(this, Messages.CLAN_INVITE_QUESTION, event.getUser().getAsMention(), clan.getName());
        Messenger.respond(this, event, response, mentionedUserD, false, ActionRowFactory.acceptButtons("Beitreten", "Ablehnen"), SessionResponseType.BUTTON);
        return true;
    }

    @Override
    public synchronized boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            if(!isEligible()) {
                Messenger.edit(newEvent, response, ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
                return true;
            }
            mentionedUser.getClans().add(clan);
            clan.getClanMemberMap().put(mentionedUser.getUserId(), ClanRoles.USER);
            if(clan.getRoleId() != 0) {
                Role role = newEvent.getGuild().getRoleById(clan.getRoleId());
                newEvent.getGuild().addRoleToMember(mentionedUser.getUserId(), role).complete();
            }
            if(clan.getTextMessageChannelId() != 0) {
                event.getGuild().getTextChannelById(clan.getTextMessageChannelId()).getManager().putMemberPermissionOverride(mentionedUser.getUserId(), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_WRITE), null).complete();
            }
            Messenger.edit(newEvent,
                    EmbedFactory.successResponse(this, Messages.CLAN_INVITE_SUCCESS, mentionedUserD.getAsMention(), clan.getName()),
                    ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));

        } else {
            Messenger.edit(newEvent,
                    EmbedFactory.cancelResponse(this),
                    ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));
        }


        return true;
    }

    public boolean isNotAlreadyInClan() {
        if(!mentionedUser.getClans().contains(clan)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.USER_ALREADY_IN_CLAN, mentionedUserD.getAsMention(), clan.getName());
        return false;
    }

    public boolean isNotInThreeClans() {
        if(mentionedUser.getClans().size() < 3) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_LIMIT_REACHED, mentionedUserD.getAsMention());
        return false;
    }

    public boolean clanNotFull() {
        if(clan.getClanMemberMap().entrySet().size() < clan.getUserLimit()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.CLAN_FULL, clan.getName());
        return false;
    }
}
