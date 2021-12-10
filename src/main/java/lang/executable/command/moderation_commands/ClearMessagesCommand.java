package lang.executable.command.moderation_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.ArrayList;
import java.util.List;

@CommandProperties(
        names = "clear",
        permissions = { Permissions.ADMIN, Permissions.MODERATOR, Permissions.TEAM },
        description = "[MOD-Befehl]",
        optionType = { OptionType.INTEGER, OptionType.USER },
        optionName = { "anzahl", "user" },
        optionDesc = { "Anzahl", "User" },
        optionRequired = { true, false },
        embed = "Nachrichten Löschung"
)
public class ClearMessagesCommand extends ModerationCommand {

    private User clearUser = null;
    private int amount = 0;

    public ClearMessagesCommand() {}

    public ClearMessagesCommand(SlashCommandEvent event) {
        super(event);
        clearUser = event.getOptionsByName("user").isEmpty() ? null : event.getOptionsByName("user").get(0).getAsUser();
        amount = (int) event.getOptionsByName("anzahl").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClearMessagesCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        List<Message> history = new ArrayList<>();
        System.out.println(history);

        String us = "";
        if(clearUser == null) {
            history = event.getTextChannel().getHistory().retrievePast(amount).complete();
            for(Message message : history) {
                message.delete().queue();
            }
        } else {
            history = event.getTextChannel().getHistory().retrievePast(100).complete();
            int i = 0;
            for(Message message : history) {
                if(message.getAuthor().getIdLong() == clearUser.getIdLong()) {
                    message.delete().queue();
                    i++;
                    if(i >= amount) {
                        break;
                    }
                }
            }
            us = clearUser.getAsMention();
        }
        response = EmbedFactory.teamEmbed(this, TeamMessages.CLEAR, amount, us, event.getTextChannel().getAsMention());
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
