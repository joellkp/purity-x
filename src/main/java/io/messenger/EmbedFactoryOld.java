package io.messenger;

import constants.ConstantsEmbed;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.User;

import java.time.OffsetDateTime;

public class EmbedFactoryOld {

    private static EmbedBuilder eb;

    public static MessageEmbed embedWelcomeMessage(User user) {

        eb = new EmbedBuilder();
        return eb.setDescription("Hinweis 17")
                .setThumbnail(user.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_PINK)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }

    public static MessageEmbed embedReturnMessage(User user) {

        eb = new EmbedBuilder();
        return eb.setDescription("Hinweis 18")
                .setThumbnail(user.getAvatarUrl())
                .setColor(ConstantsEmbed.COLOR_VIOLET)
                .setTimestamp(OffsetDateTime.now())
                .setFooter("Hinweis 16", ConstantsEmbed.BOT_ICON)
                .build();

    }
}
