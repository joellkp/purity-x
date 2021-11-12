package io.listeners;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class NewUserListener extends ListenerAdapter {

    private final EmbedFactory ef = new EmbedFactory();

    @Override
    public void onGuildMemberJoin( GuildMemberJoinEvent e ) {

        long userId = e.getUser().getIdLong();
        Server server = Server.servers.get(e.getGuild().getIdLong());

        if( !server.getUsers().containsKey(userId)) {

            User user = new User(userId);
            server.getUsers().put(userId, user);

            e.getJDA().getTextChannelById( server.getWelcomeChannelId() ).sendMessageEmbeds( ef.embedWelcomeMessage( e.getUser() ) ).queue();
        } else {
            e.getJDA().getTextChannelById( server.getWelcomeChannelId() ).sendMessageEmbeds( ef.embedReturnMessage( e.getUser() ) ).queue();
        }
    }
}
