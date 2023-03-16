package io.listeners;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.functional_items.ImageLicense;
import lang.executable.item.items.functional_items.Lootbox;
import lang.time.Cooldown;
import lang.time.Session;
import net.dv8tion.jda.api.audit.ActionType;
import net.dv8tion.jda.api.audit.AuditLogEntry;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.message.GenericMessageEvent;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class MessageListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {

        if(event.getAuthor().isBot() || Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong()) || event.getChannel().getType() == ChannelType.PRIVATE) { return; }

        long channelId = event.getChannel().getIdLong();
        long userId = event.getAuthor().getIdLong();
        Message message = event.getMessage();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(userId);

        if(server.getIds(Server.IdKeys.MAIN_CHANNEL).contains(channelId)) {
            server.setTooltipCounter(server.getTooltipCounter() + 1);
            if(server.getTooltipCounter() > 80) {
                Random random = new Random();
                double rndm = random.nextDouble() * 10;
                if(rndm  >= 5.0) {
                    String tooltip = Arrays.stream(Messages.Random.values()).toList().get(random.nextInt(Messages.Random.values().length)).getMessage();
                    if(!tooltip.startsWith("`DROP`")) {
                        tooltip = "%s %s".formatted(Constants.TOOLTIP_EMOTE, tooltip);
                    }
                    Message tooltipMessage = event.getChannel().sendMessage(tooltip).completeAfter((long) rndm, TimeUnit.SECONDS);
                    if(tooltip.startsWith("`DROP`")) {
                        server.getActiveDropsMessageIds().add(tooltipMessage.getIdLong());
                        tooltipMessage.addReaction(Emoji.fromFormatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())).queue();
                    }
                    server.setTooltipCounter(0);
                }
            }
        }

        if(!server.getIds(Server.IdKeys.MEDIA_CHANNEL).contains(channelId) && !user.getCooldowns().containsKey(Cooldown.Type.IMAGE_PERMISSION) && !user.getPermissions().contains(Executable.Permissions.ADMIN)) {
            MessageFilter filter = new MessageFilter(message, user).filter();
            if(!filter.isSucceeded()) {
                Messenger.log(server,
                        EmbedFactory.log("Nachrichtenfilter - Nachricht automatisch gelöscht von "
                                        + message.getAuthor() , message.getAuthor().getEffectiveAvatarUrl(),
                                Messages.LOG_MESSAGE_DELETE, message.getAuthor().getAsMention(), message.getAuthor(),
                                message.getChannel().getAsMention(), message.getContentRaw()));
                message.delete().complete();
                return;
            } else if(filter.isAutobuy()) {
                message.addReaction(Emoji.fromFormatted(Constants.AUTOBUY_EMOTE_NAME)).queue();
            }
        }

        if(server.getIds(Server.IdKeys.XP_CHANNEL).contains(channelId) && !message.getContentRaw().startsWith("$")) {
            user.addMessageCount();
            if(user.getDailyMessageCount() == 100) {
                user.addItemToInventory(new Lootbox(), 1);
                Messenger.postEvent(user.isPing(), event.getAuthor().getAsMention(), server,
                        EmbedFactory.event("Täglicher Erfolg: 100 Nachrichten", null, null,
                                Messages.Events.DAILYMESSAGE100, event.getAuthor().getAsMention(),
                                Lootbox.class.getAnnotation(ItemProperties.class).emote()));
            }
            server.getXpManager().manageChatEvent(user);
        }

        if(server.getIds(Server.IdKeys.FEEDBACK_CHANNEL).contains(channelId)) {
            message.addReaction(Emoji.fromFormatted(Constants.YES_EMOTE_NAME)).queue();
            message.addReaction(Emoji.fromFormatted(Constants.NO_EMOTE_NAME)).queue();
        }

        MessageLog.log(message);

        if(Session.activeSessionMap.containsKey(userId)) { Session.activeSessionMap.get(userId).handle(event, Session.ResponseType.MESSAGE, true); }
        if(Session.activeAnswerMap.containsKey(userId)) { Session.activeAnswerMap.get(userId).handle(event, Session.ResponseType.MESSAGE, false); }
    }

    @Override
    public void onMessageUpdate(MessageUpdateEvent event) {

        Message message = event.getMessage();

        if(event.getAuthor().isBot() || Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())
                || event.getChannel().getType() == ChannelType.PRIVATE) { return; }

        long channelId = event.getChannel().getIdLong();
        long userId = event.getAuthor().getIdLong();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(userId);

        if(!MessageLog.messages.isEmpty() && MessageLog.messages.containsKey(event.getMessageIdLong())) {

            MessageLog log = MessageLog.messages.get(event.getMessageIdLong());
            MessageFilter filter = new MessageFilter(message, user);

            if(!server.getIds(Server.IdKeys.MEDIA_CHANNEL).contains(channelId) && !user.getCooldowns().containsKey(Cooldown.Type.IMAGE_PERMISSION)
                    && !user.getPermissions().contains(Executable.Permissions.ADMIN)
                    && !filter.filter().isSucceeded()) {
                Messenger.log(server,
                        EmbedFactory.log("Nachrichtenfilter - Bearbeitete Nachricht automatisch gelöscht von "
                                        + message.getAuthor() , message.getAuthor().getEffectiveAvatarUrl(),
                                Messages.LOG_MESSAGE_DELETE, message.getAuthor().getAsMention(), message.getAuthor(),
                                message.getChannel().getAsMention(), message.getContentRaw()));
                message.delete().complete();
            } else {
                if(filter.isAutobuy()) {
                    message.addReaction(Emoji.fromFormatted(Constants.AUTOBUY_EMOTE_NAME)).queue();
                }
                Messenger.log(server, EmbedFactory.log("Nachricht editiert von " + event.getAuthor().getName(),
                        event.getAuthor().getEffectiveAvatarUrl(), Messages.LOG_MESSAGE_EDIT, event.getAuthor().getAsMention(),
                        log.getContent(), Constants.ARROW_EMOTE, new MessageListener.MessageLog(message).getContent()));
                MessageLog.log(event.getMessage());
            }
        } else {
            MessageLog.log(event.getMessage());
        }
    }

    @Override
    public void onMessageDelete(MessageDeleteEvent event) {

        OffsetDateTime now = OffsetDateTime.now().minusSeconds(2);

        if(!MessageLog.messages.isEmpty() && MessageLog.messages.containsKey(event.getMessageIdLong())) {
            try{
                Thread.sleep(3000);
            } catch (InterruptedException ignored) { }


            MessageLog msg = MessageLog.messages.get(event.getMessageIdLong());
            Server server = Server.servers.get(event.getGuild().getIdLong());
            AuditLogEntry entry = event.getGuild().retrieveAuditLogs().type(ActionType.MESSAGE_DELETE).limit(1).complete().get(0);
            String author = event.getGuild().retrieveMemberById(msg.getAuthorId()).complete().getAsMention();
            net.dv8tion.jda.api.entities.User deleter = entry.getTimeCreated().isAfter(now) ? entry.getUser() : event.getJDA().getUserById(msg.getAuthorId());

            Messenger.log(server, EmbedFactory.log("Nachricht gelöscht von " + deleter.getName(),
                    deleter.getEffectiveAvatarUrl(), Messages.LOG_MESSAGE_DELETE, deleter.getAsMention(),
                    author, event.getChannel().getAsMention(), msg.getContent()));
        }
    }

    @Override
    public void onGenericMessage(GenericMessageEvent event) {

        long channelId = event.getChannel().getIdLong();
        Server server = Server.servers.get(event.getGuild().getIdLong());

        try {
            if(server.getId(Server.IdKeys.BUMP_CHANNEL) == channelId) {
                Message message = event.getChannel().retrieveMessageById(event.getMessageId()).complete();
                if(message.getAuthor().isBot() && message.getEmbeds().size() > 0 && message.getEmbeds().get(0).getDescription() != null && message.getEmbeds().get(0).getDescription().startsWith("Bump erfolgreich!")) {
                    server.setBumpCooldown(new Cooldown(Cooldown.Type.BUMP_REMINDER));
                }
            }
        } catch (Exception ignored) {}
    }


    public static class MessageFilter {

        private final Message message;
        private final User user;
        private int mediaAmount;
        private boolean succeeded = false;
        private boolean autobuy = false;

        public MessageFilter(Message message, User user) {
            this.message = message;
            this.user = user;
            this.mediaAmount = message.getAttachments().size() + getURLs(message.getContentRaw()).size();
        }

        public MessageFilter filter() {

            if(MessageLog.messages.containsKey(message.getIdLong())) {

                MessageLog log = MessageLog.messages.get(message.getIdLong());
                List<String> previousURLs = getURLs(log.getContent());

                if (mediaAmount <= previousURLs.size()) {
                    succeeded = true;
                    return this;
                } else mediaAmount = getNewURLCount(message, previousURLs);
            }

            if(user.getItemAmount(new ImageLicense()) >= mediaAmount) {
                user.removeItemFromInventory(new ImageLicense(), mediaAmount);
                succeeded = true;
            } else {
                double price = (mediaAmount - user.getItemAmount(new ImageLicense())) * ImageLicense.class.getAnnotation(ItemProperties.class).shopPrice();
                if(user.getBalance() >= price) {
                    user.setBalance(user.getBalance() - price);
                    succeeded = true;
                    autobuy = true;
                }
            }
            return this;
        }

        public static List<String> getURLs(String messageContent) {
            List<String> urlList = new ArrayList<>();

            for(String s : messageContent.split("[\\n\\s]")) {
                URL url = null;
                try {
                    url = new URL(s);
                } catch (Exception ignored) { }
                if(url != null) urlList.add(url.toString());
            }
            return urlList;
        }

        public static int getNewURLCount(Message newMessage, List<String> previousURLs) {
            List<String> urlList = getURLs(newMessage.getContentDisplay());
            urlList.addAll(newMessage.getAttachments().stream().map(Message.Attachment::getUrl).toList());
            urlList.retainAll(previousURLs);
            return urlList.size();
        }

        public boolean isSucceeded() { return succeeded; }

        public boolean isAutobuy() { return autobuy; }
    }



    public static class MessageLog {

        public static Map<Long, MessageLog> messages = new HashMap<>();

        private final long authorId;
        private String content;
        private static volatile boolean paused = false;
        private static final Object reloader = new Object();

        public MessageLog(Message message) {
            this.authorId = message.getAuthor().getIdLong();
            this.content = message.getContentRaw().isBlank() ? "[Nachricht leer]" : "\" %s \"".formatted(message.getContentRaw());

            if(!message.getAttachments().isEmpty()) {
                content = content.concat("\n**__Anhänge__**:");
                for(Message.Attachment attachment : message.getAttachments()) {
                    if(attachment.isImage() || attachment.isVideo()) {
                        content = content.concat("\n[[Anhangslink]]( " + attachment.getUrl() + " )");
                    }
                }
            }
        }

        public static void log(Message message) {

            MessageLog log = new MessageLog(message);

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
            messages.put(message.getIdLong(), log);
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

        public long getAuthorId() {
            return authorId;
        }

        public String getContent() {
            return content;
        }
    }
}
