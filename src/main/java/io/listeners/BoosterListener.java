package io.listeners;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.self_items.ColorChooser3;
import lang.time.Cooldown;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.UserSnowflake;
import net.dv8tion.jda.api.events.guild.update.GuildUpdateBoostCountEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class BoosterListener extends ListenerAdapter {

    @Override
    public void onGuildUpdateBoostCount(@NotNull GuildUpdateBoostCountEvent event) {
        onBoostUpdate(event.getGuild(), Server.servers.get(event.getGuild().getIdLong()));
    }

    public static void onBoostUpdate(Guild guild, Server server) {
        List<Long> serverBoostIds =
                guild.getBoosters().stream().map(Member::getIdLong).collect(Collectors.toList());

        try {
            for (long id : serverBoostIds) {
                User user = server.getUsers().get(id);
                if (!user.getCooldowns().containsKey(Cooldown.Type.BOOST)) {
                    user.getCooldowns().put(Cooldown.Type.BOOST, new Cooldown(Cooldown.Type.BOOST));
                    user.addItemToInventory(new ColorChooser3(), 1);
                    if (!user.hasBoosted()) {
                        user.setHasBoosted(true);
                        user.addItemToInventory(new Lootbox(), 5);
                    }
                    Member member = guild.retrieveMemberById(id).complete();
                    String mention = member.getAsMention();
                    Messenger.postEvent(
                            user.isPing(),
                            mention,
                            server,
                            EmbedFactory.event(
                                    "Boosting", null, null, Messages.Events.BOOSTER, mention, guild.getBoostCount()));
                    Messenger.log(
                            server,
                            EmbedFactory.log(
                                    "Boost von " + member.getEffectiveName(),
                                    member.getUser().getEffectiveAvatarUrl(),
                                    Messages.LOG_USER_BOOST,
                                    mention));
                }
            }
            for (long id : server.getIds(Server.IdKeys.BOOSTER_MEMBER)) {
                User user = server.getUsers().get(id);
                if (!serverBoostIds.contains(id)) {
                    if (user.getCooldowns().containsKey(Cooldown.Type.BOOST)) {
                        user.getCooldowns().remove(Cooldown.Type.BOOST);
                    }
                    if (user.getItemAmount(new ColorChooser3()) >= 1) {
                        user.removeItemFromInventory(new ColorChooser3(), user.getItemAmount(new ColorChooser3()));
                    }
                    if (server.getRoleMap()
                            .get(Server.IdKeys.ROLE_COLOR_MAP)
                            .containsKey("custom " + user.getUserId())) {
                        if (guild.getRoleById(server.getRoleMap()
                                        .get(Server.IdKeys.ROLE_COLOR_MAP)
                                        .get("custom " + user.getUserId()))
                                != null) {
                            Role roleRemove = guild.getRoleById(server.getRoleMap()
                                    .get(Server.IdKeys.ROLE_COLOR_MAP)
                                    .get("custom " + user.getUserId()));
                            if (guild.getMemberById(id) != null) {
                                guild.removeRoleFromMember(UserSnowflake.fromId(id), roleRemove)
                                        .complete();
                            }
                            roleRemove.delete().queue();
                        }
                        Role roleAdd = guild.getRoleById(server.getRoleMap()
                                .get(Server.IdKeys.ROLE_COLOR_MAP)
                                .get(user.getPreviousColorRole().toString()));
                        if (guild.getMemberById(id) != null) {
                            guild.addRoleToMember(UserSnowflake.fromId(id), roleAdd)
                                    .complete();
                        }
                    }
                    if (guild.getMemberById(id) != null) {
                        Member member = guild.retrieveMemberById(id).complete();
                        Messenger.log(
                                server,
                                EmbedFactory.log(
                                        "Unboost von " + member.getEffectiveName(),
                                        member.getUser().getEffectiveAvatarUrl(),
                                        Messages.LOG_USER_UNBOOST,
                                        member.getAsMention()));
                    } else {
                        Messenger.log(
                                server,
                                EmbedFactory.log(
                                        "Unboost von " + id,
                                        PurityBot.jda.getSelfUser().getEffectiveAvatarUrl(),
                                        Messages.LOG_USER_UNBOOST_DURING_LEAVE,
                                        String.valueOf(id)));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            LinkedList<Long> list = new LinkedList<>(serverBoostIds);
            server.getIdMap().put(Server.IdKeys.BOOSTER_MEMBER, list);
        }
    }
}
