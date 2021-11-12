package io.db;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import constants.Constants;
import lang.Server;
import lang.clans.Clan;
import lang.executable.item.Item;
import org.apache.commons.io.FileUtils;

import java.io.*;
import java.time.OffsetDateTime;

public class DataManager {

    public static FileReader reader;
    public static FileWriter writer;
    public static Gson gson = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .setPrettyPrinting()
            .registerTypeAdapter(Item.class, new Item.ItemAdapter())
            .registerTypeAdapter(Clan.class, new Clan.ClanAdapter())
            .serializeNulls()
            .create();

    public static void createBackup() throws IOException {

        File source = new File(Constants.PATH);
        File destination = new File(Constants.BACKUP_PATH);

        FileUtils.copyDirectory(source, destination);

        System.out.println("Hinweis 13" + OffsetDateTime.now());
    }

    public static void updateData() {
        for (Server server : Server.servers.values()) {
            storeServer(server);
        }
    }

    public static Server loadServer(Long serverId) {
        try {
            reader = new FileReader(Constants.PATH + "value_14" + serverId + ".json");

            Server server = gson.fromJson(reader, Server.class);
            reader.close();
            return server;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void storeServer(Server server) {
        try {
            writer = new FileWriter(Constants.PATH + "value_14" + server.getServerId() + ".json");

            gson.toJson(server, writer);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
