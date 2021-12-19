package lang.executable.command.clan_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.TextChannel;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "clandelete",
        permissions = Permissions.USER,
        description = "Lösche deinen Clan mitsamt der Clanrolle, Tag und Channel.",
        embed = "Clanlöschung"
)
public class ClanDeleteCommand extends ClanCommand{

    public ClanDeleteCommand() {}

    public ClanDeleteCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanDeleteCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userOwnsClan(user.getUserId());
    }

    @Override
    public boolean use() {
        MessageEmbed embed = EmbedFactory.askResponse(this, Messages.CLAN_DELETE_QUESTION, clan.getName());
        Messenger.respond(this, event, embed, ActionRowFactory.acceptButtons("Abbrechen", "Löschen"), SessionResponseType.BUTTON);

        return true;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("n")) {
            for(Long userId : clan.getClanMemberMap().keySet()) {
                User us = server.getUsers().get(userId);
                us.getClans().remove(clan);
            }
            if(clan.getRoleId() != 0) {
                newEvent.getGuild().getRoleById(clan.getRoleId()).delete().complete();
            }
            if(clan.getTextMessageChannelId() != 0) {
                TextChannel channel = newEvent.getGuild().getTextChannelById(clan.getTextMessageChannelId());
                server.getBotChannelIds().remove(channel.getIdLong());
                channel.delete().complete();
            }
            server.getClanMap().remove(clan.getName());
            server.getClanIdMap().remove(user.getUserId());
            if(clan.getTag() != null) {
                server.getClanTagMap().remove(clan.getTag());
            }
            Messenger.edit(newEvent,
                    EmbedFactory.successResponse(this, Messages.CLAN_DELETE_SUCCESS, clan.getName()),
                    ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));
        } else {
            Messenger.edit(newEvent,
                    EmbedFactory.cancelResponse(this),
                    ActionRowFactory.disableButtons(newEvent.getMessage().getActionRows().get(0)));
        }

        return true;
    }
}
