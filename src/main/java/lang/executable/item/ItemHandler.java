package lang.executable.item;

import lang.Server;
import lang.User;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.clan_items.QuarterExpansion;
import lang.executable.item.items.clan_items.QuarterLicense;
import lang.executable.item.items.functional_items.*;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ColorChooser3;
import lang.executable.item.items.self_items.ProfileBorder;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Key;
import lang.executable.item.items.valuable_items.Metal;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

import java.util.ArrayList;
import java.util.List;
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
    }

    public static void updateItemList() {

        for(ItemFactory item : itemList) {

            String name = item.getClass().getAnnotation(ItemProperties.class).name().toLowerCase();
            String[] aliases = item.getClass().getAnnotation(ItemProperties.class).alias();

            itemMap.put(name, item);
            if(aliases != null) {
                for(String a : aliases) {
                    itemMap.put(a, item);
                }
            }
        }
    }

    public static void useItem(SlashCommandEvent event, String itemName) {

        long serverId = event.getGuild().getIdLong();
        User user = Server.servers.get(serverId).getUsers().get(event.getUser().getIdLong());

        if(checkIfItemOwned(serverId, user.getUserId(), itemName)) {
            Item item = itemMap.get(itemName).newInstance(event);

            if(item.isEligible() && item.use()) {
                item.reply();
                user.removeItemFromInventory(item, 1);
            }
        } else {
            event.reply("Hinweis 255").queue();
        }
    }

    public static Item makeItem(String itemName) {
        return itemMap.get(itemName.toLowerCase()).newInstance();
    }

    public static boolean itemExists(String itemName) {
        return itemMap.containsKey(itemName);
    }

    public static boolean checkIfItemOwned(long serverId, long userId, String itemName) {
        User user = Server.servers.get(serverId).getUsers().get(userId);
        Class cls = makeItem(itemName).getClass();

        for(Item i : user.getInventory()) {
            if(i.getClass().equals(cls)) {
                return true;
            }
        }
        return false;

    }
}
