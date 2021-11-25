package lang.executable.command.clan_commands;

import io.messenger.EmbedFactoryOld;
import lang.executable.Permissions;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "claninfo",
        permissions = Permissions.USER,
        description = "Lasse dir eine Übersicht über einen Clan anzeigen.",
        optionType = OptionType.STRING,
        optionName = "clan",
        optionDesc = "(Optional) Der Clan, dessen Übersicht du sehen willst"
)
public class ClanInfoCommand extends ClanCommand {

    public ClanInfoCommand() {}

    public ClanInfoCommand(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Command newInstance(SlashCommandEvent event) {
        return new ClanInfoCommand(event);
    }

    @Override
    public boolean isEligible() {
        return clanExists();
    }

    @Override
    public boolean use() {
        StringBuilder memberList = new StringBuilder("\n" + event.getGuild().retrieveMemberById(clan.getOwnerId()).complete().getAsMention() + "Hinweis 179");
        for(var entry : clan.getClanMemberMap().entrySet()) {
            if(entry.getKey() != clan.getOwnerId()) {
                memberList.append("\n" + event.getGuild().retrieveMemberById(entry.getKey()).complete().getAsMention() + " - `" + entry.getValue().name() + "`");
            }
        }
        event.replyEmbeds(EmbedFactoryOld.dummy("Hinweis 180" + clan.getName() + "Hinweis 181" + clan.getClanXpAmount() + "value_182" + memberList + "Hinweis 183" + clan.getTag() + "Hinweis 184" + clan.getCurrentClanJob().getName())).queue();

        return true;
    }
}
