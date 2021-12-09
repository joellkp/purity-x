package lang.executable.command.moderation_commands;


import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.TextChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "close",
        permissions = Permissions.USER,
        description = "Schließe dein Supportticket."
)
public class CloseTicketCommand extends Command {

    private long textChannelId = 0;
    private TextChannel textChannel = null;

    public CloseTicketCommand() {}

    public CloseTicketCommand(SlashCommandEvent event) {
        super(event);
        textChannelId = event.getChannel().getIdLong();
        textChannel = event.getTextChannel();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new CloseTicketCommand(event);
    }

    @Override
    public boolean isEligible() {
        return isSupportTicketChannel();
    }

    @Override
    public boolean use() {
        Messenger.log(server, EmbedFactory.log("Ticket Schließung von " + event.getUser().getName(), event.getUser().getEffectiveAvatarUrl(), Messages.LOG_TICKET_CLOSED, event.getUser().getAsMention(), event.getTextChannel().getName()));
        event.getTextChannel().delete().complete();
        server.getSupportTicketMap().remove(textChannelId);
        return true;
    }

    public boolean isSupportTicketChannel() {
        if(event.getGuild().getCategoryById(server.getTicketCategoryId()).getTextChannels().contains(textChannel) && textChannelId != server.getSupportChannelId()) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.WRONG_USAGE);
        return false;
    }

}
