package lang.executable.item.items.clan_items;

import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Clan-Banner",
        alias = { "value_453", "banner", "clanbanner" },
        emote = "<:icon_400199:400199>",
        description = " ",
        sellValue = 2500.0,
        shopPrice = 0.0,
        imageUrl = "https://example.invalid/resource/368"
)
public class ClanBanner extends ClanItem {

    public ClanBanner() {}

    public ClanBanner(int amount) {
        super(amount);
    }

    public ClanBanner(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new ClanFounder();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new ClanFounder(command);
    }

    @Override
    public boolean isEligible() {
        if(clanCommand.clanExists()
                && clanCommand.userOwnsClan(user.getUserId())
                && clanCommand.usedQuarterExpansion()
                && clanCommand.clanHasUserCount(5)) {
            return true;
        } else {
            if(clanCommand.getResponse() != null) {
                response = clanCommand.getResponse();
            }
            return false;
        }
    }

    @Override
    public boolean use() {



        return true;
    }

}
