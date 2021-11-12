package lang.executable.item;

import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

public interface ItemFactory {

    Item newInstance();

    Item newInstance(SlashCommandEvent event);

}
