package io.messenger;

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

import java.util.Collection;

public class Messenger {

    public static void respond(Command command) {
        command.getEvent().replyEmbeds(command.getResponse()).queue();
    }

    public static void respond(SlashCommandEvent event, MessageEmbed embed) {
        event.replyEmbeds(embed).queue();
    }

    public static void respond(Executable executable, SlashCommandEvent event, MessageEmbed embed) {
        event.replyEmbeds(embed).queue((reply) -> {
            executable.setSession(new Session(event.getUser().getIdLong(), event, executable, null, event.getTextChannel().getIdLong(), SessionResponseType.MESSAGE));
        });
    }

    public static void respond(Executable executable, SlashCommandEvent event, MessageEmbed embed, ActionRow actionRow, SessionResponseType type) {
        event.replyEmbeds(embed).addActionRows(actionRow).queue((reply) -> {
            long interactionId = reply.getInteraction().getIdLong();
            executable.setSession(new Session(event.getUser().getIdLong(), event, executable, interactionId, null, type));
        });
    }

    public static void respond(Executable executable, SlashCommandEvent event, MessageEmbed embed, Collection<ActionRow> actionRows, SessionResponseType type, SessionResponseType... types) {
        event.replyEmbeds(embed).addActionRows(actionRows).queue((reply) -> {
            long interactionId = reply.getInteraction().getIdLong();
            executable.setSession(new Session(event.getUser().getIdLong(), event, executable, interactionId, null, type, types));
        });
    }

    public static void respond(Executable executable, SlashCommandEvent event, MessageEmbed embed, User user, boolean overwriteSession, ActionRow actionRow, SessionResponseType type, SessionResponseType... types) {
        event.replyEmbeds(embed).addActionRows(actionRow).setContent(user.getAsMention()).queue((reply) -> {
            long interactionId = reply.getInteraction().getIdLong();
            executable.setSession(new Session(user.getIdLong(), event, executable, interactionId, null, overwriteSession, type, types));
        });
    }

    public static void edit(ComponentInteraction interaction, MessageEmbed embed, ActionRow actionRow) {
        interaction.editMessageEmbeds(embed).setActionRows(actionRow).queue();
    }

    public static void edit(Executable executable, ComponentInteraction interaction, MessageEmbed embed, SessionState state, Collection<ActionRow> actionRows, SessionResponseType type, SessionResponseType... types) {
        interaction.editMessageEmbeds(embed).setActionRows(actionRows).queue((reply) -> {
            executable.getSession().update(state, null, null, type, types);
        });
    }

    public static void repost(MessageChannel channel, MessageEmbed embed, Message message) {
        MessageAction action = channel.sendMessageEmbeds(embed);
        try {
            for(Message.Attachment attachment : message.getAttachments()) {
                action.addFile(attachment.downloadToFile().get());
            }
        } catch (Exception ignored) {}

        action.queue();
    }

}
