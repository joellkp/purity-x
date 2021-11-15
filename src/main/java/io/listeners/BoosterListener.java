package io.listeners;

import net.dv8tion.jda.api.events.guild.update.GuildUpdateBoostCountEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class BoosterListener extends ListenerAdapter {

    @Override
    public void onGuildUpdateBoostCount(@NotNull GuildUpdateBoostCountEvent event) {

        if(event.getNewBoostCount() > event.getOldBoostCount()) {
            onServerBoost(event);
        } else if(event.getNewBoostCount() < event.getOldBoostCount()) {
            onServerUnBoost(event);
        }
    }

    public void onServerBoost(GuildUpdateBoostCountEvent event) {

    }

    public void onServerUnBoost(GuildUpdateBoostCountEvent event) {

    }
}
