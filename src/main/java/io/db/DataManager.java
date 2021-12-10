package io.db;

import com.google.common.reflect.TypeToken;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import constants.Constants;
import io.listeners.MessageListener;
import lang.Server;
import lang.clans.Clan;
import lang.executable.item.Item;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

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
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd_MM_yyyy_HH_mm_ss");
        String now = OffsetDateTime.now().format(formatter);

        File source = new File(Constants.PATH);
        new File(Constants.BACKUP_PATH + now).mkdirs();
        File destination = new File(Constants.BACKUP_PATH + now);

        FileUtils.copyDirectory(source, destination);

        System.out.println("Hinweis 13" + OffsetDateTime.now());
    }

    public static void updateData() {
        for (Server server : Server.servers.values()) {
            try {
                Thread.sleep(150);
                storeServer(server);
                Thread.sleep(200);
            } catch (Exception ignored) {}
        }
        storeMessages();
    }

    public static Server loadServer(Long serverId) {
        try {
            reader = new FileReader(Constants.PATH + "value_14" + serverId + ".json");

            Server server = gson.fromJson(reader, Server.class);
            reader.close();
            return server;
        } catch (Exception ignored) {
            return null;
        }
    }


    public static void loadMessages() {
        try {
            reader = new FileReader(Constants.PATH + "value_349");

            Type type = new TypeToken<HashMap<Long, MessageListener.MessageLog>>(){}.getType();
            HashMap<Long, MessageListener.MessageLog> messages = gson.fromJson(reader, type);
            MessageListener.messages = messages;
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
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

    public static void storeMessages() {
        try {
            writer = new FileWriter(Constants.PATH + "value_349");

            MessageListener.pause();
            gson.toJson(MessageListener.messages, writer);
            writer.close();
            MessageListener.resume();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Server loadServerFromFile(File file) {
        try {
            reader = new FileReader(file.getAbsolutePath());

            Server server = gson.fromJson(reader, Server.class);
            reader.close();
            return server;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
