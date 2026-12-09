package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "ids",
        permissions = {Executable.Permissions.ADMIN},
        description = "[ADMIN-Befehl]",
        optionType = {OptionType.STRING},
        optionName = {"type"},
        optionDesc = {"Type"},
        optionRequired = {false},
        embed = "IDs anzeigen")
public class IdShowCommand extends AdminCommand {

    private Server.IdKeys type = null;

    public IdShowCommand() {}

    public IdShowCommand(SlashCommandInteractionEvent event) {
        super(event);
        type = event.getOptionsByName("type").isEmpty()
                ? null
                : Server.IdKeys.valueOf(event.getOption("type").getAsString());
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new IdShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Map<Server.IdKeys, LinkedList<Long>> ids = server.getIdMap();
        String list = "";

        if (type == null) {
            for (Server.IdKeys key : ids.keySet()) {
                if (!ids.get(key).isEmpty() && !ids.get(key).get(0).equals(0L)) {
                    list = list.concat(formatIds(key, ids.get(key)));
                }
            }
            response = EmbedFactory.teamEmbed(this, Messages.Team.IDS, list);
        } else {
            list = formatIds(type, ids.get(type));
            response = EmbedFactory.teamEmbed(this, Messages.Team.IDSHOW, type.toString(), list);
        }

        Messenger.respond(event, response, false);
        return true;
    }

    public static String formatIds(Server.IdKeys type, List<Long> ids) {
        return "\n`%s` : `%s`"
                .formatted(type, ids.stream().map(Object::toString).collect(Collectors.joining("`, `")));
    }
}
