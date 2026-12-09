package lang.executable.command.moderation_commands;

import io.messenger.ActionRowFactory;
import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import lang.executable.Executable;
import lang.executable.command.Command;
import lang.executable.command.CommandProperties;
import lang.time.Poll;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import util.EmbedUtil;

@CommandProperties(
        names = "poll",
        permissions = {Executable.Permissions.ADMIN, Executable.Permissions.MODERATOR, Executable.Permissions.ANALYST},
        description = "[MOD-Befehl]",
        optionType = {
            OptionType.STRING,
            OptionType.NUMBER,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
            OptionType.STRING,
        },
        optionName = {"frage", "stimmen", "dauer", "antwort1", "antwort2", "antwort3", "antwort4", "antwort5"},
        optionDesc = {
            "Frage",
            "Stimmen",
            "Dauer (in h oder per Timestamp)",
            "Antwort 1",
            "Antwort 2",
            "Antwort 3",
            "Antwort 4",
            "Antwort 5"
        },
        optionRequired = {true, false, false, false, false, false, false, false},
        optionRange = {"", "1,", "", "", "", "", "", ""},
        embed = "Umfrage")
public class PollCommand extends ModerationCommand {

    private String description;
    private int voteAmount;
    private Duration duration;
    private LinkedHashMap<String, String> choices = new LinkedHashMap<>();
    private OffsetDateTime date;
    private final java.util.Set<Long> temporaryEmojiIds = new java.util.HashSet<>();

    public PollCommand() {}

    public PollCommand(SlashCommandInteractionEvent event) {
        super(event);
        this.description = event.getOption("frage").getAsString();
        this.voteAmount = event.getOptionsByName("stimmen").isEmpty()
                ? 1
                : (int) event.getOption("stimmen").getAsDouble();
        for (int i = 1; i <= 5; i++) {
            if (!event.getOptionsByName("antwort" + i).isEmpty()) {
                String[] choice = event.getOption("antwort" + i).getAsString().split(" - ");
                var original = Emoji.fromFormatted(choice[1]);
                var copy = EmbedUtil.emoteCopy(original, "X_");
                choices.put(choice[0], copy.getFormatted());
                if (copy instanceof net.dv8tion.jda.api.entities.emoji.CustomEmoji custom
                        && !copy.getFormatted().equals(original.getFormatted())) {
                    temporaryEmojiIds.add(custom.getIdLong());
                }
            }
        }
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
        return new PollCommand(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Poll poll = new Poll(
                server.getServerId(),
                event.getMessageChannel().getIdLong(),
                description,
                voteAmount,
                choices,
                duration,
                date);
        poll.setTemporaryEmojiIds(temporaryEmojiIds);
        Message message = event.getMessageChannel()
                .sendMessageEmbeds(EmbedFactory.pollEmbed(poll))
                .setComponents(ActionRowFactory.pollButtons(poll, false))
                .complete();
        Messenger.respond(event, EmbedFactory.teamEmbed(this, Messages.Team.POLL), true);
        server.getPolls().put(message.getIdLong(), poll);
        return true;
    }
}
