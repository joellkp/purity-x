package io.messenger;

import constants.Constants;
import lang.executable.item.ItemProperties;
import lang.executable.item.items.functional_items.ImageLicense;
import lang.executable.item.items.functional_items.Lootbox;
import lang.executable.item.items.functional_items.Pin;
import lang.executable.item.items.functional_items.XpBoost;
import lang.executable.item.items.self_items.ColorChooser1;
import lang.executable.item.items.self_items.ColorChooser2;
import lang.executable.item.items.self_items.ColorChooser3;
import lang.executable.item.items.valuable_items.Jewelry;
import lang.executable.item.items.valuable_items.Junk;
import lang.executable.item.items.valuable_items.Metal;

public enum Messages implements ResponseMessage {

    CANCEL("Der Vorgang wurde abgebrochen."),
    VOICE_USER_LIMIT_SUCCESS("Das Userlimit deines Voicechannels %s wurde erfolgreich auf **%d** gesetzt."),
    VOICE_PERMIT_SUCCESS("Erfolgreich %s zu deinem Voicechannel %s hinzugefügt."),
    VOICE_DENY_SUCCESS("Erfolgreich deinen Voicechannel %s bearbeitet."),
    VOICE_LOCK_SUCCESS("Erfolgreich deinen Voicechannel %s **%s**."),
    VOICE_KICK_SUCCESS("Erfolgreich %s aus deinem Voicechannel entfernt.\nBei Problemen solltest du ein Staff-Mitglied kontaktieren oder ein Support Ticket eröffnen."),
    BIRTHDAY_SET_SUCCESS("Erfolgreich dein Geburtsdatum auf den **%d.%d** gesetzt!"),
    SELL_ITEM_QUESTION("Möchtest du %s `%s` wirklich **%d** mal für `%4$,.2f` %5$s Credits verkaufen?"),
    SELL_ITEM_SUCCESS("Erfolgreich %s `%s` **%d** mal für `%4$,.2f` %5$s Credits verkauft!\n\n> Dein Kontostand beträgt nun `%6$,.2f` %7$s Credits."),
    BUY_ITEM_QUESTION("Möchtest du %s `%s` wirklich **%d** mal für `%4$,.2f` %5$s Credits kaufen?"),
    BUY_ITEM_SUCCESS("Erfolgreich %s `%s` **%d** mal für `%4$,.2f` %5$s Credits gekauft!\n\n> Dein Kontostand beträgt nun `%6$,.2f` %7$s Credits."),
    PAY_SUCCESS("Erfolgreich `%1$,.2f` %2$s Credits an %3$s überwiesen!\n\n> Dein Kontostand beträgt nun `%4$,.2f` %5$s Credits."),
    DIVORCE_QUESTION("Möchtest du dich wirklich von %s scheiden?\n\nHochzeitsdatum: <t:%d:F>"),
    DIVORCE_SUCCESS("Erfolgreich die aktuelle Ehe beendet."),
    CHECKIN_SUCCESS("Erfolgreich *eingecheckt*!\n\n> Täglicher **CheckIn** Lohn: `+%,.2f` %s%s\n\n> Dein Kontostand beträgt nun `%,.2f` %s Credits."),
    CLAN_DELETE_QUESTION("Bist du dir sicher, dass du deinen Clan **%s** mitsamt seiner Mitglieder und Komponenten löschen willst?\n\n*Dieser Vorgang kann nicht rückgängig gemacht werden.*"),
    CLAN_DELETE_SUCCESS("Clan **%s** erfolgreich gelöscht."),
    CLAN_DEMOTE_SUCCESS("Erfolgreich **%s** auf `%s` im Clan **%s** degradiert."),
    CLAN_PROMOTE_SUCCESS("Erfolgreich **%s** auf `%s` im Clan **%s** befördert."),
    CLAN_INVITE_QUESTION("Du wurdest von %s eingeladen, dem Clan **%s** beizutreten.\n\n> Einladung annehmen?"),
    CLAN_INVITE_SUCCESS("Herzlichen Glückwunsch, %s!\nDu bist erfolgreich dem Clan **%s** beigetreten."),
    CLAN_KICK_SUCCESS("%s wurde aus dem Clan **%s** gekickt."),
    CLAN_LEAVE_QUESTION("Willst du wirklich den Clan **%s** verlassen?"),
    CLAN_LEAVE_SUCCESS("Du hast den Clan **%s** erfolgreich verlassen."),
    CLAN_TAG_COLOR_SUCCESS("%s\nErfolgreich die Farbe der Clanrolle des Clans **%s** geändert."),
    CLAN_WORK_SUCCESS("Erfolgreich für den Clan **%s** *%s* gearbeitet und damit die Arbeitszeit um **%d** Minuten verkürzt.\n\n> Clanjob endet nun an <t:%d:F>"),
    CLAN_DISPLAY_TAG_SUCCESS("Der Tag des Clans **%s** wird ab sofort %s."),
    CLAN_JOB_CANCEL("**%s** hat den Job *%s* abgebrochen."),
    CLAN_JOB_SUCCESS("**%s** hat den Job *%s* angefangen zu arbeiten.\n\n> Vorraussichtlich beendet:\n<t:%d:F>"),
    BALANCE_SHOW("%s Credits Kontostand von %s:\n```%,.2f```"),
    REDEEM_SUCCESS("Du hast erfolgreich mit %s die ***Freundes-Werbe-Aktion*** eingelöst!\n\n%s Du erhältst dafür **1** %s `%s`.\n%s %s's Werbe-Anzahl steigt damit auf **%d** und erhält dafür %s."),
    CLANFOUNDER_QUESTION("Du bist dabei, den Clan **%s** zu gründen.\nHier ist eine Vorschau des Clans. Willst du ihn gründen?"),
    CLANFOUNDER_NAME_QUESTION("Du bist dabei, einen Clan zu gründen. Bitte schicke den gewünschten Namen als Nachricht ab. Unten befindet sich eine Vorschau.\nBitte beachte die Kriterien beim Setzen eines Clannamen:\n\n🔹 Muss 3-15 Zeichen beinhalten\n🔹 Darf nur die Buchstaben a-z (inkl. äöü) enthalten\n🔹 Darf nur die Sonderzeichen '.', '-' und Leerzeichen enthalten."),
    CLANFOUNDER_SUCCESS("Herzlichen Glückwunsch!\nDu hast erfolgreich den Clan **%s** gegründet. Lade deine Freunde mit `/claninvite` ein!\nDer nächste Schritt ist, einen %s `Clan-Tag` zu setzen!"),
    CLAN_TAG_QUESTION("Willst du den Tag `%s` für deinen Clan **%s** wirklich setzen?"),
    CLAN_TAG_NAME_QUESTION("Du bist dabei, einen Tag für deinen Clan **%s** zu setzen. Bitte schicke den gewünschten Tag als Nachricht ab. Bitte beachte die Kriterien beim Setzen eines Clantags:\n\n🔹 Muss 2-5 Zeichen beinhalten\n🔹 Darf nur die Buchstaben a-z (inkl. äöü) enthalten\n🔹 Darf nur die Sonderzeichen '.' und '-' enthalten\n🔹 Muss sich vom Clannamen unterscheiden"),
    CLAN_TAG_SUCCESS("Erfolgreich den Clantag vom Clan **%s** zu `%s` geändert."),
    CLAN_BANNER_QUESTION("Willst du das Icon [ %s ] für deinen Clan **%s** wirklich setzen?"),
    CLAN_BANNER_SUCCESS("Erfolgreich das Icon für deinen Clan **%s** gesetzt"),
    QUARTERLICENSE_QUESTION("Möchtest du wirklich eine %s `Quartierlizenz` für deinen Clan **%s** verwenden?\nDamit erhält dein Clan folgende Vorteile:\n\n🔹 Mitgliederanzahl wird auf **10** erhöht\n🔹 Ein eigener Clan-Textchannel nur für Clanmitglieder wird erstellt."),
    QUARTERLICENSE_SUCCESS("Herzlichen Glückwunsch!\nDu hast erfolgreich eine %s `Quartierlizenz` verwendet und somit das Mitgliederlimit von **%s** auf **10** erhöht!\nDer Textchannel %s wurde ebenfalls erstellt."),
    QUARTEREXPANSION_QUESTION("Möchtest du wirklich eine %s `Quartiererweiterung` für deinen Clan **%s** verwenden und das Mitgliederlimit auf **25** erhöhen?"),
    QUARTEREXPANSION_SUCCESS("Herzlichen Glückwunsch!\nDu hast erfolgreich eine %s `Quartiererweiterung` verwendet und somit das Mitgliederlimit von **%s** auf **25** erhöht!"),
    XPBOOST_SUCCESS("Du hast erfolgreich **%d** %s `Ansehens-Boost(s)` verwendet.\n\n> Läuft ab: <t:%d:F>"),
    STEROIDS_SUCCESS("Du hast erfolgreich **%d** %s `Steroide` verwendet.\n\n> Läuft ab: <t:%d:F>"),
    IMAGEPERMISSION_SUCCESS("Du hast erfolgreich **%d** %s `Medienrecht(e)` verwendet.\n\n> Läuft ab: <t:%d:F>"),
    IMAGELICENSEBOX_SUCCESS("Du hast erfolgreich **%d** %s `Medienlizenz-Box(en)` verwendet und **%d** %s `Medienlizenzen` erhalten!"),
    PINBOX_SUCCESS("Du hast erfolgreich **%d** %s `Pin-Box(en)` verwendet und **%d** %s `Pins` erhalten!"),
    COLORCHOOSER_QUESTION("Wähle unten im Auswahlmenü eine Farbe aus, die dein Name haben soll. Dies wird erst nach erneuter Bestätigung durchgeführt."),
    COLORCHOOSER_SUCCESS("Du hast erfolgreich deine Namensfarbe geändert!"),
    COLORCHOOSER3_SUCCESS("Du hast erfolgreich deine Rolle zu %s bearbeitet!"),
    COLORCHOOSER3_QUESTION_HEX("Gib den Hexcode der Farbe ein, welche dein Name haben soll.\n\n> Beispiel: `#ffffff`"),
    COLORCHOOSER3_QUESTION("Namen in ausgewählter Farbe (`%s`) färben?"),
    PROFILEBORDER_QUESTION("Wähle unten im Auswahlmenü einen Rahmen aus, den dein Profil haben soll. Dies wird erst nach erneuter Bestätigung durchgeführt."),
    PROFILEBORDER_SUCCESS("Du hast erfolgreich deinen Profilrahmen geändert!"),
    LOOTBOX_SUCCESS1("%s öffnet **%d** %s `Lootbox(en)`..."),
    LOOTBOX_SUCCESS2("%s öffnet **%d** %s `Lootbox(en)`...\nund erhält:\n%s"),
    CHRISTMASGIFT_SUCCESS("%s öffnet ein %s `Weihnachts-Geschenk` und erhält:\n\n%s\n\n**__Frohe Weihnachten wünscht dir das Serverteam!__**"),
    FORTUNE_COOKIE_1("%s bricht den %s `Glückskeks` entzwei..."),
    FORTUNE_COOKIE_2("%s bricht den %s `Glückskeks` entzwei...\nund liest den sich dort drin befindenen Zettel:\n\n\"*%s*\"\n\nZusätzlich befindet sich drin:\n\n%s\n\n**__Ein frohes neues Jahr wünscht dir das Serverteam!__**"),
    PUMPKIN_1("%s schaut in den %s `Kürbis` hinein..."),
    PUMPKIN_2("%s schaut in den %s `Kürbis` hinein...\nund findet ganz viele Kleinigkeiten:\n\n%s\n**2500** %s Credits\n\n**__Ein happy Halloween wünscht dir das Serverteam!__**"),
    ORB_SUCCESS("%s öffnet den %s `Jubiläumsorb` und erhält:\n\n%s\n%s `Credits` **x3650**\n\n**__Vielen Dank, dass du ein Teil unserer Community bist %s!__**"),
    OPEN_TICKET_SUCCESS("Du hast erfolgreich ein Ticket eröffnet. Dein Channel ist %s.\nDamit dir mit deinem Anliegen so schnell wie möglich geholfen werden kann, beschreibe es direkt dort.\n\nDu kannst das Ticket jederzeit mit `/close` schließen."),
    PING_TOGGLE_SUCCESS("Direkte Pings von *internen Events* wurden %s."),
    ROLE_GIVE_SUCCESS("Dir wurde erfolgreich die Rolle **%s** %s."),
    BAN_DM("Du wurdest auf **%s** %s gebannt.\n\nGrund: `%s`"),
    JAIL_DM("Du wurdest auf %s %s.\n\nGrund: `%s`"),
    KICK_DM("Du wurdest von %s gekickt.\nGrund: `%s`"),
    MUTE_DM("Du wurdest auf %s bis <t:%d:F> gemutet."),
    UNMUTE_DM("Du wurdest auf %s entmutet."),
    VC_MUTE_DM("Du wurdest auf %s bis <t:%d:F> gestummt."),
    VC_UNMUTE_DM("Du wurdest auf %s entstummt."),
    LOG_MESSAGE_DELETE("%s hat die folgende Nachricht von %s im Channel %s gelöscht:\n\n%s"),
    LOG_MESSAGE_EDIT("%s hat seine/ihre Nachricht von:\n\n%s\n\n%s geändert zu:\n\n%s"),
    LOG_USER_FIRST_JOIN("%s ist zum ersten Mal dem Server beigetreten"),
    LOG_USER_JOIN("%s ist dem Server (erneut) beigetreten."),
    LOG_USER_LEAVE("%s hat den Server verlassen."),
    LOG_USER_BOOST("%s hat den Server geboostet."),
    LOG_USER_UNBOOST("%s hat den Server entboostet."),
    LOG_USER_UNBOOST_DURING_LEAVE("%s hat den Server entboostet, weil er ihn verließ."),
    LOG_TICKET_CREATED("%s hat ein Ticket eröffnet: %s"),
    LOG_TICKET_CLOSED("%s hat das Ticket %s geschlossen."),
    GIVEAWAY_ENTER_SUCCESS("Du hast dich erfolgreich mit **%,.2f** Entries für das Giveaway registriert!"),
    ;

