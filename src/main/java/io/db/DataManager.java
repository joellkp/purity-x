package io.db;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import constants.BotConfig;
import io.listeners.MessageListener.MessageLog;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import lang.Clan;
import lang.PurityBot;
import lang.Server;
import lang.executable.item.Item;
import org.apache.commons.io.FileUtils;

public final class DataManager {
    private static final Gson JSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .setPrettyPrinting()
            .registerTypeAdapter(Item.class, new Item.ItemAdapter())
            .registerTypeAdapter(Clan.class, new Clan.ClanAdapter())
            .create();

    private DataManager() {}

    private static String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "-" + UUID.randomUUID();
    }

    public static synchronized void createBackup() throws IOException {
        Path parent = BotConfig.backupDir();
        Files.createDirectories(parent);
        Path staging = Files.createTempDirectory(parent, ".pending-");
        try {
            FileUtils.copyDirectory(BotConfig.dataDir().toFile(), staging.toFile());
            Files.move(staging, parent.resolve(timestamp()), StandardCopyOption.ATOMIC_MOVE);
        } finally {
            if (Files.exists(staging)) FileUtils.deleteDirectory(staging.toFile());
        }
    }

    static <T> T read(Path file, Class<T> type) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            var document = JsonParser.parseReader(reader);
            if (type == Server.class) {
                if (!document.isJsonObject()) throw new IOException("Expected a guild object");
                var guild = document.getAsJsonObject();
                if (!guild.has("server_id")
                        || !guild.get("server_id").isJsonPrimitive()
                        || !guild.get("server_id").getAsJsonPrimitive().isNumber()
                        || !guild.get("server_id").getAsString().matches("[1-9][0-9]*")
                        || !guild.has("users")
                        || !guild.get("users").isJsonObject()) {
                    throw new IOException("Guild save is missing a valid server ID or member map");
                }
            }
            T result = JSON.fromJson(document, type);
            if (result instanceof Server server) {
                for (var entry : server.getUsers().entrySet()) {
                    if (entry.getKey() <= 0
                            || entry.getValue() == null
                            || entry.getValue().getUserId() != entry.getKey()) {
                        throw new IOException("Guild member ID does not match its stored key");
                    }
                }
            }
            if (result == null) throw new IOException("Empty JSON document");
            return result;
        } catch (RuntimeException e) {
            throw new IOException("Cannot decode " + type.getSimpleName() + " document", e);
        }
    }

    static void write(Path target, Object data) throws IOException {
        Path parent = target.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path staging = Files.createTempFile(parent, ".pending-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(staging, StandardCharsets.UTF_8)) {
                JSON.toJson(data, writer);
            }
            Files.move(staging, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(staging);
        }
    }

    public static synchronized Server loadServer(long id) throws IOException {
        try {
            Server server = read(BotConfig.dataDir().resolve("server/" + id + ".json"), Server.class);
            if (server.getServerId() != id) throw new IOException("Stored guild ID does not match the requested guild");
            return server;
        } catch (NoSuchFileException absent) {
            return new Server(id);
        }
    }

    public static synchronized PurityBot.Stats loadStats() throws IOException {
        try {
            PurityBot.Stats stats = read(BotConfig.dataDir().resolve("stats.json"), PurityBot.Stats.class);
            stats.makeMap();
            return stats;
        } catch (NoSuchFileException absent) {
            return new PurityBot.Stats();
        }
    }

    public static synchronized Server loadServerFromFile(File file) throws IOException {
        return read(file.toPath(), Server.class);
    }

    static void storeServer(Path target, Server server) throws IOException {
        synchronized (server) {
            write(target, server);
        }
    }

    public static synchronized void updateData() throws IOException {
        for (Server server : Server.servers.values()) {
            storeServer(BotConfig.dataDir().resolve("server/" + server.getServerId() + ".json"), server);
        }
        synchronized (PurityBot.stats) {
            write(BotConfig.dataDir().resolve("stats.json"), PurityBot.stats);
        }
    }

    public static synchronized void storeMessages() throws IOException {
        var entries = MessageLog.snapshot();
        if (entries.isEmpty()) return;
        write(BotConfig.dataDir().resolve("messages/logs" + timestamp() + ".json"), entries);
        MessageLog.acknowledge(entries);
    }
}
