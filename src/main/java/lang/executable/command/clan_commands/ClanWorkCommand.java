package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Cooldown;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = {"clanwork", "cw"},
        permissions = Executable.Permissions.USER,
        description = "Arbeite für den Job eines Clans, um seine Gesamtdauer zu reduzieren.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Der Clan, für den du arbeiten willst",
        optionAutocomplete = {true},
        embed = "Clan Arbeit")
public class ClanWorkCommand extends ClanCommand {

    public ClanWorkCommand() {}

    public ClanWorkCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new ClanWorkCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists()
                && userInClan(user.getUserId())
                && clanHasJob()
                && cooldownUp(user.getCooldown(Cooldown.Type.CLAN_WORK));
    }

    @Override
    public boolean use() {
        int reducedAmount = user.getCooldowns().containsKey(Cooldown.Type.STEROIDS) ? 30 : 15;
        clan.getCurrentClanJobEnd().reduce(Duration.ofMinutes(reducedAmount));
        user.getCooldowns().put(Cooldown.Type.CLAN_WORK, new Cooldown(Cooldown.Type.CLAN_WORK));
        Messenger.respond(
                event,
                EmbedFactory.successResponse(
                        this,
                        Messages.CLAN_WORK_SUCCESS,
                        clan.getName(),
                        clan.getCurrentClanJob().getName(),
                        reducedAmount,
                        clan.getCurrentClanJobEnd().getExpireTime().toEpochSecond()),
                false);
        return true;
    }
}
