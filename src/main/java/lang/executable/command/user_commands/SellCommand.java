package lang.executable.command.user_commands;

import io.messenger.EmbedFactory;
import lang.Server;
import lang.User;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.Permissions;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import lang.executable.item.Item;
import lang.executable.item.ItemHandler;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.components.Button;
import util.CommandUtil;
import util.MathUtil;

import java.math.BigDecimal;

@CommandProperties(
        names = "sell",
        permissions = Permissions.USER,
        description = "Verkaufe Items für Geld.",
        optionType = { OptionType.STRING, OptionType.NUMBER },
        optionName = { "item", "amount" },
        optionDesc = { "Item", "Menge" },
        optionRequired = { true, false }
)
public class SellCommand extends UserCommand  {

    private Item item;
    private int amount;

    public SellCommand() {}

    public SellCommand(SlashCommandEvent event) {
        super(event);
        String itemName = event.getOptionsByName("item").get(0).getAsString().toLowerCase();
        item = ItemHandler.itemExists(itemName) ? ItemHandler.makeItem(itemName) : null;
        amount = event.getOptionsByName("amount").isEmpty() ? 1 : (int) event.getOptionsByName("amount").get(0).getAsDouble();
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new SellCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(user.getItemAmount(item) >= amount) {

            double money = 0.0;

            switch(item.getClass().getSimpleName()) {
                case "Junk" -> money = server.getRateManager().getJunkRate() * amount;
                case "Metal" -> money = server.getRateManager().getMetalRate() * amount;
                case "Jewelry" -> money = server.getRateManager().getJewelryRate() * amount;
                default -> money = item.getClass().getAnnotation(ItemProperties.class).sellValue() * amount;
            }

            if(amount <= 0) {
                event.replyEmbeds(EmbedFactory.embedSellMessageError()).queue();
                return false;
            }
            if(money <= 0.0) {
                event.replyEmbeds(EmbedFactory.embedSellMessageError()).queue();
                return false;
            }

            String name = item.getClass().getAnnotation(ItemProperties.class).name();
            String emote = item.getClass().getAnnotation(ItemProperties.class).emote();
            event.replyEmbeds(EmbedFactory.embedSellMessageDefault(amount, name, emote, money))
                    .addActionRow(
                            Button.success("Hinweis 185" + money, "Verkaufen"),
                            Button.danger("Hinweis 186" + money, "Abbrechen"))
                    .queue((reply) -> {
                        long interactionId = reply.getInteraction().getIdLong();
                        session = new Session(user.getUserId(), event, this, interactionId, null, SessionResponseType.BUTTON);
                    });
        }
        return true;
    }

    @Override
    public void reply() {

    }

    @Override
    public boolean state_0() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();
        String buttonId = newEvent.getButton().getId();

        String name = item.getClass().getAnnotation(ItemProperties.class).name();
        String emote = item.getClass().getAnnotation(ItemProperties.class).emote();

        if(buttonId.startsWith("y") && user.getItemAmount(item) >= amount ) {

            double money = Double.parseDouble(buttonId.split(" ")[1]);
            item.sell(user, amount, money);

            if(item.getClass() == Junk.class || item.getClass() == Metal.class || item.getClass() == Jewelry.class) {
                server.getRateManager().changeRate(item, amount, true);
            }

            newEvent.editMessageEmbeds(EmbedFactory.embedSellMessageSuccess(amount, name, emote, money))
                    .setActionRow(
                            Button.success("y", "Verkaufen").asDisabled(),
                            Button.danger("n", "Abbrechen").asDisabled())
                    .queue();

        } else {

            String title = "Hinweis 47";

            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(title))
                    .setActionRow(
                            Button.success("y", "Verkaufen").asDisabled(),
                            Button.danger("n", "Abbrechen").asDisabled())
                    .queue();

        }

        return true;
    }
}
