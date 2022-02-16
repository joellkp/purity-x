package util;

import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.event_items.EventBadge;

import java.util.List;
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
        for(Item item : items) {
            if(!ignoreBadges || !item.getClass().getSuperclass().getSimpleName().equals(EventBadge.class.getSimpleName())) {
                s = s.concat("\n%s `%s` **x%d**").formatted(item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name(), item.getAmount());
            }
        }
        return s.substring(1);
    }
}
