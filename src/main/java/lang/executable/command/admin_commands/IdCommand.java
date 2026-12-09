package lang.executable.command.admin_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.util.LinkedList;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "id",
        permissions = {Executable.Permissions.ADMIN},
        description = "[ADMIN-Befehl]",
        optionType = {OptionType.STRING, OptionType.STRING, OptionType.STRING},
        optionName = {"type", "id", "key"},
        optionDesc = {"Type", "ID", "Key"},
        optionRequired = {true, false, false},
        embed = "ID bearbeiten")
public class IdCommand extends AdminCommand {

    private Server.IdKeys type = null;
    private long id = 0;
    private String key = null;

    public IdCommand() {}

    public IdCommand(SlashCommandInteractionEvent event) {
        super(event);
        type = Server.IdKeys.valueOf(event.getOption("type").getAsString());
        id = event.getOptionsByName("id").isEmpty()
                ? 0
                : Long.parseLong(event.getOption("id").getAsString());
        key = event.getOptionsByName("key").isEmpty()
                ? null
                : event.getOption("key").getAsString();
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new IdCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        String g = id == 0 ? "entfernt" : "hinzugefügt";
        String h = "";
        if (key == null) {
            if (type.isMultiValuesAllowed()) {
                if (id == 0) {
                    LinkedList<Long> list = new LinkedList<>();
                    list.add(0L);
                    server.getIdMap().put(type, list);
                } else if (server.getIds(type).contains(id)) {
                    server.getIds(type).remove(id);
                    g = "entfernt";
                } else {
                    server.addId(type, id);
                }
            } else {
                server.addId(type, id);
            }
        } else {
            h = " (Key: `%s`)".formatted(key);
            server.addId(type, id, key);
        }
        response = EmbedFactory.teamEmbed(this, Messages.Team.ID, id, type, g, h);
        Messenger.respond(event, response, true);
        if (type != Server.IdKeys.BLACKLISTED_MEMBER) {
            Messenger.log(server, response);
        }
        return true;
    }
}
