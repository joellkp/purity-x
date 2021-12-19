package lang.executable.command.admin_commands;

import constants.Constants;
import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import io.messenger.TeamMessages;
import lang.User;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "additem",
        permissions = { Permissions.ADMIN },
        description = "[ADMIN-Befehl]",
        optionType = { OptionType.USER, OptionType.STRING, OptionType.INTEGER },
        optionName = { "user", "item", "amount" },
        optionDesc = { "User", "Item", "Amount" },
        optionRequired = { true, true, false },
        embed = "AddItem"
)
public class AddItemCommand extends AdminCommand {

    private String itemName = null;
    private int amount = 0;

    public AddItemCommand() {}

    public AddItemCommand(SlashCommandEvent event) {
        super(event);
        itemName = event.getOption("item").getAsString().toLowerCase();
        amount =  event.getOptionsByName("amount").isEmpty() ? 1 : (int) event.getOption("amount").getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new AddItemCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Item i = ItemHandler.makeItem(itemName);
        if(mentionedUserD.getIdLong() == Constants.BOT_ID && amount < 0) {
            amount = 0 - amount;
            for(User user : server.getUsers().values()) {
                Item b = ItemHandler.makeItem(itemName);
                user.addItemToInventory(b, amount);
            }
            response = EmbedFactory.teamEmbed(this, TeamMessages.ADDITEM_ALL, amount, i.getClass().getAnnotation(ItemProperties.class).emote(), i.getClass().getAnnotation(ItemProperties.class).name());
        } else {
            mentionedUser.addItemToInventory(ItemHandler.makeItem(itemName), amount);
            response = EmbedFactory.teamEmbed(this, TeamMessages.ADDITEM, amount, i.getClass().getAnnotation(ItemProperties.class).emote(), i.getClass().getAnnotation(ItemProperties.class).name(), mentionedUserD.getAsMention());
        }
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
