package io.db;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import io.messenger.Messages;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.Map;
import lang.Clan;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.items.valuable_items.Metal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DataManagerTest {
    @TempDir
    Path temp;

    @BeforeAll
    static void enableInventory() {
        ItemHandler.updateItemList();
    }

    @Test
    void purchasesAndSalesPreserveTheLedgerInEachSnapshot() throws Exception {
        Server guild = new Server(42);
        User member = new User(7);
        guild.getUsers().put(7L, member);
        member.setBalance(20);
        var executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        try {
            var trades = executor.submit(() -> {
                for (int i = 0; i < 200; i++) {
                    assertTrue(guild.buyItem(member, new Metal(), 2, 10));
                    assertTrue(guild.sellItem(member, new Metal(), 2, 10));
                }
            });
            for (int i = 0; i < 20; i++) {
                Path file = temp.resolve("guild.json");
                DataManager.storeServer(file, guild);
                User saved =
                        DataManager.loadServerFromFile(file.toFile()).getUsers().get(7L);
                assertEquals(20, saved.getBalance() + 5 * saved.getItemAmount(new Metal()));
            }
            trades.get();
            assertFalse(guild.buyItem(member, new Metal(), 5, 25));
            assertFalse(guild.sellItem(member, new Metal(), 1, 5));
            assertEquals(20, member.getBalance());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void incompleteButParsableSavesAreRejected() throws IOException {
        Path file = temp.resolve("state.json");
        for (String invalid : java.util.List.of(
                "{\"server_id\":42}",
                "{\"server_id\":42,\"users\":null}",
                "{\"server_id\":42,\"users\":{\"7\":{\"user_id\":8}}}")) {
            Files.writeString(file, invalid);
            assertThrows(IOException.class, () -> DataManager.loadServerFromFile(file.toFile()));
            assertEquals(invalid, Files.readString(file));
        }
    }

    @Test
    void transfersAndSnapshotsConserveTotalBalance() throws Exception {
        Server guild = new Server(42);
        User a = new User(7), b = new User(8);
        guild.getUsers().put(7L, a);
        guild.getUsers().put(8L, b);
        a.setBalance(1000);
        b.setBalance(1000);
        var executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        try {
            var moves = executor.submit(() -> {
                for (int i = 0; i < 1000; i++) {
                    assertTrue(guild.transferBalance(a, b, 1));
                    assertTrue(guild.transferBalance(b, a, 1));
                }
            });
            for (int i = 0; i < 10; i++) {
                Path file = temp.resolve("state.json");
                DataManager.storeServer(file, guild);
                Server copy = DataManager.loadServerFromFile(file.toFile());
                assertEquals(
                        2000,
                        copy.getUsers().get(7L).getBalance()
                                + copy.getUsers().get(8L).getBalance());
            }
            moves.get();
            assertFalse(guild.transferBalance(a, b, 2001));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void roundTripsGuildDataUsingOriginalWireNames() throws IOException {
        Server guild = new Server(42);
        User member = new User(7);
        member.setBirthday(OffsetDateTime.parse("2000-01-02T03:04:05Z"));
        member.addItemToInventory(new Metal(), 4);
        guild.getUsers().put(7L, member);
        guild.getClans().put("Team", new Clan("Team", 7));

        Path file = temp.resolve("server/42.json");
        DataManager.write(file, guild);
        assertEquals(
                42,
                JsonParser.parseString(Files.readString(file))
                        .getAsJsonObject()
                        .get("server_id")
                        .getAsLong());
        Server copy = DataManager.loadServerFromFile(file.toFile());
        assertEquals(4, copy.getUsers().get(7L).getItemAmount(new Metal()));
        assertEquals(member.getBirthday(), copy.getUsers().get(7L).getBirthday());
        assertEquals(
                Clan.ClanRoles.OWNER,
                copy.getClans().get("Team").getClanMemberMap().get(7L));
    }

    @Test
    void corruptSaveDoesNotGetReplaced() throws IOException {
        Path file = temp.resolve("broken.json");
        Files.writeString(file, "{broken");
        assertThrows(IOException.class, () -> DataManager.loadServerFromFile(file.toFile()));
        assertEquals("{broken", Files.readString(file));
        Files.writeString(file, "null");
        assertThrows(IOException.class, () -> DataManager.loadServerFromFile(file.toFile()));
    }

    @Test
    void failedSerializationPreservesPreviousBytes() throws IOException {
        Path file = temp.resolve("state.json");
        DataManager.write(file, Map.of("ok", true));
        byte[] previous = Files.readAllBytes(file);
        assertThrows(IllegalArgumentException.class, () -> DataManager.write(file, Double.NaN));
        assertArrayEquals(previous, Files.readAllBytes(file));
        try (var files = Files.list(temp)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void inventoryReaderIgnoresAdditiveFieldsAndRejectsUnknownItems() throws IOException {
        Path file = temp.resolve("item.json");
        Files.writeString(file, """
                {"extra":[1,2],"amount":6,"item_name":"Metal"}
                """);
        assertEquals(6, DataManager.read(file, Item.class).getAmount());
        Files.writeString(file, """
                {"item_name":"does-not-exist","amount":6}
                """);
        assertThrows(IOException.class, () -> DataManager.read(file, Item.class));
    }

    @Test
    void clanMembersCanBeReorderedAndExtended() throws IOException {
        Path file = temp.resolve("clan.json");
        Files.writeString(
                file,
                """
                {"clan_member":[{"clan_role":"OWNER","extra":{},"user_id":9}],"name":"Team"}
                """);
        assertEquals(
                Clan.ClanRoles.OWNER,
                DataManager.read(file, Clan.class).getClanMemberMap().get(9L));
        Files.writeString(file, """
                {"clan_member":[false]}
                """);
        assertThrows(IOException.class, () -> DataManager.read(file, Clan.class));
    }

    @Test
    void presentationDefaultsWorkWithoutGuildOrCredentials() {
        assertFalse(Messages.CANCEL.getMessage().isBlank());
        assertFalse(Messages.Random.PIN.getMessage().isBlank());
        assertFalse(Item.emoji(Metal.class).isBlank());
        assertNull(Item.imageUrl(Metal.class));
        assertThrows(IllegalArgumentException.class, () -> PurityBot.main(new String[0]));
    }
}
