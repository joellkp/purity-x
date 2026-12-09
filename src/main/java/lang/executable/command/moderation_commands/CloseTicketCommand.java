package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

@CommandProperties(
        names = "close",
        permissions = Executable.Permissions.USER,
        description = "Schließe dein Supportticket.")
public class CloseTicketCommand extends Command {

    private long textChannelId = 0;
    private TextChannel textChannel = null;

    public CloseTicketCommand() {}

    public CloseTicketCommand(SlashCommandInteractionEvent event) {
        super(event);
        textChannelId = event.getChannel().getIdLong();
        textChannel = event.getChannel().asTextChannel();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new CloseTicketCommand(event);
    }

    @Override
    public boolean isEligible() {
        return isSupportTicketChannel();
    }

    @Override
    public boolean use() {
        Messenger.log(
                server,
                EmbedFactory.log(
                        "Ticket Schließung von " + event.getUser().getName(),
                        event.getUser().getEffectiveAvatarUrl(),
                        Messages.LOG_TICKET_CLOSED,
                        event.getUser().getAsMention(),
                        event.getChannel().getName()));
        server.getIds(Server.IdKeys.MEDIA_CHANNEL)
                .remove(event.getMessageChannel().getIdLong());
        event.getMessageChannel().delete().complete();
        server.getSupportTicketMap().remove(textChannelId);
        return true;
    }

    public boolean isSupportTicketChannel() {
        if (event.getGuild()
                        .getCategoryById(server.getId(Server.IdKeys.TICKET_CATEGORY))
                        .getTextChannels()
                        .contains(textChannel)
                && textChannelId != server.getId(Server.IdKeys.SUPPORT_CHANNEL)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.WRONG_USAGE);
        return false;
    }
}
