package lang.executable.item.items.self_items;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Session;
import net.dv8tion.jda.api.interactions.components.ActionRow;

import java.util.List;

@ItemProperties(
        name = "Farbwähler II",
        alias = { "farbwähler 2", "fw2", "colorchooser 2", "colorchooser ii", "colorchooser2" },
        emote = "<:icon_400018:400018>", //":paintbrush:",
        description = " ",
        usable = true,
        sellValue = 5000.0,
        shopPrice = 25000.0,
        imageUrl = "https://example.invalid/resource/490"
)
public class ColorChooser2 extends ColorChooser1 {

    public ColorChooser2() {}

    public ColorChooser2(int amount) {
        super(amount);
    }

    public ColorChooser2(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ColorChooser2();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ColorChooser2(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        ActionRow selectMenu = ActionRowFactory.colorChooserSelection(2, this, selectedOption);
        response = EmbedFactory.askResponse(command, Messages.COLORCHOOSER_QUESTION);

        Messenger.respond(this, event, response, List.of(selectMenu), Session.ResponseType.SELECTION);

        return false;
    }

    @Override
    public boolean state_0() {
        if(session.getReceivedResponseType().equals(Session.ResponseType.SELECTION)) {
            return state_0Selection(2);
        } else {
            user.removeItemFromInventory(new ColorChooser2(), 1);
            return state_0Button();
        }
    }
}
