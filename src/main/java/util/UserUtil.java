package util;


import constants.Constants;
import lang.User;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;

import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

    public static String getEuropeanDate(OffsetDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return date.format(formatter);
    }

    public static String getEuropeanDateTime(OffsetDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        return date.format(formatter);
    }

    public static String getEuropeanDayMonth(OffsetDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM");
        return date.format(formatter);
    }

    public static String getBirthdayString(OffsetDateTime date) {
        return date.getDayOfMonth() + ". " + date.getMonth().getDisplayName(TextStyle.FULL, Locale.GERMAN);
    }
}
