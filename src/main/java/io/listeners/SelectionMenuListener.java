package io.listeners;

import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.events.interaction.SelectionMenuEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class SelectionMenuListener extends ListenerAdapter {

    @Override
    public void onSelectionMenu(@NotNull SelectionMenuEvent event) {

        long userId = event.getUser().getIdLong();

        if(Session.activeSessionMap.containsKey(userId)) {
            Session.activeSessionMap.get(userId).handle(event, SessionResponseType.SELECTION, true);
        }
        if(Session.activeAnswerMap.containsKey(userId)) {
            Session.activeAnswerMap.get(userId).handle(event, SessionResponseType.SELECTION,false);
        }


    }
}
