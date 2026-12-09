package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "removeitem",
        permissions = {Executable.Permissions.ADMIN},
        description = "[ADMIN-Befehl]",
        optionType = {OptionType.USER, OptionType.STRING, OptionType.INTEGER},
        optionName = {"user", "item", "amount"},
        optionDesc = {"User", "Item", "Amount"},
        optionRequired = {true, true, false},
        embed = "RemoveItem")
public class RemoveItemCommand extends AdminCommand {

    private String itemName = null;
    private int amount = 0;

    public RemoveItemCommand() {}

    public RemoveItemCommand(SlashCommandInteractionEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        amount = event.getOptionsByName("amount").isEmpty()
                ? 1
                : (int) event.getOption("amount").getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new RemoveItemCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Item i = ItemHandler.makeItem(itemName);
        if (mentionedUserD.getIdLong() == event.getJDA().getSelfUser().getIdLong() && amount < 0) {
            amount = -amount;
            for (User user : server.getUsers().values()) {
                Item b = ItemHandler.makeItem(itemName);
                user.removeItemFromInventory(b, amount);
            }
            response = EmbedFactory.teamEmbed(
                    this,
                    Messages.Team.REMOVEITEM_ALL,
                    amount,
                    Item.emoji(i.getClass()),
                    i.getClass().getAnnotation(ItemProperties.class).name());
        } else {
            mentionedUser.removeItemFromInventory(ItemHandler.makeItem(itemName), amount);
            response = EmbedFactory.teamEmbed(
                    this,
                    Messages.Team.REMOVEITEM,
                    amount,
                    Item.emoji(i.getClass()),
                    i.getClass().getAnnotation(ItemProperties.class).name(),
                    mentionedUserD.getAsMention());
        }
        Messenger.respond(event, response, true);
        Messenger.log(server, response);
        return true;
    }
}
