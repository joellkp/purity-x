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
import net.dv8tion.jda.api.interactions.AutoCompleteQuery;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.stream.Collectors;

public abstract class UserCommand extends Command implements Command.AutoComplete {

    protected User mentionedUser = null;

    public UserCommand() {}

    public UserCommand(SlashCommandInteractionEvent event) {
        super(event);
        mentionedUser = event.getOptionsByName("user").isEmpty() ? null : server.getUsers().get(event.getOptionsByName("user").get(0).getAsUser().getIdLong());
    }

    public boolean itemExists(String itemName) {
        if(ItemHandler.itemExists(itemName)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_NOT_EXIST, itemName);
        return false;
    }

    @Override
    public void autocomplete(CommandAutoCompleteInteractionEvent event, User user, Server server) {
        AutoCompleteQuery query = event.getFocusedOption();

        if(query.getName().equals("item")) {
            HashMap<String, String> choices = new HashMap<>();
            for(Item i : user.getInventory()) {
                if(event.getName().equals("use") && i.getClass().getAnnotation(ItemProperties.class).usable() || event.getName().equals("sell") && i.getClass().getAnnotation(ItemProperties.class).sellValue() > 0.0) {
                    choices.put(i.getClass().getAnnotation(ItemProperties.class).name() + " (x%d)".formatted(i.getAmount()), i.getClass().getAnnotation(ItemProperties.class).name());
                }
                if(choices.size() >= 25) {
                    break;
                }
            }
            event.replyChoices(choices.keySet().stream().map(x -> new net.dv8tion.jda.api.interactions.commands.Command.Choice(x, choices.get(x))).collect(Collectors.toList())).queue();
        }
        else if(query.getName().equals("menge")) {
            HashSet<Integer> choices = new HashSet<>();
            choices.add(1);
            if(!event.getOptionsByName("item").isEmpty()) {
                String itemName = event.getOption("item").getAsString().toLowerCase(Locale.ROOT);
                if(ItemHandler.itemExists(itemName)) {
                    Item item = ItemHandler.makeItem(itemName);
                    if(event.getName().equals("buy")) {
                        int maxAmount = (int) Math.floor(user.getBalance() / item.getClass().getAnnotation(ItemProperties.class).shopPrice());
                        choices.add(Math.min(maxAmount, 250));
                    } else {
                        for(Item i : user.getInventory()) {
                            if(i.getClass().equals(item.getClass())) {
                                choices.add(i.getAmount());
                            }
                        }
                    }
                }
            }
            event.replyChoices(choices.stream().map(x -> new net.dv8tion.jda.api.interactions.commands.Command.Choice(x.toString(), x)).collect(Collectors.toList())).queue();
        }
    }

    public boolean ownsItem(String itemName) {
        if(ItemHandler.checkIfItemOwned(itemName, user)) {
            return true;
        }
        Item i = ItemHandler.makeItem(itemName).newInstance();
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_NOT_OWNED,i.getClass().getAnnotation(ItemProperties.class).emote(), i.getClass().getAnnotation(ItemProperties.class).name());
        return false;
    }

    public boolean ownsItemAmount(String itemName, int amount) {
        Item i = ItemHandler.makeItem(itemName).newInstance();
        if(ItemHandler.checkIfItemOwned(itemName, user) && user.getItemAmount(i) >= amount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_AMOUNT_NOT_OWNED, i.getClass().getAnnotation(ItemProperties.class).emote(), i.getClass().getAnnotation(ItemProperties.class).name(), amount);
        return false;
    }

    public boolean amountIsPositive(double amount) {
        if(amount > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.AMOUNT_NOT_POSITIVE);
        return false;
    }

    public boolean hasEnoughMoney(double amount) {
        if(user.getBalance() >= amount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.NOT_ENOUGH_MONEY);
        return false;
    }

    public boolean userIsMarried() {
        if(user.getMarriedUserId() != 0) {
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
