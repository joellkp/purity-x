package io.listeners;

import constants.Constants;
import lang.Server;
import lang.User;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.items.functional_items.ImageLicense;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.io.File;

public class MessageListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if(event.getAuthor().isBot()) { return; }

        long channelId = event.getChannel().getIdLong();
        long userId = event.getAuthor().getIdLong();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getAuthor().getIdLong());

        if(Session.activeSessionMap.containsKey(userId)) {
            Session.activeSessionMap.get(userId).handle(event, SessionResponseType.MESSAGE, true);
        }
        if(Session.activeAnswerMap.containsKey(userId)) {
            Session.activeAnswerMap.get(userId).handle(event, SessionResponseType.MESSAGE, false);
        }

        if(server.getXpChannelIds().contains(channelId)) {
            user.setMessageCount(user.getMessageCount() + 1);
            user.setDailyMessageCount(user.getDailyMessageCount() + 1);
            server.getXpManager().manageChat(user);
            if(!event.getMessage().getAttachments().isEmpty() && !user.getCooldowns().containsKey(CooldownType.IMAGE_PERMISSION)) {
                new ImageLicense().handleImage(event);
            }
        }

        










        if(server.getFeedbackChannelIds().contains(channelId)) {
            Message message = event.getMessage();
            message.addReaction(Constants.YES_EMOTE_NAME).queue();
            message.addReaction(Constants.NO_EMOTE_NAME).queue();
        }

    }
}
