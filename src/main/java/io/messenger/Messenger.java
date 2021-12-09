package io.messenger;

import lang.PurityBot;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import lang.executable.sessions.SessionState;
import net.dv8tion.jda.api.entities.*;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.ComponentInteraction;
import net.dv8tion.jda.api.requests.restaction.MessageAction;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyAction;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Messenger {

    public static void respond(Command command) {
        command.getEvent().replyEmbeds(command.getResponse()).setEphemeral(true).queue();
    }

    public static ReplyAction respondWithoutQueue(SlashCommandEvent event, MessageEmbed embed) {
        return event.replyEmbeds(embed);
    }

    public static void respond(SlashCommandEvent event, MessageEmbed embed, boolean ephemeral) {
        event.replyEmbeds(embed).setEphemeral(ephemeral).queue();
    }

    public static Session respond(Executable executable, SlashCommandEvent event, Collection<MessageEmbed> embeds) {
        Session session = new Session(event.getUser().getIdLong(), event, executable, null, event.getTextChannel().getIdLong(), SessionResponseType.MESSAGE);
        executable.setSession(session);

        event.replyEmbeds(embeds).queue(session::setHook);

        return session;
    }

    public static Session respond(Executable executable, SlashCommandEvent event, MessageEmbed embed, ActionRow actionRow, SessionResponseType type) {
        Session session = new Session(event.getUser().getIdLong(), event, executable, 0L, null, type);
        executable.setSession(session);

        event.replyEmbeds(embed).addActionRows(actionRow).queue(reply -> {
                    session.setInteractionId(reply.getInteraction().getIdLong());
                    session.setHook(reply);
                }
        );

        return session;
    }

    public static Session respond(Executable executable, SlashCommandEvent event, Collection<MessageEmbed> embeds, Collection<ActionRow> actionRows, SessionResponseType type, SessionResponseType... types) {
        Session session = new Session(event.getUser().getIdLong(), event, executable, 0L, null, type, types);
        executable.setSession(session);

        event.replyEmbeds(embeds).addActionRows(actionRows).queue(reply -> {
                    session.setInteractionId(reply.getInteraction().getIdLong());
                    session.setHook(reply);
                }
        );

        return session;
    }

    public static Session respond(Executable executable, SlashCommandEvent event, MessageEmbed embed, User user, boolean overwriteSession, ActionRow actionRow, SessionResponseType type, SessionResponseType... types) {
        Session session = new Session(user.getIdLong(), event, executable, 0L, null, overwriteSession, type, types);
        executable.setSession(session);

        event.replyEmbeds(embed).addActionRows(actionRow).setContent(user.getAsMention()).queue(reply ->{
                    session.setInteractionId(reply.getInteraction().getIdLong());
                    session.setHook(reply);
                }
        );

        return session;
    }

    public static void edit(ComponentInteraction interaction, MessageEmbed embed, ActionRow actionRow) {
        interaction.editMessageEmbeds(embed).setActionRows(actionRow).queue();
    }

    public static void edit(Executable executable, SessionState state, Collection<MessageEmbed> embeds, Collection<ActionRow> actionRows, SessionResponseType type, SessionResponseType... types) {
        executable.getSession().getHook().editOriginalEmbeds(embeds).setActionRows(actionRows).queue(reply ->
                    executable.getSession().update(state, reply.getInteraction().getIdLong(), null, type, types)
        );
    }

    public static void edit(Executable executable, ComponentInteraction interaction, SessionState state, MessageEmbed embed, Collection<ActionRow> actionRows, SessionResponseType type, SessionResponseType... types) {
        interaction.editMessageEmbeds(embed).setActionRows(actionRows).queue((reply) -> {
            executable.getSession().update(state, null, null, type, types);
        });
    }

    public static void repost(MessageChannel channel, MessageEmbed embed, @Nullable String ping, Message message, @Nullable ActionRow actionRow) {
        MessageAction action = channel.sendMessageEmbeds(embed);
        try {
            for(Message.Attachment attachment : message.getAttachments()) {
                action.addFile(attachment.downloadToFile().get());
            }
        } catch (Exception ignored) {}

        if(actionRow != null) {
            action = action.setActionRows(actionRow);
        }
        if(ping != null) {
            action = action.content(ping);
        }

        action.queue();
    }

    public static void repost(MessageChannel channel, Message message, @Nullable ActionRow row) {
        List<MessageEmbed> embeds = message.getEmbeds();
        List<ActionRow> actionRows = message.getActionRows().isEmpty() ? new ArrayList<>() : new ArrayList<>(List.copyOf(message.getActionRows()));
        if(row != null) {
            actionRows.add(row);
        }
        MessageAction action = channel.sendMessageEmbeds(embeds);
        try {
            for(Message.Attachment attachment : message.getAttachments()) {
                action.addFile(attachment.downloadToFile().get());
            }
        } catch (Exception ignored) {}
        if(!actionRows.isEmpty()) {
            action = action.setActionRows(actionRows);
        }
        action.queue();
    }

    public static void postEvent(boolean ping, @Nullable String mention, Server server, MessageEmbed embed) {
        if(ping) {
            PurityBot.jda.getTextChannelById(server.getEventChannelId()).sendMessageEmbeds(embed).content(mention).queue();
        } else {
            PurityBot.jda.getTextChannelById(server.getEventChannelId()).sendMessageEmbeds(embed).queue();
        }
    }

    public static void log(Server server, MessageEmbed embed) {
        PurityBot.jda.getTextChannelById(server.getLogChannelId()).sendMessageEmbeds(embed).queue();
    }

}
