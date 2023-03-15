package lang.clans;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import constants.Constants;
import io.db.DataManager;
import lang.Clan;
import lang.Server;
import lang.User;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.items.event_items.EventBadge;
import lang.executable.item.items.self_items.ColorChooser1;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;

public class ClanJobsTest {

    @Test
    public void userToJsonTest() {

        ItemHandler.updateItemList();

        User user = new User();
        user.addItemToInventory(new ColorChooser1(), 10);
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .registerTypeAdapter(Item.class, new Item.ItemAdapter())
                .create();
        String userStr = gson.toJson(user);
        System.out.println(userStr);
        User user2 = gson.fromJson(userStr, User.class);
        System.out.println(gson.toJson(user2));

    }

    @Test
    public void clanToJsonTest() {

        Clan clan = new Clan("test", 123456789L);
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .create();
        String clanStr = gson.toJson(clan);
        System.out.println(clanStr);
        Clan clan2 = gson.fromJson(clanStr, Clan.class);
        System.out.println(gson.toJson(clan2));

    }

    @Test
    public void serverToJsonTest() throws IOException {

        ItemHandler.updateItemList();

        Server server = DataManager.loadServer(400121L);
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .registerTypeAdapter(Item.class, new Item.ItemAdapter())
                .create();

        Writer writer = new FileWriter(Constants.PATH + "value_14" + server.getServerId() + ".json");
        gson.toJson(server, writer);
        writer.close();
        Reader reader = new FileReader(Constants.PATH + "value_14" + server.getServerId() + ".json");
        Server server2 = gson.fromJson(reader, Server.class);
        reader.close();
        System.out.println(gson.toJson(server2));

    }

    @Test
    public void testForLoop() {
        System.out.println((Constants.SHOP_ITEM_ORDER.size() + 5) / 6);
    }

    @Test
    public void testEmbedBadgeNames() {
        EventBadge.EventBadge1Christmas2021 christmas2021 = new EventBadge.EventBadge1Christmas2021();

        System.out.println(christmas2021.getClass().getSuperclass().getSimpleName());
    }

    @Test
    public void testEnumMap() {

        EnumMap<Server.IdKeys, List<Long>> idMap = new EnumMap<>(Server.IdKeys.class);
        for(Server.IdKeys key : Server.IdKeys.values()) {
            idMap.put(key, Arrays.asList(0L));
        }
        System.out.println(idMap.size());
    }

    @Test
    public void testSplit() {
        for(int i = 1; i <= 5; i++) {
            System.out.println(i);
        }
    }
}