    private final String message;

    Messages(final String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public enum Errors implements ResponseMessage {

        INSUFFICIENT_PERMISSIONS("Unzureichende Rechte, um den Befehl ausführen zu können."),
        USER_IS_BOT("Der angegebene User darf kein Bot sein."),
        USER_NOT_LEVEL("Du musst mindestens Stufe **%d** sein, um das ausführen zu können."),
        WRONG_CHANNEL("Der Befehl ist in diesem Channel nicht möglich."),
        SELF_TAG("Du darfst dich nicht selber taggen."),
        AMOUNT_INCORRECT("Ungültige Anzahl.\nDie Zahl muss zwischen **%d** und **%d** liegen!"),
        NO_VOICECHANNEL("Du besitzt keinen eigenen Voicechannel!\nErstell einen, indem du auf %s klickst."),
        USER_NOT_IN_CHANNEL("%s befindet sich nicht in deinem Voicechannel."),
        ITEM_NOT_EXIST("Der Itemname oder die Abkürzung `%s` existiert nicht!"),
        ITEM_NOT_OWNED("Du besitzt das Item %s `%s` nicht.\nSchau doch im **Shop** (`/shop`) nach, ob du es dort erwerben kannst!"),
        ITEM_AMOUNT_NOT_OWNED("Du besitzt das Item %s `%s` nicht **%d** mal.\nBitte gib eine gültige Anzahl an oder erwirb es im **Shop** (`/shop`)."),
        ITEM_NOT_SELLABLE("Das Item %s `%s` kann nicht verkauft werden!"),
        ITEM_NOT_BUYABLE("Das Item %s `%s` ist nicht im Shop erwerblich!"),
        ITEM_NOT_USABLE("Das Item %s `%s` kann nicht per `/use`-Befehl verwendet werden!"),
        NOT_ENOUGH_ITEMS("Du besitzt das Item %s `%s` nicht **%d** mal!"),
        NOT_ENOUGH_MONEY("Du verfügst nicht über genug Credits, um dies durchführen zu können!"),
        AMOUNT_NOT_POSITIVE("Ungültige Menge.\nDie Anzahl darf nicht kleiner oder gleich 0 sein!"),
        NOT_MARRIED("Du musst verheiratet sein, um den Befehl ausführen zu können."),
        IS_TEAM_MEMBER("%s ist Teammitglied.\nDer Befehl lässt sich nicht auf Teammitglieder anwenden."),
        BIRTHDAY_ALREADY_SET("Du hast deinen Geburtstag bereits gesetzt!\nEröffne ein Support Ticket, falls du einen Fehler dabei gemacht hast."),
        WRONG_DATE("Ungültiges Geburtsdatum.\nBitte gib ein gültiges Datum an."),
        COOLDOWN_NOT_UP("Der %s Cooldown ist noch nicht bereit!\nAblaufdatum: <t:%d:F>"),
        VALUABLES_MAX_AMOUNT("Du kannst nicht mehr als **250** %s `%s` auf einmal kaufen!"),
        CLAN_NOT_EXIST("Der angegebene Clan oder Clantag existiert nicht."),
        CLAN_NOT_OWNED("Du bist nicht der Gründer eines Clans oder der angegebene Clan gehört dir nicht!"),
        USER_NOT_IN_CLAN("%s ist nicht Mitglied vom Clan **%s**!"),
        USER_NOT_CLAN_RANK("%s den Clanrang **%s** haben, um den Befehl ausführen zu können."),
        USER_CLAN_RANK("%s mindestens den Clanrang **%s** haben, um den Befehl ausführen zu können."),
        CLAN_NOT_WORKING("Der Clan **%s** hat derzeit keinen Job, den du arbeiten kannst!"),
        USER_ALREADY_IN_CLAN("%s ist bereits ein Mitglied vom Clan **%s**."),
        CLAN_LIMIT_REACHED("%s ist bereits Mitglied von **3** Clans."),
        CLAN_FULL("Der Clan %s ist bereits voll!\nErweitere den Platz mit einer Quartierlizenz oder Quartierexpansion."),
        CLAN_OWNER_NOT_LEAVE("Du kannst deinen eigenen Clan nicht verlassen!"),
        CLAN_TAG_NOT_SET("Dein Clan **%s** hat noch keinen Tag gesetzt.\nBitte setze zuerst einen mit `/clantag`."),
        INVALID_HEX("- Du hast einen ungültigen Hex-Code angegeben!\n"),
        INVALID_HEX_SAME("- Die Rolle hat bereits die angegebene Farbe!\n"),
        INVALID_NAME_LENGTH("- Die Länge des Namen der Rolle darf maximal **30** Zeichen beinhalten!\n"),
        INVALID_NAME_SAME("- Die Rolle hat bereits den angegebenen Namen!\n"),
        INVALID_ICON_NOT_ANIMATED("- Der Emote für das Icon darf nicht animiert sein!\n"),
        INVALID_ICON_MULTIPLE("- Du kannst nur **einen** Emote angeben!\n"),
        INVALID_ICON("- Du hast einen ungültigen Emote für das Icon angegeben!\n"),
        NO_VALID_ARGUMENT("Es wurde kein gültiger Wert gegeben. Folgende Fehler wurden erkannt:\n %s"),
        CLAN_TAG_NOT_AVAILABLE("Der Clantag `%s` ist bereits vergeben!\nBitte wähle einen anderen aus und probiere es erneut."),
        CLAN_TAG_WRONG_FORMAT("Ungültiger Clantag. Bitte beachte die Kriterien beim Setzen eines Clantags:\n\n> 🔹 Muss 2-5 Zeichen beinhalten\n> 🔹 Darf nur die Buchstaben a-z (inkl. äöü) enthalten\n> 🔹 Darf nur die Sonderzeichen '.' und '-' enthalten."),
        CLAN_ALREADY_OWNED("Du bist bereits der Gründer von einem Clan!"),
        CLAN_NOT_ENOUGH_USER("Es müssen mindestens **%d** Mitglieder im Clan **%s** sein, damit das ausgeführt werden kann!"),
        CLAN_NAME_NOT_AVAILABLE("Der Clanname `%s` ist bereits vergeben!\nBitte wähle einen anderen aus und probiere es erneut."),
        CLAN_NAME_WRONG_FORMAT("Ungültiger Clanname. Bitte beachte die Kriterien beim Setzen eines Clannamen:\n\n> 🔹 Muss 3-15 Zeichen beinhalten\n> 🔹 Darf nur die Buchstaben a-z (inkl. äöü) enthalten\n> 🔹 Darf nur die Sonderzeichen '.', '-' und Leerzeichen enthalten."),
        QUARTERLICENSE_ALREADY_USED("Der Clan **%s** hat bereits eine `Quartierlizenz` verwendet!"),
        QUARTERLICENSE_CLAN_TAG_NOT_SET("Der Clan **%s** hat noch keinen Tag gesetzt!\nDu musst zuerst einen setzen (`/clantag`) bevor du eine `Quartierlizenz` verwenden kannst!"),
        QUARTERLICENSE_NOT_USED("Um das benutzen zu können, muss zunächst eine `Quartierlizenz` für **%s** verwendet werden!"),
        QUARTEREXPANSION_NOT_USED("Um das benutzen zu können, muss zunächst eine `Quartiererweiterung` für **%s** verwendet werden!"),
        QUARTEREXPANSION_ALREADY_USED("Der Clan **%s** hat bereits eine `Quartiererweiterung` durchgeführt!"),
        RING_WRONG_USAGE("Kein User oder keine Antragsnachricht angegeben. Bitte gib bei Verwendung von Ring via `/use`-Befehl den User, der den Antrag erhalten soll, und die Antragsnachricht an.\nOder verwende direkt den `/propose`-Befehl, welcher die selbe Funktion hat."),
        ALREADY_MARRIED("%s ist bereits verheiratet! Aktuell darf man mit nur einem User verheiratet sein."),
        MESSAGE_TOO_LONG("Die angegebene Nachricht ist zu lang! Maximal **%d** Zeichen sind erlaubt!"),
        WRONG_USAGE("Den Befehl kannst du hier nicht verwenden."),
        ALREADY_REDEEMED("Du hast diese Aktion bereits eingelöst!"),
        GIVEAWAY_ALREADY_ENTERED("Du bist bereits für dieses Giveaway registriert! (**%,.2f** Entries)"),
        GIVEAWAY_LEVEL_REQUIRED("Du musst mindestens Stufe **%d** sein, um am Giveaway teilnehmen zu können!")
        ;

        private final String message;

        Errors(final String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }
    }

    public enum Events implements ResponseMessage {

        MARRIAGE("%s und %s sind jetzt verheiratet!\n\n[Originalnachricht](%s)"),
        BIRTHDAY("%s hat heute Geburtstag!\nHerzlichen Glückwunsch!"),
        LEVELUP("%s ist aufgestuft und jetzt Stufe **%d** \nund erhält %s!"),
        CLANCREATION("Der Clan **%s** wurde von %s gegründet!\n\n[Originalnachricht](%s)"),
        CLANQUARTERCREATION("Der Clan **%s** hat eine %s `Quartierlizenz` verwendet und besitzt jetzt einen privaten Textchannel als auch ein Mitgliederlimit von **10**.\n\n[Originalnachricht](%s)"),
        CLANQUARTEREXPANSION("Der Clan **%s** hat eine %s `Quartiererweiterung` verwendet und sein Mitgliederlimit auf **25** erhöht.\n\n[Originalnachricht](%s)"),
        BOOSTER("%s hat den Server geboostet und damit den Boostcount auf **%d** erhöht!\nWir bedanken uns herzlich dafür und wünschen viel Spaß mit deinen neuen Vorteilen!"),
        BOOSTER28("%s hat 28 Tage lang ununterbrochen den Server geboostet! Vielen Dank für deine Unterstützung und viel Spaß mit deinen Items!"),
        DAILYMESSAGE100("%s hat heute 100 Nachrichten geschrieben und damit **1** %s `Lootbox` erhalten."),
        VOICEMINUTES15("%s hat heute 15 Minuten im Voice verbracht und damit **1** %s `Lootbox` erhalten."),
        ;

        private final String message;

        Events(final String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

    }

    public enum Team implements ResponseMessage {

        ADDITEM("**%d** %s `%s` %s gegeben."),
        ADDITEM_ALL("**%d** %s `%s` jedem gegeben."),
        REMOVEITEM("**%d** %s `%s` von %s entfernt."),
        REMOVEITEM_ALL("**%d** %s `%s` jedem entfernt."),
        ADDMONEY("**%1$,.2f** Credits an %2$s gegeben."),
        XPMULTI("Server XP Multiplier auf **%1$,.2f** gesetzt."),
        PERM("%s Recht `%s` %s."),
        PERMS("%s's Rechte sind: `%s`"),
        ID("`%d` der Kategorie `%s` %s%s."),
        IDSHOW("ID(s) der Kategorie `%s`: %s"),
        IDS("Alle IDs mit Kategorie:\n%s"),
        BAN("%s wurde %s von %s gebannt."),
        BAN_EVENT("%s wurde permanent gebannt."),
        TIMEOUT_EVENT("%s wurde bis <t:%d:f> getimeoutet."),
        UNBAN("%s wurde von %s entbannt"),
        BADREPREMOVE("%s's Berüchtigkeitsgrad wurde entfernt."),
        BADREP("%s's Berüchtigkeitsgrad wurde auf **%d** gesetzt.\nVerfalldatum: <t:%d:F>"),
        CLEAR("%d Nachrichten %s im Channel %s gelöscht."),
        JAIL("%s wurde von %s %s.\nGrund: `%s`"),
        KICK("%s wurde von %s gekickt.\n Grund: `%s`"),
        MUTE("%s wurde von %s bis <t:%d:F> gemutet."),
        UNMUTE("%s wurde von %s entmutet."),
        VC_MUTE("%s wurde von %s bis <t:%d:F> gemutet."),
        VC_MUTE_EVENT("%s wurde im VC gestummt."),
        VC_UNMUTE("%s wurde von %s entmutet."),
        RELOAD("Server wurde von %s erfolgreich reloadet."),
        GIVEAWAY("Giveaway wurde erfolgreich erstellt."),
        POLL("Umfrage wurde erfolgreich erstellt."),
        TOPIC("%s hat anonym ein Topic erstellt:\n%s*")
        ;

        private final String message;

        Team(final String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }
    }

    public enum Random implements ResponseMessage {

        COLOR("Hinweis: %s %s %s"
                        .formatted(ColorChooser1.class.getAnnotation(ItemProperties.class).emote(), ColorChooser2.class.getAnnotation(ItemProperties.class).emote(), ColorChooser3.class.getAnnotation(ItemProperties.class).emote())),
        ADVERTISE("Hinweis 478" +
                "Hinweis 479"),
        CLAN("Hinweis: %s"
                .formatted(Constants.CURRENCY_EMOTE)),
        MEDIA("Hinweis: %s %s"
                .formatted(ImageLicense.class.getAnnotation(ItemProperties.class).emote(), Constants.CURRENCY_EMOTE)),
        XP_BOOST("Hinweis: %s"
                .formatted(XpBoost.class.getAnnotation(ItemProperties.class).emote())),
        PIN("Hinweis: %s"
                .formatted(Pin.class.getAnnotation(ItemProperties.class).emote())),
        VOICE("Mit Sprachkanal-Befehlen verwaltest du deinen eigenen Kanal." +
                "Hinweis 480"),
        FEEDBACK("Teile Ideen im Feedback-Kanal des Servers."),
        FEEDBACK_2("Beschreibe dein Feedback möglichst konkret."),
        LEVEL("Deinen Fortschritt findest du in deinem Profil."),
        CURRENCY_1("Hinweis: %s".formatted(Constants.CURRENCY_EMOTE)),
        CURRENCY_2("Hinweis: %s %s %s %s"
                .formatted(Constants.CURRENCY_EMOTE, Junk.class.getAnnotation(ItemProperties.class).emote(), Metal.class.getAnnotation(ItemProperties.class).emote(), Jewelry.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_1("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_2("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_3("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_4("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_5("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_7("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_8("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_9("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_10("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_11("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_12("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        LOOTBOX_13("Hinweis: %s".formatted(Lootbox.class.getAnnotation(ItemProperties.class).emote())),
        ;

        private final String message;

        Random(final String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }
    }
}
