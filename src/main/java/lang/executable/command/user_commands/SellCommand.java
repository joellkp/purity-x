package lang.executable.command.user_commands;

import constants.Constants;
import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.time.Session;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.List;

@CommandProperties(
        names = "sell",
        permissions = Executable.Permissions.USER,
        description = "Verkaufe Items für Geld.",
        optionType = { OptionType.STRING, OptionType.NUMBER },
        optionName = { "item", "menge" },
        optionDesc = { "Das Item, welches verkauft werden soll", "(Optional) Die Menge, wie oft das Item verkauft werden soll" },
        optionRequired = { true, false },
        optionRange = { "", "0," },
        optionAutocomplete = { true, true },
        embed = "DropStation - Verkauf"
)
public class SellCommand extends UserCommand  {

    private String itemName;
    private Item item;
    private int amount;
    private double money = 0.0;

    public SellCommand() {}

    public SellCommand(SlashCommandInteractionEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        amount = event.getOptionsByName("menge").isEmpty() ? 1 : (int) event.getOptionsByName("menge").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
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
        MessageEmbed embed = EmbedFactory.askResponse(this, Messages.SELL_ITEM_QUESTION, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name(), amount, money, Constants.CURRENCY_EMOTE);
        Messenger.respond(this, event, embed, List.of(ActionRowFactory.acceptButtons("Verkaufen", null)), Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            if(!isEligible()) {
                Messenger.edit(newEvent, response, List.of(((ButtonInteractionEvent) session.getNewEvent()).getMessage().getActionRows().get(0).asDisabled()));
                return true;
            }
            if (!server.sellItem(user, item, amount, money)) {
                Messenger.edit(newEvent, EmbedFactory.errorResponse(this, Messages.Errors.ITEM_NOT_OWNED, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name()),
                        List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
                return true;
            }
            if(item.getClass() == Junk.class || item.getClass() == Metal.class || item.getClass() == Jewelry.class) {
                server.getRateManager().changeRate(item, amount, true);
            }
            Messenger.edit((ButtonInteractionEvent) session.getNewEvent(),
                    EmbedFactory.successResponse(this, Messages.SELL_ITEM_SUCCESS, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name(), amount, money, Constants.CURRENCY_EMOTE, user.getBalance(), Constants.CURRENCY_EMOTE),
                    List.of(((ButtonInteractionEvent) session.getNewEvent()).getMessage().getActionRows().get(0).asDisabled()));
        } else {
            Messenger.edit((ButtonInteractionEvent) session.getNewEvent(),
                    EmbedFactory.cancelResponse(this),
                    List.of(((ButtonInteractionEvent) session.getNewEvent()).getMessage().getActionRows().get(0).asDisabled()));
        }
        return true;
    }

    public boolean itemIsSellable() {
        if(item.getClass().getAnnotation(ItemProperties.class).sellValue() > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_NOT_SELLABLE, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name());
        return false;
    }
}
