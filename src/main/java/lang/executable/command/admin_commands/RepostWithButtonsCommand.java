package lang.executable.command.admin_commands;

import constants.Constants;
import io.messenger.Messenger;
import java.util.ArrayList;
import java.util.List;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.ItemComponent;
import net.dv8tion.jda.api.interactions.components.buttons.Button;

@CommandProperties(
        names = "buttons",
        permissions = {Executable.Permissions.ADMIN},
        description = "[ADMIN-Befehl]",
        optionType = {
            OptionType.STRING,
            OptionType.CHANNEL,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING
        },
        optionName = {"messageid", "channel", "button1", "button2", "button3", "button4", "button5"},
        optionDesc = {"Nachrichten ID", "Channel", "Button1", "Button2", "Button3", "Button4", "Button5"},
        optionRequired = {true, true, false, false, false, false, false})
public class RepostWithButtonsCommand extends AdminCommand {

    private long messageId = 0;
    private MessageChannel channel = null;
    private List<ItemComponent> buttons = new ArrayList<>();

    public RepostWithButtonsCommand() {}

    public RepostWithButtonsCommand(SlashCommandInteractionEvent event) {
        super(event);
        messageId = Long.parseLong(event.getOption("messageid").getAsString());
        channel = event.getOption("channel").getAsChannel().asGuildMessageChannel();
        for (int i = 1; i <= 5; i++) {
            if (!event.getOptionsByName("button" + i).isEmpty()) {
                Constants.ReactionRoles role = Constants.ReactionRoles.getEnum(
                        event.getOption("button" + i).getAsString());
                buttons.add(Button.of(
                        role.getButton().getStyle(),
                        role.toString(),
                        role.getButton().getEmoji()));
            }
        }
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new RepostWithButtonsCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Message message =
                event.getMessageChannel().retrieveMessageById(messageId).complete();
        ActionRow components = buttons.isEmpty() ? null : ActionRow.of(buttons);

        Messenger.repost(channel, message, components == null ? null : List.of(components));
        return true;
    }
}
