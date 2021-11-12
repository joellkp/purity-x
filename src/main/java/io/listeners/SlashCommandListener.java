package io.listeners;

import lang.PurityBot;
import lang.Server;
import lang.executable.command.CommandHandler;
import net.dv8tion.jda.api.entities.ChannelType;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class SlashCommandListener extends ListenerAdapter {

    private final CommandHandler commandHandler = new CommandHandler();

    @Override
    public void onSlashCommand(SlashCommandEvent e) {

        PurityBot.jda = e.getJDA();

        if(e.getChannelType().equals(ChannelType.TEXT)) {
            Server server = Server.servers.get(e.getGuild().getIdLong());
            if(server.getBotChannelIds().contains(e.getChannel().getIdLong())) {
                commandHandler.handleSlashCommand(e);
            }
        }

    }
}
