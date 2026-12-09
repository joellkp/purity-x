package lang.executable.command.user_commands;

import constants.Constants;
import lang.Server;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "ping",
        permissions = Executable.Permissions.USER,
        description = "Pinge eine Rolle, um mit Leuten, die diese besitzen, zu reden oder spielen!",
        optionType = {OptionType.STRING},
        optionName = {"rolle"},
        optionDesc = {"Die Rolle, die gepingt werden soll"},
        optionRequired = {true},
        optionChoices = {
            "League of Legends, Teamfight Tactics, Genshin Impact, Sea of Thieves, Valorant, Minecraft, Age of Empires, Pokémon, osu!, Apex Legends, Final Fantasy, Mario Kart, Party-Games"
        },
        embed = "Ping")
public class PingCommand extends UserCommand {

    public PingCommand() {}

    public PingCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new PingCommand(event);
    }

    @Override
    public boolean isEligible() {
        return cooldownUp(Cooldown.Type.PING_COMMAND);
    }

    @Override
    public boolean use() {
        Constants.ReactionRoles role =
                Constants.ReactionRoles.getEnumByLabel(event.getOption("rolle").getAsString());
        long id = server.getRoleMap().get(Server.IdKeys.ROLE_BUTTON_MAP).get(role.toString());

        event.reply("<@&%d> (%s)".formatted(id, event.getOption("rolle").getAsString()))
                .queue();
        user.getCooldowns().put(Cooldown.Type.PING_COMMAND, new Cooldown(Cooldown.Type.PING_COMMAND));
        return true;
    }
}
