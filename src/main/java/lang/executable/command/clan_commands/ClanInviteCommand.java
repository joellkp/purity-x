package lang.executable.command.clan_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.EnumSet;
import java.util.List;
import lang.Clan;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Session;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "claninvite",
        permissions = {Executable.Permissions.USER},
        description = "Lade jemanden in deinen Clan ein.",
        optionType = {OptionType.USER, OptionType.STRING},
        optionName = {"user", "clan"},
        optionDesc = {
            "Der User, der eingeladen werden soll",
            "(Optional) Der Clan, in den der User eingeladen werden soll. (Benötigt Clanrang MOD)"
        },
        optionRequired = {true, false},
        optionAutocomplete = {false, true},
        embed = "Clan Einladung")
public class ClanInviteCommand extends ClanCommand {

    private User mentionedUser = null;
    private net.dv8tion.jda.api.entities.User mentionedUserD = null;

    public ClanInviteCommand() {}

    public ClanInviteCommand(SlashCommandInteractionEvent event) {
        super(event);
        long id = event.getOptionsByName("user").get(0).getAsUser().getIdLong();
        mentionedUser = server.getUsers().get(id);
        mentionedUserD = event.getGuild().retrieveMemberById(id).complete().getUser();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanInviteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists()
                && userIsNotBot()
                && userInClan(user.getUserId())
                && userHasRank(Clan.ClanRoles.SUPP, user.getUserId())
                && isNotAlreadyInClan()
                && isNotInThreeClans()
                && clanNotFull();
    }

    @Override
    public boolean use() {
        response = EmbedFactory.askResponse(
                this, Messages.CLAN_INVITE_QUESTION, event.getUser().getAsMention(), clan.getName());
        Messenger.respond(
                this,
                event,
                response,
                mentionedUserD,
                false,
                List.of(ActionRowFactory.acceptButtons("Beitreten", "Ablehnen")),
                Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public synchronized boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if (newEvent.getButton().getId().startsWith("y")) {
            if (!isEligible()) {
                Messenger.edit(
                        newEvent,
                        response,
                        List.of(((ButtonInteractionEvent) session.getNewEvent())
                                .getMessage()
                                .getActionRows()
                                .get(0)
                                .asDisabled()));
                return true;
            }
            mentionedUser.getClans().add(clan);
            clan.getClanMemberMap().put(mentionedUser.getUserId(), Clan.ClanRoles.USER);
            if (clan.getRoleId() != 0) {
                Role role = newEvent.getGuild().getRoleById(clan.getRoleId());
                newEvent.getGuild().addRoleToMember(mentionedUserD, role).complete();
            }
            if (clan.getTextMessageChannelId() != 0) {
                event.getGuild()
                        .getTextChannelById(clan.getTextMessageChannelId())
                        .getManager()
                        .putMemberPermissionOverride(
                                mentionedUser.getUserId(),
                                EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND),
                                null)
                        .complete();
            }
            Messenger.edit(
                    newEvent,
                    EmbedFactory.successResponse(
                            this, Messages.CLAN_INVITE_SUCCESS, mentionedUserD.getAsMention(), clan.getName()),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));

        } else {
            Messenger.edit(
                    newEvent,
                    EmbedFactory.cancelResponse(this),
                    List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
        }

        return true;
    }

    public boolean isNotAlreadyInClan() {
        if (!mentionedUser.getClans().contains(clan)) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                this, Messages.Errors.USER_ALREADY_IN_CLAN, mentionedUserD.getAsMention(), clan.getName());
        return false;
    }

    public boolean isNotInThreeClans() {
        if (mentionedUser.getClans().size() < 3) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_LIMIT_REACHED, mentionedUserD.getAsMention());
        return false;
    }

    public boolean clanNotFull() {
        if (clan.getClanMemberMap().entrySet().size() < clan.getUserLimit()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.CLAN_FULL, clan.getName());
        return false;
    }
}
