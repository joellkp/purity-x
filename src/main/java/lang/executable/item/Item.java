package lang.executable.item;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import constants.BotConfig;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import java.io.IOException;
import lang.PurityBot;
import lang.Server;
import lang.User;
import lang.executable.Executable;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

@ItemProperties(
        name = "Template",
        alias = "Aliase",
        emote = "📦",
        description = "Description",
        sellValue = 1.0,
        shopPrice = 1.0)
public abstract class Item extends Executable implements ItemFactory {

    protected transient SlashCommandInteractionEvent event;
    protected transient UseItemCommand command;
    protected transient Server server;
    protected transient User user;
    protected transient MessageEmbed response;
    private int amount = 1;

    public Item() {}

    public Item(int amount) {
        this.amount = amount;
    }

    public Item(UseItemCommand command) {
        super();
        this.event = command.getEvent();
        this.server = command.getServer();
        this.user = command.getUser();
        this.command = command;
    }

    public static class ItemAdapter extends TypeAdapter<Item> {
        @Override
        public Item read(JsonReader in) throws IOException {
            in.beginObject();
            String itemName = null;
            int amount = 1;

            while (in.hasNext()) {
                switch (in.nextName()) {
                    case "item_name" -> itemName = in.nextString();
                    case "amount" -> amount = in.nextInt();
                    default -> in.skipValue();
                }
            }
            in.endObject();
            if (itemName == null || !ItemHandler.itemExists(itemName)) {
                throw new IOException("Unknown inventory item in saved data");
            }
            Item item = ItemHandler.makeItem(itemName);
            item.setAmount(amount);
            return item;
        }

        @Override
        public void write(JsonWriter jsonWriter, Item item) throws IOException {
            jsonWriter.beginObject();
            jsonWriter.name("item_name");
            jsonWriter.value(item.getClass().getSimpleName());
            jsonWriter.name("amount");
            jsonWriter.value(item.getAmount());
            jsonWriter.endObject();
        }
    }

    public boolean userHasItemAmount(int amount) {
        if (user.getItemAmount(this) >= amount && amount > 0) {
            return true;
        }
        response = EmbedFactory.errorResponse(
                command,
                Messages.Errors.NOT_ENOUGH_ITEMS,
                emoji(getClass()),
                properties().name(),
                amount);
        return false;
    }

    public ItemProperties properties() {
        return getClass().getAnnotation(ItemProperties.class);
    }

    public boolean hasMarketRate() {
        return getClass() == Junk.class || getClass() == Metal.class || getClass() == Jewelry.class;
    }

    public static String emoji(Class<?> type) {
        return BotConfig.text(
                "emoji.item." + type.getSimpleName(),
                type.getAnnotation(ItemProperties.class).emote());
    }

    public static String imageUrl(Class<?> type) {
        return BotConfig.text("image.item." + type.getSimpleName(), null);
    }

    public static Item fromString(String string) {
        return ItemHandler.makeItem(string).newInstance();
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        if (amount > 0 && amount > this.amount) {
            PurityBot.stats.addAmountItemsGenerated(amount - this.amount);
        } else if (amount == 1 && this.amount == 1) {
            PurityBot.stats.addAmountItemsGenerated(1);
        }
        this.amount = amount;
    }

    public SlashCommandInteractionEvent getEvent() {
        return event;
    }

    public void setEvent(SlashCommandInteractionEvent event) {
        this.event = event;
    }

    public UseItemCommand getCommand() {
        return command;
    }

    public void setCommand(UseItemCommand command) {
        this.command = command;
    }

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public MessageEmbed getResponse() {
        return response;
    }

    public void setResponse(MessageEmbed response) {
        this.response = response;
    }
}
