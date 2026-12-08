package lang.executable.item;

import io.messenger.Messenger;
import lang.User;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.items.clan_items.*;
import lang.executable.item.items.event_items.EventBadge;
import lang.executable.item.items.functional_items.*;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ColorChooser3;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Key;
import lang.executable.item.items.valuable_items.Metal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ItemHandler {

    public static List<ItemFactory> itemList = new ArrayList<>();
    public static Map<String, ItemFactory> itemMap = new ConcurrentHashMap<>();

    static {
        itemList.add(new ClanFounder());
        itemList.add(new ColorChooser1());
        itemList.add(new ColorChooser2());
        itemList.add(new ColorChooser3());
        itemList.add(new GoldenPin());
        itemList.add(new ImageLicense());
        itemList.add(new ImageLicenseBox());
        itemList.add(new ImagePermission());
        itemList.add(new Jewelry());
        itemList.add(new Junk());
        itemList.add(new Key());
        itemList.add(new Lootbox());
        itemList.add(new Metal());
        itemList.add(new Pin());
        itemList.add(new PinBox());
        itemList.add(new ProfileBorder());
        itemList.add(new QuarterExpansion());
        itemList.add(new QuarterLicense());
        itemList.add(new Ring());
        itemList.add(new XpBoost());
        itemList.add(new ChristmasGift());
        itemList.add(new EventBadge.EventBadge1Christmas2021());
        itemList.add(new EventBadge.EventBadge2NewYear2022());
        itemList.add(new EventBadge.EventBadge2Halloween2022());
        itemList.add(new EventBadge.EventBadge4Anniv1());
        itemList.add(new FortuneCookie());
        itemList.add(new ClanBanner());
        itemList.add(new ClanTag());
        itemList.add(new Steroids());
        itemList.add(new Pumpkin());
        itemList.add(new AnniversaryOrb());
    }

    public static void updateItemList() {
        for (ItemFactory item : itemList) {
            Class<?> type = item.getClass();
            ItemProperties properties = type.getAnnotation(ItemProperties.class);
            itemMap.put(type.getSimpleName().toLowerCase(Locale.ROOT), item);
            itemMap.put(properties.name().toLowerCase(Locale.ROOT), item);
            for (String alias : properties.alias()) {
                itemMap.put(alias.toLowerCase(Locale.ROOT), item);
            }
        }
    }

    public static void useItem(UseItemCommand command, String itemName, User user) {
        Item item = itemMap.get(itemName).newInstance(command);
        if (!item.isEligible()) {
            Messenger.respond(command.getEvent(), item.getResponse(), true);
            return;
        }
        if (item.use()) {
            user.removeItemFromInventory(item, 1);
        }
    }

    public static Item makeItem(String itemName) {
        return itemMap.get(itemName.toLowerCase(Locale.ROOT)).newInstance();
    }

    public static boolean itemExists(String itemName) {
        return itemName != null && itemMap.containsKey(itemName.toLowerCase(Locale.ROOT));
    }

    public static boolean checkIfItemOwned(String itemName, User user) {
        Class<? extends Item> type = makeItem(itemName).getClass();
        return user.getInventory().stream().anyMatch(item -> item.getClass() == type);
    }
}
