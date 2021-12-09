package lang.executable.command.admin_commands;

import constants.ConstantsReactionRoles;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageChannel;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;

import java.util.ArrayList;
import java.util.List;

@CommandProperties(
        names = "buttons",
        permissions = { Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.STRING, OptionType.CHANNEL, OptionType.STRING, OptionType.STRING, OptionType.STRING, OptionType.STRING, OptionType.STRING },
        optionName = { "messageid", "channel", "button1", "button2", "button3", "button4", "button5" },
        optionDesc = { "Nachrichten ID", "Channel", "Button1", "Button2", "Button3", "Button4", "Button5" },
        optionRequired = { true, true, false, false, false, false, false }
)
public class RepostWithButtonsCommand extends AdminCommand {

    private long messageId = 0;
    private MessageChannel channel = null;
    private List<Button> buttons = new ArrayList<>();

    public RepostWithButtonsCommand() {}

    public RepostWithButtonsCommand(SlashCommandEvent event) {
        super(event);
        messageId = Long.parseLong(event.getOption("messageid").getAsString());
        channel = event.getOption("channel").getAsMessageChannel();
        for(int i = 1; i <= 5; i++) {
            if(!event.getOptionsByName("button" + i).isEmpty()) {
                buttons.add(ConstantsReactionRoles.getEnum(event.getOption("button" + i).getAsString()).getButton());
            }
        }
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new RepostWithButtonsCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Message message = event.getMessageChannel().retrieveMessageById(messageId).complete();
        ActionRow actionRow = buttons.isEmpty() ? null : ActionRow.of(buttons);

        Messenger.repost(channel, message, actionRow);
        return true;
    }
}
