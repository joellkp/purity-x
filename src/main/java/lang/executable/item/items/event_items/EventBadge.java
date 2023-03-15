package lang.executable.item.items.event_items;

import io.messenger.EmbedFactory;
import io.messenger.Messages;
import io.messenger.Messenger;
import lang.executable.command.user_commands.UseItemCommand;
import lang.executable.item.Item;
import lang.executable.item.ItemProperties;

@ItemProperties(
        name = "Event Abzeichen",
        alias = { "eventbadge" },
        emote = "<:icon_400196:400196>",
        description = " ",
        imageUrl = "https://example.invalid/resource/371"
)
public class EventBadge extends Item {

    public EventBadge() {}

    public EventBadge(int amount) {
        super(amount);
    }

    public EventBadge(UseItemCommand command) {
        super(command);
    }

    @Override
    public Item newInstance() {
        return new EventBadge();
    }

    @Override
    public Item newInstance(UseItemCommand command) {
        return new EventBadge(command);
    }

    @Override
    public boolean isEligible() {
        return true;
    }

    @Override
    public boolean use() {
        Messenger.respond(event, EmbedFactory.errorResponse(command, Messages.Errors.ITEM_NOT_USABLE, this.getClass().getAnnotation(ItemProperties.class).emote(), this.getClass().getAnnotation(ItemProperties.class).name()), true);
        return false;
    }

    @ItemProperties(
            name = "2021 Weihnachten",
            alias = { "eventbadge1christmas2021" },
            emote = "value_413",
            description = " ",
            imageUrl = "https://example.invalid/resource/371"
    )
    public static class EventBadge1Christmas2021 extends EventBadge {

        public EventBadge1Christmas2021() {}

        public EventBadge1Christmas2021(int amount) {
            super(amount);
        }

        @Override
        public Item newInstance() {
            return new EventBadge1Christmas2021();
        }

    }

    @ItemProperties(
            name = "2022 Neujahr",
            alias = { "eventbadge2newyear2022" },
            emote = "value_414",
            description = " ",
            imageUrl = "https://example.invalid/resource/371"
    )
    public static class EventBadge2NewYear2022 extends EventBadge {

        public EventBadge2NewYear2022() {}

        public EventBadge2NewYear2022(int amount) {
            super(amount);
        }

        @Override
        public Item newInstance() {
            return new EventBadge2NewYear2022();
        }

    }

    @ItemProperties(
            name = "2022 Halloween",
            alias = { "eventbadge2halloween2022" },
            emote = "value_482",
            description = " ",
            imageUrl = "https://example.invalid/resource/483"
    )
    public static class EventBadge2Halloween2022 extends EventBadge { // EventBadge3..

        public EventBadge2Halloween2022() {}

        public EventBadge2Halloween2022(int amount) {
            super(amount);
        }

        @Override
        public Item newInstance() {
            return new EventBadge2Halloween2022();
        }
    }

    @ItemProperties(
            name = "1. Jubiläum",
            alias = { "eventbadge1styear" },
            emote = "<:icon_400114:400114>",
            description = " ",
            imageUrl = "https://example.invalid/resource/484"
    )
    public static class EventBadge4Anniv1 extends EventBadge {

        public EventBadge4Anniv1() {}

        public EventBadge4Anniv1(int amount) {
            super(amount);
        }

        @Override
        public Item newInstance() {
            return new EventBadge4Anniv1();
        }
    }
}

