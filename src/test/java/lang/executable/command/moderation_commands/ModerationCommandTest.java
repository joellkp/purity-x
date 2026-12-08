package lang.executable.command.moderation_commands;

import lang.User;
import lang.time.Cooldown;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import static org.junit.jupiter.api.Assertions.*;

class ModerationCommandTest {
    @Test
    void confirmedBanUpdatesStateAndRecordsSuccessOnlyAfterReceipt() {
        var receipt = new CompletableFuture<Void>();
        var member = new User(7);
        var notifications = new ArrayList<String>();
        ModerationCommand.afterConfirmation(() -> receipt, () -> {
            BanCommand.recordBan(member, Duration.ofHours(2));
            return "banned";
        }, msg -> notifications.add("reply " + msg), msg -> notifications.add("log " + msg),
                () -> notifications.add("direct message"), () -> notifications.add("rejected"));
        assertFalse(member.isBanned());
        assertTrue(notifications.isEmpty());
        receipt.complete(null);
        assertTrue(member.isBanned());
        assertTrue(member.getCooldowns().containsKey(Cooldown.Type.TEMPBAN));
        assertEquals(List.of("reply banned", "log banned", "direct message"), notifications);
    }

    @Test
    void rejectionAndUnavailableRequestLeaveLocalStateIntact() {
        var member = new User(7);
        var notifications = new ArrayList<String>();
        java.util.function.Supplier<String> confirmed = () -> {
            BanCommand.recordBan(member, null);
            return "banned";
        };
        Runnable rejected = () -> notifications.add("rejected");
        java.util.function.Consumer<String> unexpected = message -> fail("Unexpected success notification");
        Runnable unexpectedDm = () -> fail("Unexpected DM");
        ModerationCommand.afterConfirmation(() -> CompletableFuture.failedFuture(new IllegalStateException()), confirmed,
                unexpected, unexpected, unexpectedDm, rejected);
        ModerationCommand.afterConfirmation(() -> { throw new IllegalStateException(); }, confirmed, unexpected, unexpected, unexpectedDm, rejected);
        assertFalse(member.isBanned());
        assertFalse(member.getCooldowns().containsKey(Cooldown.Type.TEMPBAN));
        assertEquals(List.of("rejected", "rejected"), notifications);
    }

    @Test
    void kickReceiptControlsBothModeratorReplyAndLog() {
        var events = new ArrayList<String>();
        var receipt = new CompletableFuture<Void>();
        ModerationCommand.afterConfirmation(() -> receipt, () -> "kicked", msg -> events.add("reply " + msg),
                msg -> events.add("log " + msg), () -> events.add("direct message"), () -> events.add("rejected"));
        assertTrue(events.isEmpty());
        receipt.complete(null);
        assertEquals(List.of("reply kicked", "log kicked", "direct message"), events);
    }
}
