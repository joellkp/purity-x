package lang.executable.item.items.functional_items;

import io.messenger.EmbedFactoryOld;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@ItemProperties(
        name = "Hinweis 283",
        alias = { "xpboost", "xp boost", "ansehens boost", "ansehensboost", "ansehens-boost" },
        emote = "value_257",
        description = " ",
        sellValue = 2500.0,
        shopPrice = 10000.0
)
public class XpBoost extends Item {

    public XpBoost() {}

    public XpBoost(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new XpBoost();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new XpBoost(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(!user.getCooldowns().containsKey(CooldownType.XP_BOOST)) {
            user.setXpMultiplier(user.getXpMultiplier() * 1.5);
            user.getCooldowns().put(CooldownType.XP_BOOST, new Cooldown(CooldownType.XP_BOOST));
        } else {
            user.getCooldown(CooldownType.XP_BOOST).extend(CooldownType.XP_BOOST.getDuration());
        }
        event.replyEmbeds(EmbedFactoryOld.dummy("Hinweis 284" + user.getCooldown(CooldownType.XP_BOOST).getExpireTime())).queue();
        return true;
    }
}
