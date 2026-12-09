package lang.executable.command.moderation_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Giveaway;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;

@CommandProperties(
        names = "giveaway",
        permissions = {Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR},
        description = "[MOD-Befehl]",
        optionType = {OptionType.STRING, OptionType.NUMBER, OptionType.NUMBER, OptionType.STRING},
        optionName = {"preis", "siegeranzahl", "mindestlevel", "dauer"},
        optionDesc = {"Preis", "Siegeranzahl", "Mindestlevel", "Dauer (in h oder per Timestamp)"},
        optionRequired = {true, false, false, false},
        optionRange = {"", "", "0,", ""},
        embed = "Giveaway")
public class GiveawayCommand extends ModerationCommand {

    private String price;
    private int winnersAmount;
    private int minLevel;
    private Duration duration;
    private OffsetDateTime date;

    public GiveawayCommand() {}

    public GiveawayCommand(SlashCommandInteractionEvent event) {
        super(event);
        this.price = event.getOption("preis").getAsString();
        this.winnersAmount = event.getOptionsByName("siegeranzahl").isEmpty()
                ? 1
                : (int) event.getOption("siegeranzahl").getAsDouble();
        this.minLevel = event.getOptionsByName("mindestlevel").isEmpty()
                ? 0
                : (int) event.getOption("mindestlevel").getAsDouble();
        if (event.getOptionsByName("dauer").isEmpty()) {
            this.duration = null;
        } else {
            String duration = event.getOption("dauer").getAsString();
            if (duration.startsWith("<t:") || duration.startsWith("t:")) {
                this.date = OffsetDateTime.of(
                        LocalDateTime.ofEpochSecond(Long.parseLong(duration.split(":")[1]), 0, ZoneOffset.UTC),
                        ZoneOffset.UTC);
            } else {
                this.duration = Duration.ofHours(Long.parseLong(duration));
            }
        }
    }

    @Override
    public Command newInstance(SlashCommandInteractionEvent event) {
        return new GiveawayCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Giveaway giveaway = new Giveaway(
                server.getServerId(),
                event.getMessageChannel().getIdLong(),
                price,
                winnersAmount,
                minLevel,
                duration,
                date);
        Message message = event.getChannel()
                .sendMessageEmbeds(EmbedFactory.giveawayEmbed(giveaway))
                .setComponents(ActionRowFactory.giveawayEnterButton())
                .complete();
        Messenger.respond(event, EmbedFactory.teamEmbed(this, Messages.Team.GIVEAWAY), true);
        server.getGiveaways().put(message.getIdLong(), giveaway);
        return true;
    }
}
