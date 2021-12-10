package lang.executable.command.clan_commands;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.executable.cooldown.Cooldown;
import lang.executable.cooldown.CooldownType;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.Duration;

@CommandProperties(
        names = { "clanwork", "cw" },
        permissions = Permissions.USER,
        description = "Arbeite für den Job eines Clans, um seine Gesamtdauer zu reduzieren.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "Der Clan, für den du arbeiten willst",
        embed = "Clan Arbeit"
)
public class ClanWorkCommand extends ClanCommand {

    public ClanWorkCommand() {}

    public ClanWorkCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanWorkCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists()
                && userInClan(user.getUserId())
                && clanHasJob()
                && cooldownUp(user.getCooldown(CooldownType.CLAN_WORK));
    }

    @Override
    public boolean use() {
        clan.getCurrentClanJobEnd().reduce(Duration.ofMinutes(15));
        user.getCooldowns().put(CooldownType.CLAN_WORK, new Cooldown(CooldownType.CLAN_WORK));
        Messenger.respond(event, EmbedFactory.successResponse(this, Messages.CLAN_WORK_SUCCESS, clan.getName(), clan.getCurrentClanJob().getName(), clan.getCurrentClanJobEnd().getExpireTime().toEpochSecond()), false);
        return true;
    }
}
