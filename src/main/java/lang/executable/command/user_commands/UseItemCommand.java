package lang.executable.command.user_commands;

import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "use",
        permissions = { Permissions.USER },
        description = "Verwende ein Item",
        optionType = { OptionType.STRING, OptionType.NUMBER, OptionType.USER, OptionType.STRING },
        optionName = { "item", "amount", "user", "text" },
        optionDesc = { "Item", "Hinweis 232", "(Optional) User", "Hinweis 233" },
        optionRequired = { true, false, false, false }
)
public class UseItemCommand extends UserCommand {

    protected String itemName;

    public UseItemCommand() {}

    public UseItemCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new UseItemCommand(event);
    }

    @Override
    public boolean isEligible() {
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        return true;
    }

    @Override
    public boolean use() {

        if(!ItemHandler.itemExists(itemName)) {
            event.reply("Hinweis 234").queue();
            return false;
        }

        ItemHandler.useItem(event, itemName);
        return true;
    }

    @Override
    public void reply() {

    }
}
