package io.listeners;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.CommandHandler;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.functional_items.GoldenPin;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.functional_items.Pin;
import lang.time.Giveaway;
import lang.time.Poll;
import lang.time.Session;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.MessageReaction;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.GenericSelectMenuInteractionEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionRemoveEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.EnumSet;
import java.util.concurrent.TimeUnit;

public class InteractionListener extends ListenerAdapter {

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent e) {
        PurityBot.jda = e.getJDA();
        CommandHandler.handleSlashCommand(e);
    }

    @Override
    public void onGenericSelectMenuInteraction(@NotNull GenericSelectMenuInteractionEvent event) {

        if(Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())) { return; }

        long userId = event.getUser().getIdLong();

        if(Session.activeSessionMap.containsKey(userId)) {
            Session.activeSessionMap.get(userId).handle(event, Session.ResponseType.SELECTION, true);
        }
        if(Session.activeAnswerMap.containsKey(userId)) {
            Session.activeAnswerMap.get(userId).handle(event, Session.ResponseType.SELECTION,false);
        }
    }

    @Override
    public void onMessageReactionAdd(@NotNull MessageReactionAddEvent event) {

        if(Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())) { return; }

        if(event.getUser() == null || event.getUser().isBot()) {
            return;
        }
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        String name = event.getEmoji().getName();

        switch(name) {
            case Constants.DEFAULT_PIN_EMOTE_NAME:
                event.retrieveMessage().queue((message) -> {
                    if(message.getReactions().stream().map(MessageReaction::getEmoji).map(Emoji::getName).noneMatch(str -> str.equalsIgnoreCase(Constants.LOCK_EMOTE_ID))) {
                        new Pin().handleAddReaction(event, user);
                    }
                });
                break;
            case Constants.GOLD_PIN_EMOTE_NAME:
                event.retrieveMessage().queue((message) -> {
                    if(message.getReactions().stream().map(MessageReaction::getEmoji).map(Emoji::getName).noneMatch(str -> str.equalsIgnoreCase(Constants.LOCK_EMOTE_ID))) {
                        new GoldenPin().handleAddReaction(event, user);
                    }
                });
                break;
            case Constants.RESTART_EMOTE_NAME:
                if((user.getPermissions().contains(Executable.Permissions.ADMIN) || user.getPermissions().contains(Executable.Permissions.OWNER) || user.getPermissions().contains(Executable.Permissions.ANALYST) || user.getPermissions().contains(Executable.Permissions.MODERATOR))
                        && server.getGiveaways().containsKey(event.getMessageIdLong()) && !server.getGiveaways().get(event.getMessageIdLong()).isActive()) {
                    server.getGiveaways().get(event.getMessageIdLong()).restart();
                }
                event.retrieveMessage().complete().clearReactions().complete();
                break;
            case Constants.DELETE_EMOTE_NAME:
                if((user.getPermissions().contains(Executable.Permissions.ADMIN) || user.getPermissions().contains(Executable.Permissions.OWNER) || user.getPermissions().contains(Executable.Permissions.ANALYST) || user.getPermissions().contains(Executable.Permissions.MODERATOR))
                        && (server.getGiveaways().containsKey(event.getMessageIdLong())) || server.getPolls().containsKey(event.getMessageIdLong())) {
                    if(server.getGiveaways().containsKey(event.getMessageIdLong())) {
                        server.getGiveaways().get(event.getMessageIdLong()).delete(event.getMessageIdLong());
                    } else {
                        server.getPolls().get(event.getMessageIdLong()).finish(server, event.getChannel().retrieveMessageById(event.getMessageIdLong()).complete());
                    }
                }
                event.retrieveMessage().complete().delete().complete();
                break;
        }

        if(event.getEmoji().getFormatted().equals(Lootbox.class.getAnnotation(ItemProperties.class).emote())) {
            synchronized (server.getActiveDropsMessageIds()) {
                if(server.getActiveDropsMessageIds().contains(event.getMessageIdLong())) {
                    Message message = event.getChannel().retrieveMessageById(event.getMessageIdLong()).complete();
                    server.getActiveDropsMessageIds().remove(event.getMessageIdLong());
                    user.addItemToInventory(new Lootbox(), 1);
                    message.editMessage("%s hat sich die %s `Lootbox` geschnappt!".formatted(event.getUser().getAsMention(), Lootbox.class.getAnnotation(ItemProperties.class).emote())).queue();
                    message.delete().queueAfter(10, TimeUnit.SECONDS);
                }
            }
        }
    }

    @Override
    public void onMessageReactionRemove(@NotNull MessageReactionRemoveEvent event) {

        if(Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())) { return; }

        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        String name = event.getEmoji().getName();

        switch(name) {
            case Constants.DEFAULT_PIN_EMOTE_NAME:
                event.retrieveMessage().queue((message) -> {
                    if(message.getReaction(Emoji.fromFormatted(Constants.LOCK_EMOTE_ID)) == null && !user.isRemovePin()) {
                        new Pin().handleRemoveReaction(user);
                    } else {
                        user.setRemovePin(false);
                    }
                });
                break;
            case Constants.GOLD_PIN_EMOTE_NAME:
                break;
        }
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {

        if(Constants.EMOTE_SERVER_IDS.contains(event.getGuild().getIdLong())) { return; }

        long userId = event.getUser().getIdLong();
        String buttonId = event.getButton().getId();
        Server server = Server.servers.get(event.getGuild().getIdLong());

        if(server.getId(Server.IdKeys.SUPPORT_CHANNEL) == event.getChannel().getIdLong()) {
            User user = server.getUsers().get(event.getUser().getIdLong());
            if(!server.getSupportTicketMap().containsValue(user.getUserId())) {
                TextChannel channel = event.getGuild().createTextChannel("help-" + event.getUser().getName(), event.getGuild().getCategoryById(server.getId(Server.IdKeys.TICKET_CATEGORY)))
                        .addPermissionOverride(event.getGuild().getPublicRole(), null, EnumSet.of(Permission.VIEW_CHANNEL))
                        .addMemberPermissionOverride(user.getUserId(), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND), null)
                        .addRolePermissionOverride(server.getId(Server.IdKeys.TEAM_ROLE), EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND), null)
                        .complete();
                server.addId(Server.IdKeys.MEDIA_CHANNEL, channel.getIdLong());
                server.getSupportTicketMap().put(channel.getIdLong(), user.getUserId());
                event.reply(Messages.OPEN_TICKET_SUCCESS.getMessage().formatted(channel.getAsMention())).setEphemeral(true).queue();
                MessageEmbed embed = EmbedFactory.log("Ticket Erstellung von " + event.getUser().getName(), event.getUser().getEffectiveAvatarUrl(), Messages.LOG_TICKET_CREATED, event.getUser().getAsMention(), channel.getAsMention());
                event.getGuild().getTextChannelById(server.getId(Server.IdKeys.TEAM_CHANNEL)).sendMessageEmbeds(embed).addContent(event.getGuild().getRoleById(server.getId(Server.IdKeys.TEAM_ROLE)).getAsMention()).queue();
                Messenger.log(server, embed);
            }

        } else if(server.getId(Server.IdKeys.ROLE_CHANNEL) == event.getChannel().getIdLong()) {
            if(buttonId.equalsIgnoreCase(Constants.ReactionRoles.PING.toString())) {
                User user = server.getUsers().get(event.getUser().getIdLong());
                user.setPing(!user.isPing());
                event.reply(Messages.PING_TOGGLE_SUCCESS.getMessage().formatted(user.isPing() ? "aktiviert" : "ausgestellt")).setEphemeral(true).queue();
            } else {
                String move = "gegeben";
                Constants.ReactionRoles reaction = Constants.ReactionRoles.getEnum(buttonId);
                Role role = event.getGuild().getRoleById(server.getRoleMap().get(Server.IdKeys.ROLE_BUTTON_MAP).get(reaction.toString()));
                if(event.getMember().getRoles().contains(role)) {
                    event.getGuild().removeRoleFromMember(event.getMember(), role).complete();
                    move = "entfernt";
                } else {
                    if(!reaction.getCategory().equals("any")) {
                        for(Constants.ReactionRoles r : Constants.ReactionRoles.categoryMap.get(reaction.getCategory())) {
                            Role rl = event.getGuild().getRoleById(server.getRoleMap().get(Server.IdKeys.ROLE_BUTTON_MAP).get(r.toString()));
                            if(event.getMember().getRoles().contains(rl)) {
                                event.getGuild().removeRoleFromMember(event.getMember(), rl).complete();
                            }
                        }
                    }
                    event.getGuild().addRoleToMember(event.getMember(), role).complete();
                }
                event.reply(Messages.ROLE_GIVE_SUCCESS.getMessage().formatted(reaction.getButton().getLabel(), move)).setEphemeral(true).queue();
            }

        } else if(server.getGiveaways().keySet().contains(event.getMessageIdLong())) {
            Giveaway giveaway = server.getGiveaways().get(event.getMessageIdLong());
            User user = server.getUsers().get(event.getUser().getIdLong());
            if (giveaway.getParticipants().containsKey(userId)) {
                giveaway.getParticipants().remove(user.getUserId());
                giveaway.addParticipant(user, server);
                event.reply(Messages.Errors.GIVEAWAY_ALREADY_ENTERED.getMessage().formatted(giveaway.getParticipants().get(userId))).setEphemeral(true).queue();
            } else {
                if (user.getLevel() >= giveaway.getRequiredLevel()) {
                    giveaway.addParticipant(user, server);
                    event.reply(Messages.GIVEAWAY_ENTER_SUCCESS.getMessage().formatted(giveaway.getParticipants().get(userId))).setEphemeral(true).queue();
                } else {
                    event.reply(Messages.Errors.GIVEAWAY_LEVEL_REQUIRED.getMessage().formatted(giveaway.getRequiredLevel())).setEphemeral(true).queue();
                }
            }
        } else if(server.getPolls().keySet().contains(event.getMessageIdLong())) {
            Poll poll = server.getPolls().get(event.getMessageIdLong());
            User user = server.getUsers().get(event.getUser().getIdLong());

            event.reply(poll.castVote(user, buttonId)).setEphemeral(true).queue();

        } else {
            if(Session.activeSessionMap.containsKey(userId)) {
                Session.activeSessionMap.get(userId).handle(event, Session.ResponseType.BUTTON, true);
            }
            if(Session.activeAnswerMap.containsKey(userId)) {
                Session.activeAnswerMap.get(userId).handle(event, Session.ResponseType.BUTTON,false);
            }
        }
    }

    @Override
    public void onCommandAutoCompleteInteraction(@Nonnull CommandAutoCompleteInteractionEvent event) {
        CommandHandler.handleAutocompleteInteraction(event);
    }
}
