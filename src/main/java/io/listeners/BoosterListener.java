package io.listeners;

import io.messenger.EmbedFactory;
import io.messenger.EventMessages;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.User;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.self_items.ColorChooser3;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.update.GuildUpdateBoostCountEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Collectors;

public class BoosterListener extends ListenerAdapter {

    @Override
    public void onGuildUpdateBoostCount(@NotNull GuildUpdateBoostCountEvent event) {
        onBoostUpdate(event.getGuild(), Server.servers.get(event.getGuild().getIdLong()));
    }

    public static void onBoostUpdate(Guild guild, Server server) {
        List<Long> serverBoostIds = guild.getBoosters().stream().map(Member::getIdLong).collect(Collectors.toList());

        for(long id : serverBoostIds) {
            User user = server.getUsers().get(id);
            if(!user.getCooldowns().containsKey(CooldownType.BOOST)) {
                user.getCooldowns().put(CooldownType.BOOST, new Cooldown(CooldownType.BOOST));
                user.addItemToInventory(new ColorChooser3(), 1);
                if(!user.hasBoosted()) {
                    user.setHasBoosted(true);
                    user.addItemToInventory(new Lootbox(), 5);
                }
                Member member = guild.retrieveMemberById(id).complete();
                String mention = member.getAsMention();
                Messenger.postEvent(user.isPing(), mention, server, EmbedFactory.event("Boosting", null, null, EventMessages.BOOSTER, mention, guild.getBoostCount()));
                Messenger.log(server, EmbedFactory.log("Boost von " + member.getEffectiveName(), member.getUser().getEffectiveAvatarUrl(), Messages.LOG_USER_BOOST, mention));
            }
        }
        for(long id : server.getBoosterIds()) {
            User user = server.getUsers().get(id);
            if(!serverBoostIds.contains(id)) {
                if(user.getCooldowns().containsKey(CooldownType.BOOST)) {
                    user.getCooldowns().remove(CooldownType.BOOST);
                }
                if(user.getItemAmount(new ColorChooser3()) >= 1) {
                    user.removeItemFromInventory(new ColorChooser3(), user.getItemAmount(new ColorChooser3()));
                }
                if(server.getRoleColorMap().containsKey("custom " + user.getUserId())) {
                    Role roleRemove = guild.getRoleById(server.getRoleColorMap().get("custom " + user.getUserId()));
                    Role roleAdd = guild.getRoleById(server.getRoleColorMap().get(user.getPreviousColorRole().toString()));
                    guild.removeRoleFromMember(id, roleRemove).complete();
                    guild.addRoleToMember(id, roleAdd).complete();
                    roleRemove.delete().queue();
                }
                Member member = guild.retrieveMemberById(id).complete();
                Messenger.log(server, EmbedFactory.log("Unboost von " + member.getEffectiveName(), member.getUser().getEffectiveAvatarUrl(), Messages.LOG_USER_UNBOOST, member.getAsMention()));
            }
        }
        server.setBoosterIds(serverBoostIds);
    }
}
