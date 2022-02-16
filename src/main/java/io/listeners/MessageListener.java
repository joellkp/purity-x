package io.listeners;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.EventMessages;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.functional_items.ImageLicense;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.audit.ActionType;
import net.dv8tion.jda.api.audit.AuditLogEntry;
import net.dv8tion.jda.api.entities.ChannelType;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MessageListener extends ListenerAdapter {

    public static Map<Long, MessageLog> messages = new HashMap<>();
    private static List<Long> emoteServerIds = new ArrayList<>();
    private static volatile boolean paused = false;
    private static final Object reloader = new Object();
    static {
        emoteServerIds.add(400186L);
        emoteServerIds.add(400187L);
    }

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {

        if(event.getChannel().getType() == ChannelType.PRIVATE) {
            System.out.println("Hinweis 394" + event.getAuthor().getName());
            System.out.println(event.getMessage().getContentRaw());
            return;
        }

        if(event.getAuthor().isBot() || emoteServerIds.contains(event.getGuild().getIdLong())) { return; }

        Server server = Server.servers.get(event.getGuild().getIdLong());
        long channelId = event.getChannel().getIdLong();

        if(filterURL(server, event.getMessage()) || filterWords(server, event.getMessage())) { return; }

        if(!event.getMessage().getContentRaw().isBlank()) {
            synchronized(reloader) {
                if(paused) {
                    try {
                        synchronized(reloader) {
                            reloader.wait();
                        }
                    } catch (InterruptedException ignored) {
                    }
                }
            }
            messages.put(event.getMessageIdLong(), new MessageLog(event.getMessage()));
        }

        long userId = event.getAuthor().getIdLong();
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
            if(user.getDailyMessageCount() == 100) {
                user.addItemToInventory(new Lootbox(), 2);
                Messenger.postEvent(user.isPing(), event.getAuthor().getAsMention(), server, EmbedFactory.event("Täglicher Erfolg: 100 Nachrichten", null, null, EventMessages.DAILYMESSAGE250, event.getAuthor().getAsMention(), Lootbox.class.getAnnotation(ItemProperties.class).emote()));
            }
            server.getXpManager().manageChat(user);
            if(!server.getMediaChannelIds().contains(channelId) && !event.getMessage().getAttachments().isEmpty() && !user.getCooldowns().containsKey(CooldownType.IMAGE_PERMISSION)) {
                new ImageLicense().handleImage(event);
            }
        }

        if(server.getFeedbackChannelIds().contains(channelId)) {
            Message message = event.getMessage();
            message.addReaction(Constants.YES_EMOTE_NAME).queue();
            message.addReaction(Constants.NO_EMOTE_NAME).queue();
        }
    }

    @Override
    public void onMessageDelete(MessageDeleteEvent event) {
        OffsetDateTime now = OffsetDateTime.now();
        if(messages.containsKey(event.getMessageIdLong())) {
            synchronized(reloader) {
                if(paused) {
                    try {
                        synchronized(reloader) {
                            reloader.wait();
                        }
                    } catch (InterruptedException ignored) {
                    }
                }
            }
            try{
                Thread.sleep(500);
            } catch (InterruptedException ignored) { }
            MessageLog msg = messages.get(event.getMessageIdLong());
            Server server = Server.servers.get(event.getGuild().getIdLong());
            AuditLogEntry entry = event.getGuild().retrieveAuditLogs().type(ActionType.MESSAGE_DELETE).limit(1).complete().get(0);
            String author = event.getGuild().retrieveMemberById(msg.getAuthorId()).complete().getAsMention();
            net.dv8tion.jda.api.entities.User deleter = entry.getTimeCreated().isAfter(now) ? entry.getUser() : event.getJDA().getUserById(msg.getAuthorId());

            Messenger.log(server, EmbedFactory.log("Nachricht gelöscht von " + deleter.getName() , deleter.getEffectiveAvatarUrl(), Messages.LOG_MESSAGE_DELETE, deleter.getAsMention(), author, event.getChannel().getAsMention(), msg.getContent()));
             
        }
    }

    @Override
    public void onMessageUpdate(MessageUpdateEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if(messages.containsKey(event.getMessageIdLong())) {
            synchronized(reloader) {
                if(paused) {
                    try {
                        synchronized(reloader) {
                            reloader.wait();
                        }
                    } catch (InterruptedException ignored) {
                    }
                }
            }
            MessageLog msg = messages.get(event.getMessageIdLong());

            Messenger.log(server, EmbedFactory.log("Nachricht editiert von " + event.getAuthor().getName(), event.getAuthor().getEffectiveAvatarUrl(), Messages.LOG_MESSAGE_EDIT, event.getAuthor().getAsMention(), msg.getContent(), EmbedFactory.ARROW_EMOTE, event.getMessage().getContentDisplay()));
            messages.remove(event.getMessageIdLong());
            messages.put(event.getMessageIdLong(), new MessageLog(event.getMessage()));
        }
        filterURL(server, event.getMessage());
        filterWords(server, event.getMessage());
    }

    public boolean filterURL(Server server, Message message) {
        if(server.getFilterChannelIds().contains(message.getChannel().getIdLong())) {
            for(String s : message.getContentRaw().split(" ")) {
                URL url = null;
                try {
                    url = new URL(s);
                } catch (Exception ignored) { }
                if(url != null) {
                    if(message.getStickers().isEmpty() && message.getAttachments().isEmpty()) {
                        Messenger.log(server, EmbedFactory.log("Nachrichtenfilter - Nachricht automatisch gelöscht von " + message.getAuthor() , message.getAuthor().getEffectiveAvatarUrl(), Messages.LOG_MESSAGE_DELETE, message.getAuthor().getAsMention(), message.getAuthor(), message.getChannel().getAsMention(), message.getContentRaw()));
                        message.delete().complete();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean filterWords(Server server, Message message) {
        if(server.getFilterChannelIds().contains(message.getChannel().getIdLong())) {
            for(String s : message.getContentRaw().split(" ")) {
                if(s.equalsIgnoreCase("option_395") || s.startsWith("option_395")) {
                    Messenger.log(server, EmbedFactory.log("Nachrichtenfilter - Nachricht automatisch gelöscht von " + message.getAuthor() , message.getAuthor().getEffectiveAvatarUrl(), Messages.LOG_MESSAGE_DELETE, message.getAuthor().getAsMention(), message.getAuthor(), message.getChannel().getAsMention(), message.getContentRaw()));
                    message.delete().complete();
                    return true;
                }
            }
            if(message.getContentRaw().contains("option_395") || message.getContentRaw().contains("option_396")) {
                Messenger.log(server, EmbedFactory.log("Nachrichtenfilter - Nachricht automatisch gelöscht von " + message.getAuthor() , message.getAuthor().getEffectiveAvatarUrl(), Messages.LOG_MESSAGE_DELETE, message.getAuthor().getAsMention(), message.getAuthor(), message.getChannel().getAsMention(), message.getContentRaw()));
                message.delete().complete();
                return true;
            }
        }
        return false;
    }

    public static void pause() {
        paused = true;
    }

    public static void resume() {
        synchronized (reloader) {
            paused = false;
            reloader.notifyAll();
        }
    }

    public static class MessageLog {

        private long authorId;
        private String content;

        public MessageLog(Message message) {
            this.authorId = message.getAuthor().getIdLong();
            this.content = message.getContentRaw();

            if(!message.getAttachments().isEmpty()) {
                for(Message.Attachment attachment : message.getAttachments()) {
                    if(attachment.isImage() || attachment.isVideo()) {
                        content = content + "Hinweis 450" + attachment.getUrl();
                    }
                }
            }
        }

        public long getAuthorId() {
            return authorId;
        }

        public void setAuthorId(long authorId) {
            this.authorId = authorId;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}
