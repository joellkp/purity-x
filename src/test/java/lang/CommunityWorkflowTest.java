package lang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.messenger.Messages;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import lang.executable.Executable.Permissions;
import lang.executable.command.CommandHandler;
import lang.executable.command.CommandProperties;
import lang.executable.command.admin_commands.PermissionGiveCommand;
import lang.executable.command.admin_commands.ReloadCommand;
import lang.executable.item.items.functional_items.Lootbox;
import org.junit.jupiter.api.Test;

class CommunityWorkflowTest {
    @Test
    void bothDefaultAndConfiguredTipsUseTheirDeclaredDropBehavior() {
        var guild = new Server(42);
        var member = new User(7);
        guild.getUsers().put(7L, member);
        assertEquals(24, Messages.Random.values().length);
        assertEquals(
                12,
                Arrays.stream(Messages.Random.values())
                        .filter(Messages.Random::isDrop)
                        .count());
        assertEquals("Test message with no emoji or drop marker.", Messages.Random.LOOTBOX_2.getMessage());
        assertEquals("Test tip with the same arbitrary prefix.", Messages.Random.COLOR.getMessage());
        int count = 0;
        for (var tip : Messages.Random.values()) {
            long message = tip.ordinal() + 1L;
            assertFalse(tip.getMessage().isBlank());
            assertEquals(tip.isDrop(), guild.registerChatDrop(tip, message));
            assertEquals(tip.isDrop(), guild.claimChatDrop(message, member));
            assertFalse(guild.claimChatDrop(message, member));
            if (tip.isDrop()) count++;
            assertEquals(count, member.getItemAmount(new Lootbox()));
        }
    }

    @Test
    void simultaneousClaimsAwardOnlyOneLootbox() {
        var guild = new Server(42);
        LongStream.rangeClosed(1, 16).forEach(id -> guild.getUsers().put(id, new User(id)));
        guild.registerChatDrop(Messages.Random.LOOTBOX_1, 100);
        assertEquals(
                1,
                guild.getUsers().values().parallelStream()
                        .filter(user -> guild.claimChatDrop(100, user))
                        .count());
        assertEquals(
                1,
                guild.getUsers().values().stream()
                        .mapToInt(user -> user.getItemAmount(new Lootbox()))
                        .sum());
    }

    @Test
    void slashCommandsAdvertisedByTipsAreRegistered() {
        Set<String> names = CommandHandler.commandList.stream()
                .flatMap(cmd -> Arrays.stream(
                        cmd.getClass().getAnnotation(CommandProperties.class).names()))
                .collect(Collectors.toSet());
        var pattern = Pattern.compile("/([a-z][a-z0-9_-]*)");
        assertTrue(Messages.Random.ADVERTISE.getMessage().contains("/shop"));
        for (var tip : Messages.Random.values()) {
            var matcher = pattern.matcher(tip.getMessage());
            while (matcher.find()) assertTrue(names.contains(matcher.group(1)), tip::name);
        }
    }

    @Test
    void freshGuildBootstrapsFromDiscordOwnershipAndDelegatesOnlyStaffRoles() {
        var guild = new Server(42);
        assertNull(guild.commandMember(9, 7));
        var owner = guild.commandMember(7, 7);
        assertSame(owner, guild.getUsers().get(7L));
        var admin = new User(8);
        var member = new User(9);
        for (var user : List.of(admin, member)) guild.getUsers().put(user.getUserId(), user);
        long ownerId = owner.getUserId();
        var permit = PermissionGiveCommand.class
                .getAnnotation(CommandProperties.class)
                .permissions();
        var reload = ReloadCommand.class.getAnnotation(CommandProperties.class).permissions();
        assertTrue(owner.hasCommandPermission(ownerId, permit));
        assertTrue(owner.hasCommandPermission(ownerId, reload));
        assertFalse(admin.hasCommandPermission(ownerId, permit));
        assertEquals(
                Server.PermissionChange.GRANTED, guild.toggleStaffPermission(ownerId, owner, admin, Permissions.ADMIN));
        assertTrue(admin.hasCommandPermission(ownerId, permit));
        assertFalse(admin.hasCommandPermission(ownerId, reload));
        assertEquals(
                Server.PermissionChange.GRANTED, guild.toggleStaffPermission(ownerId, admin, member, Permissions.TEAM));
        assertTrue(guild.getIds(Server.IdKeys.TEAM_MEMBER).contains(member.getUserId()));
        assertEquals(
                Server.PermissionChange.REVOKED, guild.toggleStaffPermission(ownerId, admin, member, Permissions.TEAM));
        assertFalse(guild.getIds(Server.IdKeys.TEAM_MEMBER).contains(member.getUserId()));
        for (var protectedRole : List.of(Permissions.ADMIN, Permissions.OWNER, Permissions.USER, Permissions.JAILED)) {
            assertEquals(
                    Server.PermissionChange.DENIED, guild.toggleStaffPermission(ownerId, admin, member, protectedRole));
        }
        assertEquals(
                Server.PermissionChange.DENIED, guild.toggleStaffPermission(ownerId, admin, owner, Permissions.ADMIN));
        assertEquals(
                Server.PermissionChange.REVOKED, guild.toggleStaffPermission(ownerId, owner, admin, Permissions.ADMIN));
        assertFalse(admin.hasCommandPermission(ownerId, permit));
        owner.addPermission(Permissions.OWNER);
        assertFalse(owner.hasCommandPermission(admin.getUserId(), reload));
        assertTrue(admin.hasCommandPermission(admin.getUserId(), reload));
    }
}
