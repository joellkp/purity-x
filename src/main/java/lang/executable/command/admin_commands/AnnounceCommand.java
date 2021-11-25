package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageChannel;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.awt.*;

@CommandProperties(
        names = "announce",
        permissions = { Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.STRING, OptionType.CHANNEL, OptionType.STRING, OptionType.STRING, OptionType.BOOLEAN, OptionType.STRING, OptionType.STRING },
        optionName = { "messageid", "channel", "title", "color", "anon", "thumbnail", "title2" },
        optionDesc = { "Nachrichten ID", "Channel", "Titel", "Farbe", "Modus", "Thumbnail", "Untertitel" },
        optionRequired = { true, true, true, true, true, false, false }
)
public class AnnounceCommand extends AdminCommand {

    private long messageId = 0L;
    private MessageChannel channel = null;
    private String title = null;
    private Color color = null;
    private boolean anonMode = false;
    private String thumbnailUrl = null;
    private String title2 = "";

    public AnnounceCommand() {}

    public AnnounceCommand(SlashCommandEvent event) {
        super(event);
        messageId = Long.parseLong(event.getOptionsByName("messageid").get(0).getAsString());
        channel = event.getOptionsByName("channel").get(0).getAsMessageChannel();
        title = event.getOptionsByName("title").get(0).getAsString();
        color = Color.decode(event.getOptionsByName("color").get(0).getAsString());
        anonMode = event.getOptionsByName("anon").get(0).getAsBoolean();
        thumbnailUrl = event.getOptionsByName("thumbnail").isEmpty() ? null : event.getOptionsByName("thumbnail").get(0).getAsString();
        title2 = event.getOptionsByName("title2").isEmpty() ? "" : event.getOptionsByName("title2").get(0).getAsString();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new AnnounceCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Message message = event.getMessageChannel().retrieveMessageById(messageId).complete();
        MessageEmbed embed = EmbedFactory.repostMessage(message, title, title2, color, thumbnailUrl, anonMode);

        Messenger.repost(channel, embed, message);
        return true;
    }
}
