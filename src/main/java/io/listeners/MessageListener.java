package io.listeners;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.net.URL;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.functional_items.ImageLicense;
import lang.executable.item.items.functional_items.Lootbox;
import lang.time.Cooldown;
import lang.time.Session;
import net.dv8tion.jda.api.audit.ActionType;
import net.dv8tion.jda.api.audit.AuditLogEntry;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.message.GenericMessageEvent;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class MessageListener extends ListenerAdapter {

    static boolean filtersMedia(Server server, long channelId) {
        return channelId > 0
                && server.getIds(Server.IdKeys.FILTER_CHANNEL).contains(channelId)
                && !server.getIds(Server.IdKeys.MEDIA_CHANNEL).contains(channelId);
    }

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {

        if (!event.isFromGuild()
                || event.getAuthor().isBot()
                || Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())) {
            return;
        }

        long channelId = event.getChannel().getIdLong();
        long userId = event.getAuthor().getIdLong();
        Message message = event.getMessage();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if (server == null) return;
        User user = server.getUsers().get(userId);
        if (user == null) return;

        if (server.getIds(Server.IdKeys.MAIN_CHANNEL).contains(channelId)) {
            server.setTooltipCounter(server.getTooltipCounter() + 1);
            if (server.getTooltipCounter() > 80) {
                Random random = new Random();
                double rndm = random.nextDouble() * 10;
                if (rndm >= 5.0) {
                    Messages.Random[] tips = Messages.Random.values();
                    Messages.Random tip = tips[random.nextInt(tips.length)];
                    String text = (tip.isDrop() ? Item.emoji(Lootbox.class) : Constants.TOOLTIP_EMOTE) + " "
                            + tip.getMessage();
                    Message sent = event.getChannel().sendMessage(text).completeAfter((long) rndm, TimeUnit.SECONDS);
                    if (server.registerChatDrop(tip, sent.getIdLong())) {
                        sent.addReaction(Emoji.fromFormatted(Item.emoji(Lootbox.class)))
                                .queue();
                    }
                    server.setTooltipCounter(0);
                }
            }
        }

        if (filtersMedia(server, channelId)
                && !user.getCooldowns().containsKey(Cooldown.Type.IMAGE_PERMISSION)
                && !user.getPermissions().contains(Executable.Permissions.ADMIN)) {
            MessageFilter filter = new MessageFilter(message, user, server).filter();
            if (!filter.isSucceeded()) {
                Messenger.log(
                        server,
                        EmbedFactory.log(
                                "Nachrichtenfilter - Nachricht automatisch gelöscht von " + message.getAuthor(),
                                message.getAuthor().getEffectiveAvatarUrl(),
                                Messages.LOG_MESSAGE_DELETE,
                                message.getAuthor().getAsMention(),
                                message.getAuthor(),
                                message.getChannel().getAsMention(),
                                message.getContentRaw()));
                message.delete().complete();
                return;
            } else if (filter.isAutobuy()) {
                message.addReaction(Emoji.fromFormatted(Constants.AUTOBUY_EMOTE_NAME))
                        .queue();
            }
        }

        if (server.getIds(Server.IdKeys.XP_CHANNEL).contains(channelId)
                && !message.getContentRaw().startsWith("$")) {
            user.addMessageCount();
            if (user.getDailyMessageCount() == 100) {
                user.addItemToInventory(new Lootbox(), 1);
                Messenger.postEvent(
                        user.isPing(),
                        event.getAuthor().getAsMention(),
                        server,
                        EmbedFactory.event(
                                "Täglicher Erfolg: 100 Nachrichten",
                                null,
                                null,
                                Messages.Events.DAILYMESSAGE100,
                                event.getAuthor().getAsMention(),
                                Item.emoji(Lootbox.class)));
            }
            server.getXpManager().manageChatEvent(user);
        }

        if (server.getIds(Server.IdKeys.FEEDBACK_CHANNEL).contains(channelId)) {
            message.addReaction(Emoji.fromFormatted(Constants.YES_EMOTE_NAME)).queue();
            message.addReaction(Emoji.fromFormatted(Constants.NO_EMOTE_NAME)).queue();
        }

        MessageLog.log(message);

        if (Session.activeSessionMap.containsKey(userId)) {
            Session.activeSessionMap.get(userId).handle(event, Session.ResponseType.MESSAGE, true);
        }
        if (Session.activeAnswerMap.containsKey(userId)) {
            Session.activeAnswerMap.get(userId).handle(event, Session.ResponseType.MESSAGE, false);
        }
    }

    @Override
    public void onMessageUpdate(MessageUpdateEvent event) {

        Message message = event.getMessage();

        if (!event.isFromGuild()
                || event.getAuthor().isBot()
                || Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())) {
            return;
        }

        long channelId = event.getChannel().getIdLong();
        long userId = event.getAuthor().getIdLong();
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if (server == null) return;
        User user = server.getUsers().get(userId);
        if (user == null) return;

        MessageLog log = MessageLog.messages.get(event.getMessageIdLong());
        if (log != null) {
            MessageFilter filter = new MessageFilter(message, user, server);

            if (filtersMedia(server, channelId)
                    && !user.getCooldowns().containsKey(Cooldown.Type.IMAGE_PERMISSION)
                    && !user.getPermissions().contains(Executable.Permissions.ADMIN)
                    && !filter.filter().isSucceeded()) {
                Messenger.log(
                        server,
                        EmbedFactory.log(
                                "Nachrichtenfilter - Bearbeitete Nachricht automatisch gelöscht von "
                                        + message.getAuthor(),
                                message.getAuthor().getEffectiveAvatarUrl(),
                                Messages.LOG_MESSAGE_DELETE,
                                message.getAuthor().getAsMention(),
                                message.getAuthor(),
                                message.getChannel().getAsMention(),
                                message.getContentRaw()));
                message.delete().complete();
            } else {
                if (filter.isAutobuy()) {
                    message.addReaction(Emoji.fromFormatted(Constants.AUTOBUY_EMOTE_NAME))
                            .queue();
                }
                Messenger.log(
                        server,
                        EmbedFactory.log(
                                "Nachricht editiert von " + event.getAuthor().getName(),
                                event.getAuthor().getEffectiveAvatarUrl(),
                                Messages.LOG_MESSAGE_EDIT,
                                event.getAuthor().getAsMention(),
                                log.getContent(),
                                Constants.ARROW_EMOTE,
                                new MessageListener.MessageLog(message).getContent()));
                MessageLog.log(event.getMessage());
            }
        } else {
            MessageLog.log(event.getMessage());
        }
    }

    @Override
    public void onMessageDelete(MessageDeleteEvent event) {

        if (!event.isFromGuild()) return;
        Server server = Server.servers.get(event.getGuild().getIdLong());
        if (server == null || server.getId(Server.IdKeys.LOG_CHANNEL) == 0) return;
        OffsetDateTime now = OffsetDateTime.now().minusSeconds(2);

        MessageLog msg = MessageLog.messages.get(event.getMessageIdLong());
        if (msg != null) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ignored) {
            }

            AuditLogEntry entry = event.getGuild()
                    .retrieveAuditLogs()
                    .type(ActionType.MESSAGE_DELETE)
                    .limit(1)
                    .complete()
                    .get(0);
            String author = event.getGuild()
                    .retrieveMemberById(msg.getAuthorId())
                    .complete()
                    .getAsMention();
            net.dv8tion.jda.api.entities.User deleter = entry.getTimeCreated().isAfter(now)
                    ? entry.getUser()
                    : event.getJDA().getUserById(msg.getAuthorId());

            Messenger.log(
                    server,
                    EmbedFactory.log(
                            "Nachricht gelöscht von " + deleter.getName(),
                            deleter.getEffectiveAvatarUrl(),
                            Messages.LOG_MESSAGE_DELETE,
                            deleter.getAsMention(),
                            author,
                            event.getChannel().getAsMention(),
                            msg.getContent()));
        }
    }

    @Override
    public void onGenericMessage(GenericMessageEvent event) {

        if (!event.isFromGuild()) return;
        long channelId = event.getChannel().getIdLong();
        Server server = Server.servers.get(event.getGuild().getIdLong());

        try {
            if (server.getId(Server.IdKeys.BUMP_CHANNEL) == channelId) {
                Message message = event.getChannel()
                        .retrieveMessageById(event.getMessageId())
                        .complete();
                if (message.getAuthor().isBot()
                        && message.getEmbeds().size() > 0
                        && message.getEmbeds().get(0).getDescription() != null
                        && message.getEmbeds().get(0).getDescription().startsWith("Bump erfolgreich!")) {
                    server.setBumpCooldown(new Cooldown(Cooldown.Type.BUMP_REMINDER));
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static class MessageFilter {

        private final Message message;
        private final User user;
        private int mediaAmount;
        private boolean succeeded = false;
        private boolean autobuy = false;

        private final Server server;

        public MessageFilter(Message message, User user, Server server) {
            this.message = message;
            this.user = user;
            this.server = server;
        }

        public MessageFilter filter() {
            List<String> current = mediaUrls(message);
            MessageLog previous = MessageLog.messages.get(message.getIdLong());
            mediaAmount = countNewMedia(current, previous == null ? List.of() : previous.mediaUrls);
            if (mediaAmount == 0) {
                succeeded = true;
                return this;
            }

            synchronized (server) {
                ImageLicense license = new ImageLicense();
                int available = Math.min(user.getItemAmount(license), mediaAmount);
                int missing = mediaAmount - available;
                double price = missing
                        * ImageLicense.class.getAnnotation(ItemProperties.class).shopPrice();
                if (user.getBalance() < price) return this;
                if (available > 0) user.removeItemFromInventory(license, available);
                if (missing > 0) user.setBalance(user.getBalance() - price);
                autobuy = missing > 0;
                succeeded = true;
            }
            return this;
        }

        static int countNewMedia(List<String> current, List<String> previous) {
            var unmatched = new ArrayList<>(current);
            previous.forEach(unmatched::remove);
            return unmatched.size();
        }

        private static List<String> mediaUrls(Message message) {
            var urls = getURLs(message.getContentRaw());
            message.getAttachments().forEach(attachment -> urls.add(attachment.getUrl()));
            return urls;
        }

        public static List<String> getURLs(String messageContent) {
            List<String> urlList = new ArrayList<>();

            for (String s : messageContent.split("[\\n\\s]")) {
                URL url = null;
                try {
                    url = new URL(s);
                } catch (Exception ignored) {
                }
                if (url != null) urlList.add(url.toString());
            }
            return urlList;
        }

        public boolean isSucceeded() {
            return succeeded;
        }

        public boolean isAutobuy() {
            return autobuy;
        }
    }

    public static class MessageLog {

        private static final Map<Long, MessageLog> messages = new java.util.concurrent.ConcurrentHashMap<>();

        private final long authorId;
        private final transient List<String> mediaUrls;
        private String content;

        public MessageLog(Message message) {
            this.authorId = message.getAuthor().getIdLong();
            this.mediaUrls = MessageFilter.mediaUrls(message);
            this.content = message.getContentRaw().isBlank()
                    ? "[Nachricht leer]"
                    : "\" %s \"".formatted(message.getContentRaw());

            if (!message.getAttachments().isEmpty()) {
                content = content.concat("\n**__Anhänge__**:");
                for (Message.Attachment attachment : message.getAttachments()) {
                    if (attachment.isImage() || attachment.isVideo()) {
                        content = content.concat("\n[[Anhangslink]]( " + attachment.getUrl() + " )");
                    }
                }
            }
        }

        public static void log(Message message) {

            MessageLog log = new MessageLog(message);

            messages.put(message.getIdLong(), log);
        }

        public static Map<Long, MessageLog> snapshot() {
            return Map.copyOf(messages);
        }

        public static void acknowledge(Map<Long, MessageLog> saved) {
            saved.forEach((id, log) -> messages.remove(id, log));
        }

        public long getAuthorId() {
            return authorId;
        }

        public String getContent() {
            return content;
        }
    }
}
