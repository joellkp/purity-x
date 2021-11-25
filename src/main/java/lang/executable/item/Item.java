package lang.executable.item;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import lang.Server;
import lang.User;
import lang.clans.ClanRoles;
import lang.executable.Executable;
import lang.executable.command.user_commands.UseItemCommand;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

import java.io.IOException;

@ItemProperties(
        name = "Template",
        alias = "Aliase",
        emote = "Emote",
        description = "Description",
        sellValue = 1.0,
        shopPrice = 1.0
)
public abstract class Item extends Executable implements ItemFactory {

    protected transient SlashCommandEvent event;
    protected transient Server server;
    protected transient User user;
    private int amount = 1;

    public Item() {}

    public Item(SlashCommandEvent event) {
        super();
        this.event = event;
        this.server = Server.servers.get(event.getGuild().getIdLong());
        this.user = server.getUsers().get(event.getUser().getIdLong());
    }

    public void sell(User user, int amount, double money) {
        user.removeItemFromInventory(this, amount);
        user.setBalance(user.getBalance() + money);
    }

    public void buy(User user, int amount, double price) {
        user.setBalance(user.getBalance() - price);
        user.addItemToInventory(this, amount);
    }

    public static class ItemAdapter extends TypeAdapter<Item> {

        @Override
        public Item read(JsonReader in) throws IOException {
            in.beginObject();
            String itemName = null;
            int amount = 1;

            while (in.hasNext()) {
                switch(in.nextName()) {
                    case "item_name" -> itemName = in.nextString();
                    case "amount" -> amount = in.nextInt();
                }
            }
            in.endObject();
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

    public Item(int amount) {
        this.amount = amount;
    }

    public static Item fromString(String string) {
        return ItemHandler.makeItem(string).newInstance();
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
