package lang.executable.command.user_commands;

import io.messenger.*;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "sell",
        permissions = Permissions.USER,
        description = "Verkaufe Items für Geld.",
        optionType = { OptionType.STRING, OptionType.NUMBER },
        optionName = { "item", "menge" },
        optionDesc = { "Das Item, welches verkauft werden soll", "(Optional) Die Menge, wie oft das Item verkauft werden soll" },
        optionRequired = { true, false },
        embed = "DropStation - Verkauf"
)
public class SellCommand extends UserCommand  {

    private String itemName;
    private Item item;
    private int amount;
    private double money = 0.0;

    public SellCommand() {}

    public SellCommand(SlashCommandEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        amount = event.getOptionsByName("menge").isEmpty() ? 1 : (int) event.getOptionsByName("menge").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new SellCommand(event);
    }

    @Override
    public boolean isEligible() {
        if(!itemExists(itemName)) {
            return false;
        }
        item = ItemHandler.makeItem(itemName);
        return ownsItem(itemName)
                && itemIsSellable();
    }

    @Override
    public boolean use() {
        if(user.getItemAmount(item) < amount || amount <= 0) {
            amount = user.getItemAmount(item);
        }

        switch(item.getClass().getSimpleName()) {
            case "Junk" -> money = server.getRateManager().getJunkRate() * amount;
            case "Metal" -> money = server.getRateManager().getMetalRate() * amount;
            case "Jewelry" -> money = server.getRateManager().getJewelryRate() * amount;
            default -> money = item.getClass().getAnnotation(ItemProperties.class).sellValue() * amount;
        }
        MessageEmbed embed = EmbedFactory.askResponse(this, Messages.SELL_ITEM_QUESTION, item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name(), amount, money, EmbedFactory.CURRENCY_EMOTE);
        Messenger.respond(this, event, embed, ActionRowFactory.acceptButtons("Verkaufen", null), SessionResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            if(!isEligible()) {
                Messenger.edit(newEvent, response, ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
                return true;
            }
            item.sell(user, amount, money);
            if(item.getClass() == Junk.class || item.getClass() == Metal.class || item.getClass() == Jewelry.class) {
                server.getRateManager().changeRate(item, amount, true);
            }
            Messenger.edit((ButtonClickEvent) session.getNewEvent(),
                    EmbedFactory.successResponse(this, Messages.SELL_ITEM_SUCCESS, item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name(), amount, money, EmbedFactory.CURRENCY_EMOTE, user.getBalance(), EmbedFactory.CURRENCY_EMOTE),
                    ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
        } else {
            Messenger.edit((ButtonClickEvent) session.getNewEvent(),
                    EmbedFactory.cancelResponse(this),
                    ActionRowFactory.disableButtons(((ButtonClickEvent) session.getNewEvent()).getMessage().getActionRows().get(0)));
        }
        return true;
    }

    public boolean itemIsSellable() {
        if(item.getClass().getAnnotation(ItemProperties.class).sellValue() > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, ErrorMessages.ITEM_NOT_SELLABLE, item.getClass().getAnnotation(ItemProperties.class).emote(), item.getClass().getAnnotation(ItemProperties.class).name());
        return false;
    }
}
