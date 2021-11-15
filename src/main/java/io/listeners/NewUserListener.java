package io.listeners;

import io.messenger.EmbedFactoryOld;
import lang.Server;
import lang.User;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class NewUserListener extends ListenerAdapter {

    @Override
    public void onGuildMemberJoin( GuildMemberJoinEvent e ) {

        long userId = e.getUser().getIdLong();
        Server server = Server.servers.get(e.getGuild().getIdLong());

        if(!server.getUsers().containsKey(userId)) {

            User user = new User(userId);
            server.getUsers().put(userId, user);

            e.getJDA().getTextChannelById(server.getWelcomeChannelId()).sendMessageEmbeds(EmbedFactoryOld.embedWelcomeMessage(e.getUser())).queue();

        } else {

            e.getJDA().getTextChannelById(server.getWelcomeChannelId()).sendMessageEmbeds(EmbedFactoryOld.embedReturnMessage(e.getUser())).queue();

        }
    }
}
