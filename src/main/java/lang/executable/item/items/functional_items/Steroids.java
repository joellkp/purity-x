package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Cooldown;

@ItemProperties(
        name = "Steroide",
        alias = {"steroids", "str", "steroid"},
        emote = "💪", // ":scroll:",
        description = " ",
        usable = true,
        sellValue = 1000.0,
        shopPrice = 2500.0)
public class Steroids extends FunctionalItem {

    public Steroids() {}

    public Steroids(int amount) {
        super(amount);
    }

    public Steroids(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new Steroids();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new Steroids(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        if (!user.getCooldowns().containsKey(Cooldown.Type.STEROIDS)
                || user.getCooldown(Cooldown.Type.STEROIDS).isExpired()) {
            user.getCooldowns()
                    .put(
                            Cooldown.Type.STEROIDS,
                            new Cooldown(
                                    Cooldown.Type.STEROIDS,
                                    Cooldown.Type.STEROIDS.getDuration().multipliedBy(amount)));
        } else {
            user.getCooldown(Cooldown.Type.STEROIDS)
                    .extend(Cooldown.Type.STEROIDS.getDuration().multipliedBy(amount));
        }
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        command,
                        Messages.STEROIDS_SUCCESS,
                        amount,
                        Item.emoji(Steroids.class),
                        user.getCooldown(Cooldown.Type.STEROIDS).getExpireTime().toEpochSecond()),
                false);
        user.removeItemFromInventory(this, amount - 1);
        return true;
    }
}
