package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Ansehens-Boost",
        alias = { "xpboost", "xp boost", "ansehens boost", "ansehensboost", "ansehens-boost" },
        emote = "<:icon_400189:400189>", // ":scroll:",
        description = " ",
        sellValue = 2000.0,
        shopPrice = 5000.0,
        imageUrl = "https://example.invalid/resource/380"
)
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
        if(!user.getCooldowns().containsKey(CooldownType.XP_BOOST)) {
            user.setXpMultiplier(user.getXpMultiplier() * 1.5);
            user.getCooldowns().put(CooldownType.XP_BOOST, new Cooldown(CooldownType.XP_BOOST, CooldownType.XP_BOOST.getDuration().multipliedBy(amount)));
        } else {
            user.getCooldown(CooldownType.XP_BOOST).extend(CooldownType.XP_BOOST.getDuration().multipliedBy(amount));
        }
        Messenger.respond(event, EmbedFactory.successResponse(command, Messages.XPBOOST_SUCCESS, amount, XpBoost.class.getAnnotation(ItemProperties.class).emote(), user.getCooldown(CooldownType.XP_BOOST).getExpireTime().toEpochSecond()), false);
        user.removeItemFromInventory(this, amount - 1);
        return true;
    }
}
