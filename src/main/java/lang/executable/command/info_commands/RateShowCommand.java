package lang.executable.command.info_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;

@CommandProperties(
        names = "rates",
        permissions = Permissions.USER,
        description = "Lass dir die aktuellen Kurse von Junk, Metall und Schmuck anzeigen.",
        embed = "Aktuelle Kurse"
)
public class RateShowCommand extends Command {

    public RateShowCommand() {}

    public RateShowCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new RateShowCommand(event);
    }

    @Override
    public boolean isEligible() {
        return userIsNotBot();
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.rateShow(this, server), false);
        return true;
    }
}
