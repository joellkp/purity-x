package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

@CommandProperties(
        names = { "rates", "r" },
        permissions = Executable.Permissions.USER,
        description = "Lass dir die aktuellen Kurse von Junk, Metall und Schmuck anzeigen.",
        embed = "Aktuelle Kurse"
)
public class RateShowCommand extends Command {

    public RateShowCommand() {}

    public RateShowCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new RateShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.rateShow(this), false);
        return true;
    }
}
