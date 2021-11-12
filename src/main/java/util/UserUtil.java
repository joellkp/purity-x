package util;


import constants.Constants;
import lang.User;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;

import java.util.ArrayList;
import java.util.List;

public class UserUtil {

    public static String convertInventoryToString(List<Item> inventory, String separator) {

        String n = "";

        for(Item i : inventory) {
            n = n + i.getAmount() + "_" + i.getClass().getAnnotation(ItemProperties.class).name() + separator;
        }

        return n;
    }

    public static List<Item> convertStringToInventory(String string, String separator) {

        List<Item> inventory = new ArrayList<>();

        for(String s : string.split(separator)) {
            Item item = ItemHandler.makeItem(s.split("_")[1]);
            item.setAmount(Integer.parseInt(s.split("_")[0]));

            inventory.add(item);
        }
        return inventory;

    }

    public static Double getTotalXpAmount(User user) {
        int level = user.getLevel();
        double totalXp = user.getXpAmount();

        while(level > 0) {
            totalXp += Constants.XP_REQUIRED_LEVEL_UP.get(level);
            level--;
        }
        return totalXp;
    }

    public static Double getTotalXpAmountBad(User user) {
        int level = user.getLevel();
        double totalXp = user.getXpAmount();

        while(level > user.getBadReputationLevel()) {
            totalXp += Constants.XP_REQUIRED_LEVEL_UP.get(level);
            level--;
        }
        return totalXp;
    }
}
