package lang.executable.item.items.clan_items;

import lang.executable.command.clan_commands.ClanCommand;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;

public abstract class ClanItem extends Item {

    protected transient ClanCommand clanCommand;

    public ClanItem() {}

    public ClanItem(int amount) {
        super(amount);
    }

    public ClanItem(UseItemCommand command) {
        super(command);
        this.clanCommand = new ClanCommand(command.getEvent());
    }

}
