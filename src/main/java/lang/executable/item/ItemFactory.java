package lang.executable.item;

import lang.executable.command.user_commands.UseItemCommand;

public interface ItemFactory {

    Item newInstance();

    Item newInstance(UseItemCommand command);

}
