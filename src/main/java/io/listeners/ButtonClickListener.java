package io.listeners;

import constants.ConstantsReactionRoles;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.TextChannel;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

public class ButtonClickListener extends ListenerAdapter {

    @Override
    public void onButtonClick(@NotNull ButtonClickEvent event) {

        long userId = event.getUser().getIdLong();
        String buttonId = event.getButton().getId();
        Server server = Server.servers.get(event.getGuild().getIdLong());

        if(server.getSupportChannelId() == event.getChannel().getIdLong()) {
            User user = server.getUsers().get(event.getUser().getIdLong());
            if(!server.getSupportTicketMap().containsValue(user.getUserId())) {
                TextChannel channel = event.getGuild().createTextChannel("help-" + event.getUser().getName(), event.getGuild().getCategoryById(server.getTicketCategoryId()))
                        .addPermissionOverride(event.getGuild().getPublicRole(), null, EnumSet.of(Permission.VIEW_CHANNEL))
                        .addMemberPermissionOverride(user.getUserId(), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_WRITE), null)
                        .addRolePermissionOverride(server.getTeamRoleId(), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_WRITE), null)
                        .complete();
                server.getSupportTicketMap().put(channel.getIdLong(), user.getUserId());
                event.reply(Messages.OPEN_TICKET_SUCCESS.getMessage().formatted(channel.getAsMention())).setEphemeral(true).queue();
                MessageEmbed embed = EmbedFactory.log("Ticket Erstellung von " + event.getUser().getName(), event.getUser().getEffectiveAvatarUrl(), Messages.LOG_TICKET_CREATED, event.getUser().getAsMention(), channel.getAsMention());
                event.getGuild().getTextChannelById(server.getTeamChannelId()).sendMessageEmbeds(embed).content(event.getGuild().getRoleById(server.getTeamRoleId()).getAsMention()).queue();
                Messenger.log(server, embed);
            }
        } else if(server.getButtonRolesChannelId() == event.getChannel().getIdLong()) {
            if(buttonId.equalsIgnoreCase(ConstantsReactionRoles.PING.toString())) {
                User user = server.getUsers().get(event.getUser().getIdLong());
                user.setPing(!user.isPing());
                event.reply(Messages.PING_TOGGLE_SUCCESS.getMessage().formatted(user.isPing() ? "aktiviert" : "ausgestellt")).setEphemeral(true).queue();
                return;
            } else {
                String move = "gegeben";
                ConstantsReactionRoles reaction = ConstantsReactionRoles.getEnum(buttonId);
                Role role = event.getGuild().getRoleById(server.getRoleButtonMap().get(reaction.toString()));
                if(event.getMember().getRoles().contains(role)) {
                    event.getGuild().removeRoleFromMember(event.getMember(), role).complete();
                    move = "entfernt";
                } else {
                    if(!reaction.getCategory().equals("any")) {
                        for(ConstantsReactionRoles r : ConstantsReactionRoles.categoryMap.get(reaction.getCategory())) {
                            Role rl = event.getGuild().getRoleById(server.getRoleButtonMap().get(r.toString()));
                            if(event.getMember().getRoles().contains(rl)) {
                                event.getGuild().removeRoleFromMember(event.getMember(), rl).complete();
                            }
                        }
                    }
                    event.getGuild().addRoleToMember(event.getMember(), role).complete();
                }
                event.reply(Messages.ROLE_GIVE_SUCCESS.getMessage().formatted(role.getAsMention(), move)).setEphemeral(true).queue();
            }
        } else {
            if(Session.activeSessionMap.containsKey(userId)) {
                Session.activeSessionMap.get(userId).handle(event, SessionResponseType.BUTTON, true);
            }
            if(Session.activeAnswerMap.containsKey(userId)) {
                Session.activeAnswerMap.get(userId).handle(event, SessionResponseType.BUTTON,false);
            }
        }
    }
}
