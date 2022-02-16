package io.listeners;

import net.dv8tion.jda.api.events.guild.GuildBanEvent;
import net.dv8tion.jda.api.events.guild.GuildTimeoutEvent;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceMuteEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

public class PunishListener extends ListenerAdapter {

    @Override
    public void onGuildBan(@NotNull GuildBanEvent event) {

    }

    @Override
    public void onGuildTimeout(@NotNull GuildTimeoutEvent event) {

    }

    @Override
    public void onGuildVoiceMute(@NotNull GuildVoiceMuteEvent event) {
    }
}
