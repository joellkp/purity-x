package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import io.messenger.ErrorMessages;
import lang.User;
import lang.executable.command.Command;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public abstract class UserCommand extends Command {

    protected User mentionedUser = null;

    public UserCommand() {}

    public UserCommand(SlashCommandEvent event) {
        super(event);
        mentionedUser = event.getOptionsByName("user").isEmpty() ? null : server.getUsers().get(event.getOptionsByName("user").get(0).getAsUser().getIdLong());
    }

    public boolean itemExists(String itemName) {
        if(ItemHandler.itemExists(itemName)) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.ITEM_NOT_EXIST, itemName);
        return false;
    }

    public boolean ownsItem(String itemName) {
        if(ItemHandler.checkIfItemOwned(itemName, user)) {
            return true;
        }
        Item i = ItemHandler.makeItem(itemName).newInstance();
        response = EmbedFactory.errorResponse(this, ErrorMessages.ITEM_NOT_OWNED,i.getClass().getAnnotation(ItemProperties.class).emote(), i.getClass().getAnnotation(ItemProperties.class).name());
        return false;
    }

    public boolean ownsItemAmount(String itemName, int amount) {
        Item i = ItemHandler.makeItem(itemName).newInstance();
        if(ItemHandler.checkIfItemOwned(itemName, user) && user.getItemAmount(i) >= amount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.ITEM_AMOUNT_NOT_OWNED, i.getClass().getAnnotation(ItemProperties.class).emote(), i.getClass().getAnnotation(ItemProperties.class).name(), amount);
        return false;
    }

    public boolean amountIsPositive(double amount) {
        if(amount > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.AMOUNT_NOT_POSITIVE);
        return false;
    }

    public boolean hasEnoughMoney(double amount) {
        if(user.getBalance() >= amount) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.NOT_ENOUGH_MONEY);
        return false;
    }

    public boolean userIsMarried() {
        if(user.getMarriedUserId() != 0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.NOT_MARRIED);
        return false;
    }

    public User getMentionedUser() {
        return mentionedUser;
    }

    public void setMentionedUser(User mentionedUser) {
        this.mentionedUser = mentionedUser;
    }
}
