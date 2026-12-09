package lang.executable.command.moderation_commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lang.Server;
import lang.User;
import lang.time.Cooldown;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModerationCommandTest {
    private final Server guild = new Server(42);

    @BeforeEach
    void registerGuild() {
        Server.servers.put(guild.getServerId(), guild);
    }

    @AfterEach
    void removeGuild() {
        Server.servers.remove(guild.getServerId());
    }

    @Test
    void confirmedBanUpdatesStateAndRecordsSuccessOnlyAfterReceipt() {
        var receipt = new CompletableFuture<Void>();
        var member = new User(7);
        guild.getUsers().put(member.getUserId(), member);
        var notifications = new ArrayList<String>();
        ModerationCommand.afterConfirmation(
                () -> receipt,
                () -> {
                    BanCommand.recordBan(guild.getServerId(), member.getUserId(), Duration.ofHours(2));
                    return "banned";
                },
                msg -> notifications.add("reply " + msg),
                msg -> notifications.add("log " + msg),
                () -> notifications.add("direct message"),
                () -> notifications.add("rejected"));
        assertFalse(member.isBanned());
        assertTrue(notifications.isEmpty());
        receipt.complete(null);
        assertTrue(member.isBanned());
        assertTrue(member.getCooldowns().containsKey(Cooldown.Type.TEMPBAN));
        assertEquals(List.of("reply banned", "log banned", "direct message"), notifications);
    }

    @Test
    void unknownMemberIsRecordedOnlyOnConfirmation() {
        var pending = new CompletableFuture<Void>();
        var events = new ArrayList<String>();
        ModerationCommand.afterConfirmation(
                () -> pending,
                () -> {
                    BanCommand.recordBan(guild.getServerId(), 8, null);
                    return "banned";
                },
                msg -> events.add("reply " + msg),
                msg -> events.add("log " + msg),
                () -> events.add("direct message"),
                () -> events.add("rejected"));
        assertTrue(guild.getUsers().isEmpty());
        pending.complete(null);
        assertTrue(guild.getUsers().get(8L).isBanned());
        assertFalse(guild.getUsers().get(8L).getCooldowns().containsKey(Cooldown.Type.TEMPBAN));
        assertEquals(List.of("reply banned", "log banned", "direct message"), events);
    }

    @Test
    void receiptCreatesMissingProfileOnCurrentGuildAndCompletesAllNotifications() {
        long target = 8;
        var oldMember = new User(target);
        guild.getUsers().put(target, oldMember);
        var pending = new CompletableFuture<Void>();
        var events = new ArrayList<String>();
        ModerationCommand.afterConfirmation(
                () -> pending,
                () -> {
                    BanCommand.recordBan(guild.getServerId(), target, Duration.ofHours(1));
                    return "banned";
                },
                msg -> events.add("reply " + msg),
                msg -> events.add("log " + msg),
                () -> events.add("direct message"),
                () -> events.add("rejected"));

        var restored = new Server(guild.getServerId());
        Server.servers.replace(guild.getServerId(), restored);
        assertFalse(restored.getUsers().containsKey(target));
        pending.complete(null);

        User recorded = restored.getUsers().get(target);
        assertNotNull(recorded);
        assertTrue(recorded.isBanned());
        assertTrue(recorded.getCooldowns().containsKey(Cooldown.Type.TEMPBAN));
        assertFalse(oldMember.isBanned());
        assertEquals(List.of("reply banned", "log banned", "direct message"), events);
    }

    @Test
    void rejectionAndUnavailableRequestLeaveLocalStateIntact() {
        var member = new User(7);
        guild.getUsers().put(member.getUserId(), member);
        var notifications = new ArrayList<String>();
        java.util.function.Supplier<String> confirmed = () -> {
            BanCommand.recordBan(guild.getServerId(), member.getUserId(), null);
            return "banned";
        };
        Runnable rejected = () -> notifications.add("rejected");
        java.util.function.Consumer<String> unexpected = message -> fail("Unexpected success notification");
        Runnable unexpectedDm = () -> fail("Unexpected DM");
        ModerationCommand.afterConfirmation(
                () -> CompletableFuture.failedFuture(new IllegalStateException()),
                confirmed,
                unexpected,
                unexpected,
                unexpectedDm,
                rejected);
        ModerationCommand.afterConfirmation(
                () -> {
                    throw new IllegalStateException();
                },
                confirmed,
                unexpected,
                unexpected,
                unexpectedDm,
                rejected);
        assertFalse(member.isBanned());
        assertFalse(member.getCooldowns().containsKey(Cooldown.Type.TEMPBAN));
        assertEquals(List.of("rejected", "rejected"), notifications);
    }

    @Test
    void kickReceiptControlsBothModeratorReplyAndLog() {
        var events = new ArrayList<String>();
        var receipt = new CompletableFuture<Void>();
        ModerationCommand.afterConfirmation(
                () -> receipt,
                () -> "kicked",
                msg -> events.add("reply " + msg),
                msg -> events.add("log " + msg),
                () -> events.add("direct message"),
                () -> events.add("rejected"));
        assertTrue(events.isEmpty());
        receipt.complete(null);
        assertEquals(List.of("reply kicked", "log kicked", "direct message"), events);
    }
}
