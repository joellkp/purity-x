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
import lang.time.Cooldown;
import lang.time.Session;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.util.List;

@CommandProperties(
        names = "buy",
        permissions = Executable.Permissions.USER,
        description = "Kaufe Items aus dem Shop mit Credits.",
        optionType = { OptionType.STRING, OptionType.NUMBER },
        optionName = { "item", "menge" },
        optionDesc = { "Das Item, welches du kaufen willst", "(Optional) Die Menge, wie oft das Item gekauft werden soll" },
        optionRequired = { true, false },
        optionChoices = { "Junk, Metall, Schmuck, Lootbox, Ring, Medienlizenz, Medienlizenz-Box, Medienrecht, Pin, Pin-Box, Goldener Pin, " +
                "Ansehens-Boost, Steroide, Farbwähler I, Farbwähler II, Profilwähler, Gründungslizenz, Quartierlizenz, Quartierausbau, Clantag, Clanbanner", "" },
        optionRange = { "", "1,250" },
        optionAutocomplete = { false, true },
        embed = "Shopping Mall - Kauf"
)
public class BuyCommand extends UserCommand {

    private String itemName;
    private Item item;
    private int amount;
    private double price = 0.0;

    public BuyCommand() {
    }

    public BuyCommand(SlashCommandInteractionEvent event) {
        super(event);
        itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        amount = event.getOptionsByName("menge").isEmpty() ? 1 : (int) event.getOptionsByName("menge").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new BuyCommand(event);
    }

    @Override
    public boolean isEligible() {
        if (!itemExists(itemName)) {
            return false;
        }
        item = ItemHandler.makeItem(itemName);
        return itemIsBuyable()
                && hasNoBuyCooldown()
                && amountIsPositive(amount)
                && amountIsCorrect()
                && hasEnoughMoney();
    }

    @Override
    public boolean use() {
        switch (item.getClass().getSimpleName()) {
            case "Junk" -> price = server.getRateManager().getJunkRate() * amount * 1.6;
            case "Metal" -> price = server.getRateManager().getMetalRate() * amount * 1.35;
            case "Jewelry" -> price = server.getRateManager().getJewelryRate() * amount * 1.20;
            default -> price = item.getClass().getAnnotation(ItemProperties.class).shopPrice() * amount;
        }
        MessageEmbed embed = EmbedFactory.askResponse(this, Messages.BUY_ITEM_QUESTION, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name(), amount, price, Constants.CURRENCY_EMOTE);
        Messenger.respond(this, event, embed, List.of(ActionRowFactory.acceptButtons("Kaufen", null)), Session.ResponseType.BUTTON);
        return true;
    }

    @Override
    public boolean state_0() {
        ButtonInteractionEvent newEvent = (ButtonInteractionEvent) session.getNewEvent();
        String buttonId = newEvent.getButton().getId();

        if(buttonId.startsWith("y")) {
            if(!isEligible()) {
                Messenger.edit(newEvent, response, List.of(((ButtonInteractionEvent) session.getNewEvent()).getMessage().getActionRows().get(0).asDisabled()));
                return true;
            }
            if (!server.buyItem(user, item, amount, price)) {
                Messenger.edit(newEvent, EmbedFactory.errorResponse(this, Messages.Errors.NOT_ENOUGH_MONEY),
                        List.of(newEvent.getMessage().getActionRows().get(0).asDisabled()));
                return true;
            }
            if(item.getClass() == Junk.class || item.getClass() == Metal.class || item.getClass() == Jewelry.class) {
                server.getRateManager().changeRate(item, amount, false);
                user.getCooldowns().put(Cooldown.Type.BUY_VALUABLES, new Cooldown(Cooldown.Type.BUY_VALUABLES));
            }
            Messenger.edit((ButtonInteractionEvent) session.getNewEvent(),
                    EmbedFactory.successResponse(this, Messages.BUY_ITEM_SUCCESS, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name(), amount, price, Constants.CURRENCY_EMOTE, user.getBalance(), Constants.CURRENCY_EMOTE),
                    List.of(((ButtonInteractionEvent) session.getNewEvent()).getMessage().getActionRows().get(0).asDisabled()));
        } else {
            Messenger.edit((ButtonInteractionEvent) session.getNewEvent(),
                    EmbedFactory.cancelResponse(this), List.of(((ButtonInteractionEvent) session.getNewEvent()).getMessage().getActionRows().get(0).asDisabled()));
        }
        return true;
    }

    public boolean itemIsBuyable() {
        if(item.getClass().getAnnotation(ItemProperties.class).shopPrice() > 0.0) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.ITEM_NOT_BUYABLE, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name());
        return false;
    }

    public boolean hasEnoughMoney() {
        if(user.getBalance() >= price) {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.NOT_ENOUGH_MONEY);
        return false;
    }

    public boolean hasNoBuyCooldown() {
        if(item.getClass().getSimpleName().equals("Junk") || item.getClass().getSimpleName().equals("Metal") || item.getClass().getSimpleName().equals("Jewelry")) {
            if(!user.getCooldowns().containsKey(Cooldown.Type.BUY_VALUABLES) || user.getCooldown(Cooldown.Type.BUY_VALUABLES).isExpired()) {
                user.getCooldowns().remove(Cooldown.Type.BUY_VALUABLES);
                return true;
            }
        } else {
            return true;
        }
        response = EmbedFactory.errorResponse(this, Messages.Errors.COOLDOWN_NOT_UP, Cooldown.Type.BUY_VALUABLES.getName(), user.getCooldown(Cooldown.Type.BUY_VALUABLES).getExpireTime().toEpochSecond());
        return false;
    }

    public boolean amountIsCorrect() {
        if(item.getClass().getSimpleName().equals("Junk") || item.getClass().getSimpleName().equals("Metal") || item.getClass().getSimpleName().equals("Jewelry")) {
            if(amount <= 250) {
                return true;
            }
            response = EmbedFactory.errorResponse(this, Messages.Errors.VALUABLES_MAX_AMOUNT, Item.emoji(item.getClass()), item.getClass().getAnnotation(ItemProperties.class).name());
            return false;
        } else {
            return true;
        }
    }
}
