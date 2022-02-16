package lang.executable.cooldown;

import io.messenger.EmbedFactory;
import io.messenger.EventMessages;
import io.messenger.Messenger;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Permissions;
import lang.executable.item.items.functional_items.ImageLicenseBox;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.functional_items.PinBox;
import lang.executable.item.items.functional_items.XpBoost;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;

import java.time.Duration;
import java.util.Map;

public class CooldownChecker {

    private Server server;

    public CooldownChecker(Server server) {
        this.server = server;
    }

    public void checkCooldowns(User user) {
        Map<CooldownType, Cooldown> cooldowns = user.getCooldowns();

        if(cooldowns.containsKey(CooldownType.VOICE_XP) && cooldowns.get(CooldownType.VOICE_XP).expired()) {
            server.getXpManager().manageVoice(user);
        }
        if(cooldowns.containsKey(CooldownType.XP_BOOST) && cooldowns.get(CooldownType.XP_BOOST).expired()) {
            cooldowns.remove(CooldownType.XP_BOOST);
            user.setXpMultiplier(user.getXpMultiplier() / 1.5);
        }
        if(cooldowns.containsKey(CooldownType.IMAGE_PERMISSION) && cooldowns.get(CooldownType.IMAGE_PERMISSION).expired()) {
            cooldowns.remove(CooldownType.IMAGE_PERMISSION);
        }
        if(user.getBadReputationLevel() > 0 && cooldowns.get(CooldownType.BAD_REP).expired()) {
            cooldowns.remove(CooldownType.BAD_REP);
            user.setBadReputationLevel(0);
        }
        if(cooldowns.containsKey(CooldownType.BOOST) && cooldowns.get(CooldownType.BOOST).expired()) {
            Member member = PurityBot.jda.getGuildById(server.getServerId()).retrieveMemberById(user.getUserId()).complete();
            Messenger.postEvent(true, member.getAsMention(), server, EmbedFactory.event("28 Tage lang geboostet", null, null, EventMessages.BOOSTER28, member.getAsMention()));
            cooldowns.get(CooldownType.BOOST).extend(Duration.ofDays(30));
            user.addItemToInventory(new PinBox(), 1);
            user.addItemToInventory(new ImageLicenseBox(), 1);
            user.addItemToInventory(new XpBoost(), 3);
            user.addItemToInventory(new Lootbox(), 10);
        }
        if(cooldowns.containsKey(CooldownType.MUTE) && cooldowns.get(CooldownType.MUTE).expired()) {
            cooldowns.remove(CooldownType.MUTE);
            if(!user.getPermissions().contains(Permissions.USER)) {
                user.addPermission(Permissions.USER);
            }
            Role muteRole = PurityBot.jda.getGuildById(server.getServerId()).getRoleById(server.getMuteRoleId());
            PurityBot.jda.getGuildById(server.getServerId()).removeRoleFromMember(user.getUserId(), muteRole).queue();
        }
        if(cooldowns.containsKey(CooldownType.VC_MUTE) && cooldowns.get(CooldownType.VC_MUTE).expired()) {
            cooldowns.remove(CooldownType.VC_MUTE);
            if(PurityBot.jda.getGuildById(server.getServerId()).retrieveMemberById(user.getUserId()).complete().getVoiceState().inAudioChannel()) {
                PurityBot.jda.getGuildById(server.getServerId()).retrieveMemberById(user.getUserId()).complete().mute(false).complete();
            }
        }
        if(cooldowns.containsKey(CooldownType.TEMPBAN) && cooldowns.get(CooldownType.TEMPBAN).expired()) {
            PurityBot.jda.getGuildById(server.getServerId()).unban(String.valueOf(user.getUserId())).queue();
            user.setBanned(false);
            cooldowns.remove(CooldownType.TEMPBAN);
        }
    }

}
