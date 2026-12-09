package lang.executable.command.user_commands;

import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "use",
        permissions = {Executable.Permissions.USER},
        description = "Verwende ein Item",
        optionType = {
            OptionType.STRING,
            OptionType.NUMBER,
            OptionType.USER,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING
        },
        optionName = {"item", "menge", "user", "name", "farbe", "icon", "nachricht"},
        optionDesc = {
            "Der Name des Items, welches du verwenden willst",
            "(Optional) Menge",
            "(Optional) User",
            "(Optional) Name",
            "(Optional) Farbe",
            "(Optional) Emote",
            "(Optional) Nachricht"
        },
        optionRequired = {true, false, false, false, false, false, false},
        optionAutocomplete = {true, true, false, false, false, false, false},
        embed = "Item Verwendung")
public class UseItemCommand extends UserCommand {

    protected String itemName = null;
    private Item item = null;

    public UseItemCommand() {}

    public UseItemCommand(SlashCommandInteractionEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").isEmpty()
                ? null
                : event.getOptionsByName("item").get(0).getAsString().toLowerCase();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new UseItemCommand(event);
    }

    @Override
    public boolean isEligible() {
        return itemExists(itemName) && ownsItem(itemName);
    }

    @Override
    public boolean use() {
        item = ItemHandler.makeItem(itemName);
        ItemHandler.useItem(this, itemName, user);
        return true;
    }

    public Item getItem() {
        return item;
    }
}
