package util;

import constants.Constants;
import lang.PurityBot;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Icon;
import net.dv8tion.jda.api.entities.emoji.CustomEmoji;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.emoji.EmojiUnion;
import net.dv8tion.jda.api.entities.emoji.RichCustomEmoji;

import javax.annotation.Nullable;
import java.net.URL;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class EmbedUtil {

    public static List<Item> sortItemList(List<Item> items) {
        return items
                .stream()
                .sorted((item1, item2) -> item1.getClass().getAnnotation(ItemProperties.class).name().compareTo(item2.getClass().getAnnotation(ItemProperties.class).name()))
                .collect(Collectors.toList());
    }

    public static String itemsToStringLine(List<Item> items) {
        String s = "";
        for(Item item : items) {
            s = s.concat(", **%d** %s `%s`").formatted(item.getAmount(), item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name());
        }
        return s.substring(2);
    }

    public static String itemsToStringLineWithoutAmount(List<Item> items) {
        String s = "";
        for(Item item : items) {
            s = s.concat(", %s `%s`").formatted(item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name());
        }
        return s.substring(2);
    }

    public static String itemsToStringFormatted(List<Item> items, boolean ignoreBadges) {
        String s = "";
        if(!items.isEmpty()) {
            for(Item item : items) {
                if(!ignoreBadges || !item.getClass().getSuperclass().getSimpleName().equals(EventBadge.class.getSimpleName())) {
                    s = s.concat("\n%s `%s` **x%d**").formatted(item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name(), item.getAmount());
                }
            }
        } else {
            s = " ";
        }
        return s.substring(1);
    }

    public static Emoji emoteCopy(EmojiUnion emoji, @Nullable String name) {
        EmojiUnion emojiU = Emoji.fromFormatted(emoji.getFormatted());
        if(emojiU.getType() == Emoji.Type.UNICODE) {
            return emoji;
        } else {
            return tempEmoteCopy(emojiU.asCustom(), name);
        }
    }

    public static Emoji tempEmoteCopy(CustomEmoji emoji, @Nullable String name) {
        Guild tempServer = PurityBot.jda.getGuildById(Constants.TEMP_SERVER_ID);
        Icon icon = null;
        try {
            icon = Icon.from(new URL(CustomEmoji.ICON_URL.formatted(emoji.getId(), "png")).openStream());
        } catch (Exception ignored) {}
        return tempServer.createEmoji(name == null ? emoji.getName() : name, icon).complete();

    }

    public static Emoji tempEmoteEmbed(EmojiUnion emoji, @Nullable String name) {
        EmojiUnion emojiU = Emoji.fromFormatted(emoji.getFormatted());
        if(emojiU.getType() == Emoji.Type.UNICODE) {
            return emoji;
        } else {
            return tempEmoteEmbed(emojiU.asCustom(), name);
        }
    }

    public static Emoji tempEmoteEmbed(CustomEmoji emoji, @Nullable String name) {
        Guild tempServer = PurityBot.jda.getGuildById(Constants.TEMP_SERVER_ID);
        Icon icon = null;
        try {
            icon = Icon.from(new URL(CustomEmoji.ICON_URL.formatted(emoji.getId(), "png")).openStream());
        } catch (Exception ignored) {}
        RichCustomEmoji tempEmoji = tempServer.createEmoji(name == null ? emoji.getName() : name, icon).complete();
        tempEmoji.delete().queueAfter(5L, TimeUnit.SECONDS);
        return tempEmoji;
    }

    public static Emoji tempEmoteEmbed(String name, Icon icon) {
        Guild tempServer = PurityBot.jda.getGuildById(Constants.TEMP_SERVER_ID);
        RichCustomEmoji tempEmoji = tempServer.createEmoji(name, icon).complete();
        tempServer.delete().queueAfter(5L, TimeUnit.SECONDS);
        return tempEmoji;
    }
}
