package lang.xp;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.EventMessages;
import io.messenger.Messenger;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Permissions;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.clan_items.ClanFounder;
import lang.executable.item.items.functional_items.ImageLicenseBox;
import lang.executable.item.items.functional_items.ImagePermission;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.functional_items.PinBox;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ProfileBorder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class XpManager {

    private Server server;

    public XpManager(Server server) {
        this.server = server;
    }

    public synchronized void manageChat(User user) {
        if(user.getCooldown(CooldownType.CHAT_XP).expired()) {
            user.getCooldowns().put(CooldownType.CHAT_XP, new Cooldown(CooldownType.CHAT_XP));
            addXp(user, Constants.XP_GAIN_AMOUNT);
        }
    }

    public synchronized void manageVoice(User user) {
        Member member = PurityBot.jda.getGuildById(server.getServerId()).retrieveMemberById(user.getUserId()).complete();
        if(user.getCooldown(CooldownType.VOICE_XP).expired() && member.getVoiceState().inVoiceChannel()) {
            if(member.getVoiceState().getChannel().getMembers().size() >= 2) {
                user.setVoiceMinutesCount(user.getVoiceMinutesCount() + 1);
                user.setDailyVoiceMinutesCount(user.getDailyVoiceMinutesCount() + 1);
                if(user.getDailyVoiceMinutesCount() == 30) {
                    user.addItemToInventory(new Lootbox(), 2);
                    Messenger.postEvent(user.isPing(), member.getAsMention(), server, EmbedFactory.event("Hinweis 388", null, null, EventMessages.VOICEMINUTES30, member.getAsMention(), Lootbox.class.getAnnotation(ItemProperties.class).emote()));
                }
                addXp(user, 2 * Constants.XP_GAIN_AMOUNT);
                user.getCooldowns().remove(CooldownType.VOICE_XP);
                user.getCooldowns().put(CooldownType.VOICE_XP, new Cooldown(CooldownType.VOICE_XP));
            } else {
                user.getCooldowns().remove(CooldownType.VOICE_XP);
            }
        }
    }

    public synchronized void addXp(User user, double amount) {
        user.setXpAmount(user.getXpAmount() + amount * user.getXpMultiplier() * Constants.XP_MULTIPLIER);
        checkForLevelUp(user);
    }

    public synchronized void checkForLevelUp(User user) {
        Double requiredXpForLevelUp = Constants.XP_REQUIRED_LEVEL_UP.get(user.getLevel() + 1);
        if(user.getXpAmount() >= requiredXpForLevelUp) {
            removeLevelRoles(user.getUserId());
            addLevel(user);
            giveLevelUpReward(user);
            giveLevelUpRoles(user);
        }
    }

    public synchronized void removeLevelRoles(Long userId) {
        JDA jda = PurityBot.jda;
        List<Long> roleList = jda.getGuildById(server.getServerId()).getMemberById(userId).getRoles().stream().map(Role::getIdLong).collect(Collectors.toList());
        List<Long> serverLevelRoles = new ArrayList<>(server.getRoleLevelMap().values());
        roleList.retainAll(serverLevelRoles);
        for(Long roleId : roleList) {
            Role roleRemove = jda.getGuildById(server.getServerId()).getRoleById(roleId);
            jda.getGuildById(server.getServerId()).removeRoleFromMember(userId, roleRemove).complete();
        }
    }

    public synchronized void addLevel(User user) {
        user.setLevel(user.getLevel() + 1);
        user.setXpAmount(user.getXpAmount() - Constants.XP_REQUIRED_LEVEL_UP.get(user.getLevel()));
    }

    public synchronized void giveLevelUpReward(User user) {
        user.addItemToInventory(new Lootbox(), 1);
        switch (user.getLevel()) {
            case 5 -> user.addItemToInventory(new ColorChooser1(), 1);
            case 10 -> user.addItemToInventory(new PinBox(), 1);
            case 15 -> {
                user.getPermissions().add(Permissions.USERPLUS);
                Guild guild = PurityBot.jda.getGuildById(server.getServerId());
                guild.addRoleToMember(user.getUserId(), guild.getRoleById(server.getUserPlusRoleId())).complete();
            }
            case 20 -> user.addItemToInventory(new ImageLicenseBox(), 1);
            case 25 -> user.addItemToInventory(new ClanFounder(), 1);
            case 30 -> user.addItemToInventory(new ColorChooser2(), 1);
            case 35 -> user.addItemToInventory(new Lootbox(), 14);
            case 40 -> user.addItemToInventory(new ImagePermission(), 1);
            case 45 -> user.addItemToInventory(new Lootbox(), 24);
            case 50 -> user.addItemToInventory(new ProfileBorder(), 1);
        }
        String mention = PurityBot.jda.getGuildById(server.getServerId()).retrieveMemberById(user.getUserId()).complete().getAsMention();
        Messenger.postEvent(user.isPing(), mention, server, EmbedFactory.event("Hinweis 389", null, null, EventMessages.LEVELUP, mention, user.getLevel()));
    }

    public synchronized void giveLevelUpRoles(User user) {
        JDA jda = PurityBot.jda;
        int level = user.getLevel();
        long roleId = server.getRoleLevelMap().get(String.valueOf(level / 5));
        Role roleA = jda.getGuildById(server.getServerId()).getRoleById(roleId);
        jda.getGuildById(server.getServerId()).addRoleToMember(user.getUserId(), roleA).complete();
        long roleIdB = 0;
        switch (level % 5) {
            case 0 -> roleIdB = server.getRoleLevelMap().get("I");
            case 1 -> roleIdB = server.getRoleLevelMap().get("V");
            case 2 -> roleIdB = server.getRoleLevelMap().get("IV");
            case 3 -> roleIdB = server.getRoleLevelMap().get("III");
            case 4 -> roleIdB = server.getRoleLevelMap().get("II");
        }
        Role roleB = jda.getGuildById(server.getServerId()).getRoleById(roleIdB);
        jda.getGuildById(server.getServerId()).addRoleToMember(user.getUserId(), roleB).complete();
    }

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }
}
