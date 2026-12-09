package lang.executable.command.admin_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import java.awt.Color;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.ActionRow;

@CommandProperties(
        names = "announce",
        permissions = {Executable.Permissions.ADMIN},
        description = "[ADMIN-Befehl]",
        optionType = {
            OptionType.STRING,
            OptionType.CHANNEL,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.BOOLEAN,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING
        },
        optionName = {
            "messageid",
            "channel",
            "title",
            "color",
            "anon",
            "ping",
            "thumbnail",
            "title2",
            "button",
            "emoteid",
            "image"
        },
        optionDesc = {
            "Nachrichten ID",
            "Channel",
            "Titel",
            "Farbe",
            "Modus",
            "Ping",
            "Thumbnail",
            "Untertitel",
            "Button",
            "Button Emote ID",
            "Bild"
        },
        optionRequired = {true, true, true, true, true, false, false, false, false, false, false})
public class AnnounceCommand extends AdminCommand {

    private long messageId = 0;
    private MessageChannel channel = null;
    private String title = null;
    private Color color = null;
    private boolean anonMode = false;
    private String thumbnailUrl = null;
    private String title2 = "";
    private String buttonName = null;
    private long emoteid = 0;
    private String ping = null;
    private String imageUrl = null;

    public AnnounceCommand() {}

    public AnnounceCommand(SlashCommandInteractionEvent event) {
        super(event);
        messageId = Long.parseLong(event.getOptionsByName("messageid").get(0).getAsString());
        channel = event.getOptionsByName("channel").get(0).getAsChannel().asGuildMessageChannel();
        title = event.getOptionsByName("title").get(0).getAsString();
        color = Color.decode(event.getOptionsByName("color").get(0).getAsString());
        anonMode = event.getOptionsByName("anon").get(0).getAsBoolean();
        thumbnailUrl = event.getOptionsByName("thumbnail").isEmpty()
                ? null
                : event.getOptionsByName("thumbnail").get(0).getAsString();
        title2 = event.getOptionsByName("title2").isEmpty()
                ? null
                : event.getOptionsByName("title2").get(0).getAsString();
        buttonName = event.getOptionsByName("button").isEmpty()
                ? null
                : event.getOption("button").getAsString();
        emoteid = event.getOptionsByName("emoteid").isEmpty()
                ? 0
                : Long.parseLong(event.getOption("emoteid").getAsString());
        ping = event.getOptionsByName("ping").isEmpty()
                ? null
                : event.getGuild()
                        .getRoleById(Long.parseLong(event.getOption("ping").getAsString()))
                        .getAsMention();
        imageUrl = event.getOptionsByName("image").isEmpty()
                ? null
                : event.getOption("image").getAsString();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new AnnounceCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Message message =
                event.getMessageChannel().retrieveMessageById(messageId).complete();
        MessageEmbed embed =
                EmbedFactory.repostMessage(message, title, title2, color, thumbnailUrl, anonMode, imageUrl);

        ActionRow row = null;
        if (buttonName != null) {
            Emoji emoji = event.getJDA().getEmojiById(emoteid);
            row = ActionRowFactory.emoteButton(buttonName, buttonName.toLowerCase(), emoji);
        }

        Messenger.repost(channel, embed, ping, message, row == null ? null : List.of(row));
        return true;
    }
}
