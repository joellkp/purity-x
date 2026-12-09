package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "clear",
        permissions = {
            Executable.Permissions.ADMIN,
            Executable.Permissions.MODERATOR,
            Executable.Permissions.CHATSUPPORTER
        },
        description = "[MOD-Befehl]",
        optionType = {OptionType.NUMBER, OptionType.USER},
        optionName = {"anzahl", "user"},
        optionDesc = {"Anzahl", "User"},
        optionRequired = {true, false},
        optionRange = {"1,99", ""},
        embed = "Nachrichten Löschung")
public class ClearMessagesCommand extends ModerationCommand {

    private User clearUser = null;
    private int amount = 0;

    public ClearMessagesCommand() {}

    public ClearMessagesCommand(SlashCommandInteractionEvent event) {
        super(event);
        clearUser = event.getOptionsByName("user").isEmpty()
                ? null
                : event.getOptionsByName("user").get(0).getAsUser();
        amount = (int) event.getOptionsByName("anzahl").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClearMessagesCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        List<Message> history;

        String us = "";
        if (clearUser == null) {
            history =
                    event.getMessageChannel().getHistory().retrievePast(amount).complete();
            for (Message message : history) {
                message.delete().queue();
            }
        } else {
            history = event.getMessageChannel().getHistory().retrievePast(100).complete();
            int i = 0;
            for (Message message : history) {
                if (message.getAuthor().getIdLong() == clearUser.getIdLong()) {
                    message.delete().queue();
                    i++;
                    if (i >= amount) {
                        break;
                    }
                }
            }
            us = clearUser.getAsMention();
        }
        response = EmbedFactory.teamEmbed(
                this, Messages.Team.CLEAR, amount, us, event.getMessageChannel().getAsMention());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
