package io.listeners;

import constants.Constants;
import lang.Server;
import lang.User;
import lang.executable.item.items.functional_items.GoldenPin;
import lang.executable.item.items.functional_items.Pin;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionRemoveEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class ReactionsListener extends ListenerAdapter {

    @Override
    public void onMessageReactionAdd(@NotNull MessageReactionAddEvent event) {
        if(event.getUser() == null) {
            return;
        }
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        String name = event.getReactionEmote().getName();

        switch(name) {
            case Constants.DEFAULT_PIN_EMOTE_NAME:
                event.retrieveMessage().queue((message) -> {
                    if(message.getReactionById(Constants.LOCK_EMOTE_ID) == null) {
                        new Pin().handleAddReaction(event, user);
                    }
                });
                break;
            case Constants.GOLD_PIN_EMOTE_NAME:
                event.retrieveMessage().queue((message) -> {
                    if(message.getReactionById(Constants.LOCK_EMOTE_ID) == null) {
                        new GoldenPin().handleAddReaction(event, user);
                    }
                });
                break;
        }
    }

    @Override
    public void onMessageReactionRemove(@NotNull MessageReactionRemoveEvent event) {
        Server server = Server.servers.get(event.getGuild().getIdLong());
        User user = server.getUsers().get(event.getUser().getIdLong());

        String name = event.getReactionEmote().getName();

        switch(name) {
            case Constants.DEFAULT_PIN_EMOTE_NAME:
                event.retrieveMessage().queue((message) -> {
                    if(message.getReactionById(Constants.LOCK_EMOTE_ID) == null && !user.isRemovePin()) {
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
}
