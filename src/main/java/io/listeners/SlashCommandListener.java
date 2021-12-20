package io.listeners;

import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.CommandHandler;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class SlashCommandListener extends ListenerAdapter {

    private final CommandHandler commandHandler = new CommandHandler();

    @Override
    public void onSlashCommand(SlashCommandEvent e) {

        PurityBot.jda = e.getJDA();

        Server server = Server.servers.get(e.getGuild().getIdLong());
        User user = server.getUsers().get(e.getUser().getIdLong());

        e.deferReply().queue();

        if(user.getPermissions().contains(Permissions.TEAM) || user.getPermissions().contains(Permissions.OWNER)) {
            commandHandler.handleSlashCommand(e);
        } else if(server.getTicketCategoryId() != 0 && e.getGuild().getCategoryById(server.getTicketCategoryId()).getTextChannels().contains(e.getTextChannel()) && e.getName().equals("close")) {
            commandHandler.handleSlashCommand(e);
        } else if(server.getBotChannelIds().contains(e.getChannel().getIdLong())) {
            commandHandler.handleSlashCommand(e);
        }

    }
}
