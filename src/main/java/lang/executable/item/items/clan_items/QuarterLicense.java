package lang.executable.item.items.clan_items;

import io.messenger.EmbedFactory;
import lang.clans.Clan;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;
import lang.executable.sessions.Session;
import lang.executable.sessions.SessionResponseType;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Category;
import net.dv8tion.jda.api.entities.TextChannel;
import net.dv8tion.jda.api.events.interaction.ButtonClickEvent;
import net.dv8tion.jda.api.events.interaction.SlashCommandEvent;
import net.dv8tion.jda.api.interactions.components.ActionRow;
import net.dv8tion.jda.api.interactions.components.Button;

import java.util.EnumSet;

@ItemProperties(
        name = "option_260",
        alias = { "quarterlicense", "quli" },
        emote = "value_257",
        description = " ",
        sellValue = 5000.0,
        shopPrice = 10000.0
)
public class QuarterLicense extends Item {

    public QuarterLicense() {}

    public QuarterLicense(SlashCommandEvent event) {
        super(event);
    }

    @Override
    public Item newInstance() {
        return new QuarterLicense();
    }

    @Override
    public Item newInstance(SlashCommandEvent event) {
        return new QuarterLicense(event);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        if(server.getClanIdMap().containsKey(event.getUser().getIdLong())) {

            Clan clan = server.getClanIdMap().get(event.getUser().getIdLong());
            if(clan.getRoleId() == 0) {

                event.replyEmbeds(EmbedFactory.embedNoClantagSet(event.getUser())).queue();
                return false;

            }


            if(clan.getUserLimit() == 5) {

                event.replyEmbeds(EmbedFactory.embedQuarterLicenseConfirm(clan, event.getUser()))
                        .addActionRow(
                                Button.success("y", "Bestätigen"),
                                Button.danger("n", "Abbrechen"))
                        .queue((reply) -> {
                            long interactionId = reply.getInteraction().getIdLong();
                            session = new Session(user.getUserId(), event, this, interactionId, null, SessionResponseType.BUTTON);
                        });
            } else {
                event.replyEmbeds(EmbedFactory.embedQuarterLicenseAlreadyUsed(clan, event.getUser())).queue();
            }
        } else {
            event.replyEmbeds(EmbedFactory.embedNotOwnClan(event.getUser())).queue();
        }
        return false;
    }

    @Override
    public void reply() {

    }

    @Override
    public boolean state_0() {

        ButtonClickEvent newEvent = (ButtonClickEvent) session.getNewEvent();

        if(newEvent.getButton().getId().startsWith("y")) {
            Clan clan = server.getClanIdMap().get(newEvent.getUser().getIdLong());
            long clanCategoryId = server.getClanCategoryId();
            Category clanCategory = newEvent.getGuild().getCategoryById(clanCategoryId);

            TextChannel channel = newEvent.getGuild().createTextChannel(clan.getName() + "-clanchannel", clanCategory)
                            .addPermissionOverride(newEvent.getGuild().getPublicRole(), null, EnumSet.of(Permission.VIEW_CHANNEL))
                            .addRolePermissionOverride(clan.getRoleId(), EnumSet.of(Permission.VIEW_CHANNEL), null)
                            .addMemberPermissionOverride(clan.getOwnerId(), EnumSet.of(Permission.MANAGE_CHANNEL), null)
                            .complete();
            clan.setTextMessageChannelId(channel.getIdLong());
            clan.setUserLimit(10);

            newEvent.editMessageEmbeds(EmbedFactory.embedQuarterLicenseSuccess(clan, newEvent.getUser(), channel.getAsMention()))
                    .setActionRow(
                            Button.success("y", "Bestätigen").asDisabled(),
                            Button.danger("n", "Abbrechen").asDisabled())
                    .queue();

            user.removeItemFromInventory(new QuarterLicense(), 1);

        } else {

            String title = "Hinweis 104" + newEvent.getUser().getName();
            newEvent.editMessageEmbeds(EmbedFactory.embedMessageCancel(newEvent.getUser().getAvatarUrl(), title))
                    .setActionRows(
                            ActionRow.of(
                                    Button.success("y", "Bestätigen").asDisabled(),
                                    Button.danger("n", "Abbrechen").asDisabled()))
                    .queue();

        }

        return true;
    }
}
