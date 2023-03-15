package io.db;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import constants.Constants;
import io.listeners.MessageListener;
import lang.Clan;
import lang.PurityBot;
import lang.Server;
import lang.executable.item.Item;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

public class DataManager {

    public static FileReader reader;
    public static FileWriter writer;

    public synchronized static void createBackup() throws IOException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd_MM_yyyy_HH_mm_ss");
        String now = OffsetDateTime.now().format(formatter);

        File source = new File(Constants.PATH);
        new File(Constants.BACKUP_PATH + now).mkdirs();
        File destination = new File(Constants.BACKUP_PATH + now);

        FileUtils.copyDirectory(source, destination);

        System.out.println("Hinweis 13" + OffsetDateTime.now());
    }

    public synchronized static void updateData() {
        for (Server server : Server.servers.values()) {
            try {
                Thread.sleep(100);
                storeServer(server);
            } catch(Exception e) {
                e.printStackTrace();
            }
        }
        storeStats();
         
    }

    public synchronized static PurityBot.Stats loadStats() {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .create();
        try {
            reader = new FileReader(Constants.PATH + "stats.json");

            PurityBot.Stats stats = gson.fromJson(reader, PurityBot.Stats.class);

            reader.close();
            return stats;
        } catch(Exception e) {
            e.printStackTrace();
            return new PurityBot.Stats();
        }
    }


    public synchronized static Server loadServer(Long serverId) {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .registerTypeAdapter(Item.class, new Item.ItemAdapter())
                .registerTypeAdapter(Clan.class, new Clan.ClanAdapter())
                .create();
        try {
            reader = new FileReader(Constants.PATH + "server/" + serverId + ".json");

            Server server = gson.fromJson(reader, Server.class);
            reader.close();
            return server;
        } catch(Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    























    public synchronized static void storeServer(Server server) {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .registerTypeAdapter(Item.class, new Item.ItemAdapter())
                .registerTypeAdapter(Clan.class, new Clan.ClanAdapter())
                .create();
        try {

            writer = new FileWriter(Constants.PATH + "server/" + server.getServerId() + ".json");

            gson.toJson(server, writer);
            writer.close();
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized static void storeStats() {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .create();
        try {
            writer = new FileWriter(Constants.PATH + "stats.json");

            gson.toJson(PurityBot.stats, writer);
            writer.close();
        } catch(IOException e) {
            e.printStackTrace();
        }
    }


    public synchronized static void storeMessages() {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .registerTypeAdapter(Item.class, new Item.ItemAdapter())
                .registerTypeAdapter(Clan.class, new Clan.ClanAdapter())
                .create();
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd_MM_yyyy");
            String now = OffsetDateTime.now().format(formatter);

            writer = new FileWriter(Constants.PATH + "messages/logs" + now + ".json");

            MessageListener.MessageLog.pause();
            gson.toJson(MessageListener.MessageLog.messages, writer);
            writer.close();
            MessageListener.MessageLog.messages = new HashMap<>();
            MessageListener.MessageLog.resume();
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized static Server loadServerFromFile(File file) {
        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .setPrettyPrinting()
                .registerTypeAdapter(Item.class, new Item.ItemAdapter())
                .registerTypeAdapter(Clan.class, new Clan.ClanAdapter())
                .create();
        try {
            reader = new FileReader(file.getAbsolutePath());

            Server server = gson.fromJson(reader, Server.class);
            reader.close();
            return server;
        } catch(IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
