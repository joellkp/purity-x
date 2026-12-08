package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command.Choice;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public abstract class UserCommand extends Command implements Command.AutoComplete {

    protected static final int MAX_PURCHASE_QUANTITY = 250;

    protected User mentionedUser;

    public UserCommand() {}

    public UserCommand(SlashCommandInteractionEvent event) {
        super(event);
        var target = event.getOption("user");
        mentionedUser = target == null ? null : server.getUsers().get(target.getAsUser().getIdLong());
    }

    public boolean itemExists(String itemName) {
        if (ItemHandler.itemExists(itemName)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_NOT_EXIST, itemName);
        return false;
    }

    @Override
    public void autocomplete(CommandAutoCompleteInteractionEvent event, User user, Server server) {
        switch (event.getFocusedOption().getName()) {
            case "item" -> event.replyChoices(itemChoices(event.getName(), user)).queue();
            case "menge" -> event.replyChoices(quantityChoices(event, user)).queue();
        }
    }

    private static List<Choice> itemChoices(String command, User user) {
        var choices = new HashMap<String, String>();
        for (Item item : user.getInventory()) {
            ItemProperties properties = item.properties();
            boolean eligible = switch (command) {
                case "use" -> properties.usable();
                case "sell" -> properties.sellValue() > 0;
                default -> false;
            };
            if (eligible) {
                String label = properties.name() + " (x%d)".formatted(item.getAmount());
                choices.put(label, properties.name());
            }
            if (choices.size() >= OptionData.MAX_CHOICES) {
                break;
            }
        }
        return choices.entrySet().stream()
                .map(entry -> new Choice(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static List<Choice> quantityChoices(CommandAutoCompleteInteractionEvent event, User user) {
        var quantities = new HashSet<Integer>();
        quantities.add(1);
        var selected = event.getOption("item");
        if (selected != null && ItemHandler.itemExists(selected.getAsString())) {
            Item item = ItemHandler.makeItem(selected.getAsString());
            if (event.getName().equals("buy")) {
                int affordable = (int) Math.floor(user.getBalance() / item.properties().shopPrice());
                quantities.add(Math.min(affordable, MAX_PURCHASE_QUANTITY));
            } else {
                for (Item owned : user.getInventory()) {
                    if (owned.getClass() == item.getClass()) {
                        quantities.add(owned.getAmount());
                    }
                }
            }
        }
        return quantities.stream().map(quantity -> new Choice(quantity.toString(), quantity)).toList();
    }

    public boolean ownsItem(String itemName) {
        if (ItemHandler.checkIfItemOwned(itemName, user)) {
            return true;
        }
        Item item = ItemHandler.makeItem(itemName);
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_NOT_OWNED,
                Item.emoji(item.getClass()), item.properties().name());
        return false;
    }

    public boolean ownsItemAmount(String itemName, int amount) {
        Item item = ItemHandler.makeItem(itemName);
        if (ItemHandler.checkIfItemOwned(itemName, user) && user.getItemAmount(item) >= amount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_AMOUNT_NOT_OWNED,
                Item.emoji(item.getClass()), item.properties().name(), amount);
        return false;
    }

    public boolean amountIsPositive(double amount) {
        if (amount > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.AMOUNT_NOT_POSITIVE);
        return false;
    }

    public boolean hasEnoughMoney(double amount) {
        if (user.getBalance() >= amount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.NOT_ENOUGH_MONEY);
        return false;
    }

    public boolean userIsMarried() {
        if (user.getMarriedUserId() != 0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.NOT_MARRIED);
        return false;
    }

    public User getMentionedUser() {
        return mentionedUser;
    }

    public void setMentionedUser(User mentionedUser) {
        this.mentionedUser = mentionedUser;
    }
}
