package io.listeners;

import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class ButtonClickListener extends ListenerAdapter {

    @Override
    public void onButtonClick(@NotNull ButtonClickEvent event) {

        long userId = event.getUser().getIdLong();

        if(Session.activeSessionMap.containsKey(userId)) {
            Session.activeSessionMap.get(userId).handle(event, SessionResponseType.BUTTON, true);
        }
        if(Session.activeAnswerMap.containsKey(userId)) {
            Session.activeAnswerMap.get(userId).handle(event, SessionResponseType.BUTTON,false);
        }

    }
}
