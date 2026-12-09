package io.messenger;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import javax.annotation.Nullable;
import lang.PurityBot;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.time.Session;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.ComponentInteraction;
import net.dv8tion.jda.api.interactions.components.LayoutComponent;
import net.dv8tion.jda.api.requests.restaction.MessageCreateAction;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyCallbackAction;
import net.dv8tion.jda.api.utils.FileUpload;

public class Messenger {

    public static void respond(Command command) {
        command.getEvent().replyEmbeds(command.getResponse()).setEphemeral(true).queue();
    }

    public static ReplyCallbackAction respondWithoutQueue(SlashCommandInteractionEvent event, MessageEmbed embed) {
        return event.replyEmbeds(embed);
    }

    public static void respond(SlashCommandInteractionEvent event, MessageEmbed embed, boolean ephemeral) {
        event.replyEmbeds(embed).setEphemeral(ephemeral).queue();
    }

    public static Session respond(
            Executable executable, SlashCommandInteractionEvent event, Collection<MessageEmbed> embeds) {
        Session session = new Session(
                event.getUser().getIdLong(),
                event,
                executable,
                null,
                event.getMessageChannel().getIdLong(),
                Session.ResponseType.MESSAGE);
        executable.setSession(session);

        event.replyEmbeds(embeds).queue(session::setHook);

        return session;
    }

    public static Session respond(
            Executable executable,
            SlashCommandInteractionEvent event,
            MessageEmbed embed,
            Collection<ActionRow> actionRows,
            Session.ResponseType type) {
        Session session = new Session(event.getUser().getIdLong(), event, executable, 0L, null, type);
        executable.setSession(session);

        event.replyEmbeds(embed).setComponents(actionRows).queue(reply -> {
            session.setInteractionId(reply.getInteraction().getIdLong());
            session.setHook(reply);
        });

        return session;
    }

    public static Session respond(
            Executable executable,
            SlashCommandInteractionEvent event,
            Collection<MessageEmbed> embeds,
            Collection<ActionRow> actionRows,
            Session.ResponseType type,
            Session.ResponseType... types) {
        Session session = new Session(event.getUser().getIdLong(), event, executable, 0L, null, type, types);
        executable.setSession(session);

        event.replyEmbeds(embeds).setComponents(actionRows).queue(reply -> {
            session.setInteractionId(reply.getInteraction().getIdLong());
            session.setHook(reply);
        });

        return session;
    }

    public static Session respond(
            Executable executable,
            SlashCommandInteractionEvent event,
            MessageEmbed embed,
            User user,
            boolean overwriteSession,
            Collection<ActionRow> actionRows,
            Session.ResponseType type,
            Session.ResponseType... types) {
        Session session = new Session(user.getIdLong(), event, executable, 0L, null, overwriteSession, type, types);
        executable.setSession(session);

        event.replyEmbeds(embed)
                .setComponents(actionRows)
                .setContent(user.getAsMention())
                .queue(reply -> {
                    session.setInteractionId(reply.getInteraction().getIdLong());
                    session.setHook(reply);
                });

        return session;
    }

    public static void edit(ComponentInteraction interaction, MessageEmbed embed, Collection<ActionRow> actionRows) {
        interaction.editMessageEmbeds(embed).setComponents(actionRows).queue();
    }

    public static void edit(
            Executable executable,
            Session.State state,
            Collection<MessageEmbed> embeds,
            Collection<ActionRow> actionRows,
            Session.ResponseType type,
            Session.ResponseType... types) {
        executable
                .getSession()
                .getHook()
                .editOriginalEmbeds(embeds)
                .setComponents(actionRows)
                .queue(reply -> executable
                        .getSession()
                        .update(state, reply.getInteraction().getIdLong(), null, type, types));
    }

    public static void edit(
            Executable executable,
            ComponentInteraction interaction,
            Session.State state,
            MessageEmbed embed,
            Collection<ActionRow> actionRows,
            Session.ResponseType type,
            Session.ResponseType... types) {
        interaction.editMessageEmbeds(embed).setComponents(actionRows).queue((reply) -> {
            executable.getSession().update(state, null, null, type, types);
        });
    }

    public static void repost(
            MessageChannel channel,
            MessageEmbed embed,
            @Nullable String ping,
            Message message,
            @Nullable Collection<ActionRow> actionRows) {
        MessageCreateAction action = channel.sendMessageEmbeds(embed);
        try {
            for (Message.Attachment attachment : message.getAttachments()) {
                action.addFiles(
                        FileUpload.fromData(attachment.getProxy().download().get(), "temp"));
            }
        } catch (Exception ignored) {
        }

        if (actionRows != null) {
            action.setComponents(actionRows);
        }
        if (ping != null) {
            action = action.addContent(ping);
        }

        action.queue();
    }

    public static void repost(MessageChannel channel, Message message, @Nullable List<ActionRow> actionRows) {
        List<MessageEmbed> embeds = message.getEmbeds();
        List<ActionRow> rows = new LinkedList<>();

        MessageCreateAction action = channel.sendMessageEmbeds(embeds);
        for (LayoutComponent layoutComponent : message.getComponents()) {
            rows.add(ActionRow.of(layoutComponent.getComponents()));
        }
        if (actionRows != null && !actionRows.isEmpty()) {
            rows.addAll(actionRows);
        }

        try {
            for (Message.Attachment attachment : message.getAttachments()) {
                action.addFiles(
                        FileUpload.fromData(attachment.getProxy().download().get(), "temp"));
            }
        } catch (Exception ignored) {
        }
        if (!rows.isEmpty()) {
            action = action.setComponents(rows);
        }
        action.queue();
    }

    public static void postEvent(boolean ping, @Nullable String mention, Server server, MessageEmbed embed) {
        var channel = configuredChannel(server, Server.IdKeys.EVENT_CHANNEL);
        if (channel == null) return;
        var action = channel.sendMessageEmbeds(embed);
        if (ping && mention != null) action.addContent(mention);
        action.queue();
    }

    public static void log(Server server, MessageEmbed embed) {
        var channel = configuredChannel(server, Server.IdKeys.LOG_CHANNEL);
        if (channel != null) channel.sendMessageEmbeds(embed).queue();
    }

    private static net.dv8tion.jda.api.entities.channel.concrete.TextChannel configuredChannel(
            Server server, Server.IdKeys key) {
        if (server == null || server.getId(key) == 0) return null;
        var guild = PurityBot.jda.getGuildById(server.getServerId());
        return guild == null ? null : guild.getTextChannelById(server.getId(key));
    }
}
