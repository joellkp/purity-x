package lang.executable.command.moderation_commands;

import io.messenger.Messenger;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lang.executable.command.info_commands.InfoCommand;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.requests.RestAction;

public abstract class ModerationCommand extends InfoCommand {

    public ModerationCommand() {}

    public ModerationCommand(SlashCommandInteractionEvent event) {
        super(event);
    }

    protected void confirmModeration(
            Supplier<RestAction<Void>> request,
            Runnable applyState,
            Supplier<MessageEmbed> result,
            Runnable notifyMember) {
        event.deferReply(true)
                .queue(hook -> afterConfirmation(
                        () -> request.get().submit(),
                        () -> {
                            applyState.run();
                            return result.get();
                        },
                        message -> hook.editOriginalEmbeds(message).queue(),
                        message -> Messenger.log(server, message),
                        notifyMember,
                        () -> hook.editOriginal("Discord hat die Moderationsaktion nicht bestätigt.")
                                .queue()));
    }

    static <T> void afterConfirmation(
            Supplier<CompletableFuture<Void>> request,
            Supplier<T> confirmed,
            Consumer<T> reply,
            Consumer<T> log,
            Runnable notifyMember,
            Runnable rejected) {
        CompletableFuture<Void> pending;
        try {
            pending = request.get();
        } catch (RuntimeException error) {
            rejected.run();
            return;
        }
        pending.whenComplete((ignored, error) -> {
            if (error != null) {
                rejected.run();
                return;
            }
            T result = confirmed.get();
            reply.accept(result);
            log.accept(result);
            notifyMember.run();
        });
    }
}
