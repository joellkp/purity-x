package io.messenger;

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
    CHECKIN_SUCCESS("Hinweis: %1$,.2f %2$s %3$,.2f %4$s"),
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
    CLAN_WORK_SUCCESS("Hinweis: %s %s %d"),
    CLAN_JOB_CANCEL("**%s** hat den Job *%s* abgebrochen."),
    CLAN_JOB_SUCCESS("**%s** hat den Job *%s* angefangen zu arbeiten.\n\n> Vorraussichtlich beendet:\n<t:%d:F>"),
    BALANCE_SHOW("Hinweis: %1$s %2$s %3$,.2f"),
    REDEEM_SUCCESS("Du hast erfolgreich mit %s die ***Freundes-Werbe-Aktion*** eingelöst!\n\n%s Du erhältst dafür **1** %s `%s`.\n%s %s's Werbe-Anzahl steigt damit auf **%d** und erhält dafür %s."),
    CLANFOUNDER_QUESTION("Du bist dabei, den Clan **%s** zu gründen.\nHier ist eine Vorschau des Clans. Willst du ihn gründen?"),
    CLANFOUNDER_NAME_QUESTION("Du bist dabei, einen Clan zu gründen. Bitte schicke den gewünschten Namen als Nachricht ab. Unten befindet sich eine Vorschau.\nBitte beachte die Kriterien beim Setzen eines Clannamen:\n\n🔹 Muss 3-15 Zeichen beinhalten\n🔹 Darf nur die Buchstaben a-z (inkl. äöü) enthalten\n🔹 Darf nur die Sonderzeichen '.', '-' und Leerzeichen enthalten."),
    CLANFOUNDER_SUCCESS("Hinweis: %s"),
    CLAN_TAG_QUESTION("Willst du den Tag `%s` für deinen Clan **%s** wirklich setzen?"),
    CLAN_TAG_NAME_QUESTION("Du bist dabei, einen Tag für deinen Clan **%s** zu setzen. Bitte schicke den gewünschten Tag als Nachricht ab. Bitte beachte die Kriterien beim Setzen eines Clantags:\n\n🔹 Muss 2-5 Zeichen beinhalten\n🔹 Darf nur die Buchstaben a-z (inkl. äöü) enthalten\n🔹 Darf nur die Sonderzeichen '.' und '-' enthalten\n🔹 Muss sich vom Clannamen unterscheiden"),
    CLAN_TAG_SUCCESS("Erfolgreich den Clantag vom Clan **%s** zu `%s` geändert."),
    QUARTERLICENSE_QUESTION("Möchtest du wirklich eine %s `Quartierlizenz` für deinen Clan **%s** verwenden?\nDamit erhält dein Clan folgende Vorteile:\n\n🔹 Mitgliederanzahl wird auf **10** erhöht\n🔹 Ein eigener Clan-Textchannel nur für Clanmitglieder wird erstellt."),
    QUARTERLICENSE_SUCCESS("Herzlichen Glückwunsch!\nDu hast erfolgreich eine %s `Quartierlizenz` verwendet und somit das Mitgliederlimit von **%s** auf **10** erhöht!\nDer Textchannel %s wurde ebenfalls erstellt."),
    QUARTEREXPANSION_QUESTION("Möchtest du wirklich eine %s `Quartiererweiterung` für deinen Clan **%s** verwenden und das Mitgliederlimit auf **25** erhöhen?"),
    QUARTEREXPANSION_SUCCESS("Herzlichen Glückwunsch!\nDu hast erfolgreich eine %s `Quartiererweiterung` verwendet und somit das Mitgliederlimit von **%s** auf **25** erhöht!"),
    XPBOOST_SUCCESS("Du hast erfolgreich **%d** %s `Ansehens-Boost(s)` verwendet.\n\n> Läuft ab: <t:%d:F>"),
    IMAGEPERMISSION_SUCCESS("Du hast erfolgreich **%d** %s `Medienrecht(e)` verwendet.\n\n> Läuft ab: <t:%d:F>"),
    IMAGELICENSEBOX_SUCCESS("Du hast erfolgreich **%d** %s `Medienlizenz-Box(en)` verwendet und **%d** %s `Medienlizenzen` erhalten!"),
    PINBOX_SUCCESS("Du hast erfolgreich **%d** %s `Pin-Box(en)` verwendet und **%d** %s `Pins` erhalten!"),
    COLORCHOOSER_QUESTION("Wähle unten im Auswahlmenü eine Farbe aus, die dein Name haben soll. Dies wird erst nach erneuter Bestätigung durchgeführt."),
    COLORCHOOSER_SUCCESS("Du hast erfolgreich deine Namensfarbe geändert!"),
    COLORCHOOSER3_QUESTION_HEX("Gib den Hexcode der Farbe ein, welche dein Name haben soll.\n\n> Beispiel: `#ffffff`"),
    COLORCHOOSER3_QUESTION("Namen in ausgewählter Farbe (`%s`) färben?"),
    PROFILEBORDER_QUESTION("Wähle unten im Auswahlmenü einen Rahmen aus, den dein Profil haben soll. Dies wird erst nach erneuter Bestätigung durchgeführt."),
    PROFILEBORDER_SUCCESS("Du hast erfolgreich deinen Profilrahmen geändert!"),
    LOOTBOX_SUCCESS1("Hinweis: %s %s"),
    LOOTBOX_SUCCESS2("Hinweis: %s %s %s %s"),
    CHRISTMASGIFT_SUCCESS("%s öffnet ein %s `Weihnachts-Geschenk` und erhält:\n\n%s\n\n**__Frohe Weihnachten wünscht dir das Serverteam!__**"),
    FORTUNE_COOKIE_1("%s bricht den %s `Glückskeks` entzwei..."),
    FORTUNE_COOKIE_2("%s bricht den %s `Glückskeks` entzwei...\nund liest den sich dort drin befindenen Zettel:\n\n\"*%s*\"\n\nZusätzlich befindet sich drin:\n\n%s\n\n**__Ein frohes neues Jahr wünscht dir das Serverteam!__**"),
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
    LOG_TICKET_CREATED("%s hat ein Ticket eröffnet: %s"),
    LOG_TICKET_CLOSED("%s hat das Ticket %s geschlossen."),
    ;

    private final String message;

    Messages(final String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

}
