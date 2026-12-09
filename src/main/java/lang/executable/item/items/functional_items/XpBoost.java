package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.time.Cooldown;

@ItemProperties(
        name = "Ansehens-Boost",
        alias = {"xpboost", "xp boost", "ansehens boost", "ansehensboost", "ansehens-boost"},
        emote = "✨", // ":scroll:",
        description = " ",
        usable = true,
        sellValue = 1000.0,
        shopPrice = 2500.0)
public class XpBoost extends FunctionalItem {

    public XpBoost() {}

    public XpBoost(int amount) {
        super(amount);
    }

    public XpBoost(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new XpBoost();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new XpBoost(command);
    }

    @Override
    public boolean isEligible() {
        return userHasItemAmount(amount);
    }

    @Override
    public boolean use() {
        if (!user.getCooldowns().containsKey(Cooldown.Type.XP_BOOST)) {
            user.setXpMultiplier(user.getXpMultiplier() * 2.0);
            user.getCooldowns()
                    .put(
                            Cooldown.Type.XP_BOOST,
                            new Cooldown(
                                    Cooldown.Type.XP_BOOST,
                                    Cooldown.Type.XP_BOOST.getDuration().multipliedBy(amount)));
        } else {
            user.getCooldown(Cooldown.Type.XP_BOOST)
                    .extend(Cooldown.Type.XP_BOOST.getDuration().multipliedBy(amount));
        }
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        command,
                        Messages.XPBOOST_SUCCESS,
                        amount,
                        Item.emoji(XpBoost.class),
                        user.getCooldown(Cooldown.Type.XP_BOOST).getExpireTime().toEpochSecond()),
                false);
        user.removeItemFromInventory(this, amount - 1);
        return true;
    }
}
