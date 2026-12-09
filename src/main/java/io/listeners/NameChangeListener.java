package io.listeners;

import lang.Server;
import lang.User;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateNicknameEvent;
import net.dv8tion.jda.api.events.user.update.UserUpdateNameEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class NameChangeListener extends ListenerAdapter {

    @Override
    public void onGuildMemberUpdateNickname(@NotNull GuildMemberUpdateNicknameEvent event) {

        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());
        user.getPastNames()
                .add((event.getOldNickname() == null) ? event.getUser().getName() : event.getOldNickname());
    }

    @Override
    public void onUserUpdateName(@NotNull UserUpdateNameEvent event) {

        long userId = event.getUser().getIdLong();

        for (var server : Server.servers.values()) {

            if (server.getUsers().containsKey(userId)) {
                Guild guild = event.getJDA().getGuildById(server.getServerId());
                Member member = guild.retrieveMemberById(userId).complete();
                if (member.getNickname() == null) {
                    User user = server.getUsers().get(userId);
                    user.getPastNames().add(event.getOldName());
                }
            }
        }
    }
}
