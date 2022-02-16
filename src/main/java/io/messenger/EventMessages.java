package io.messenger;

public enum EventMessages implements ResponseMessage {

    MARRIAGE("%s und %s sind jetzt verheiratet!\n\n[Originalnachricht](%s)"),
    BIRTHDAY("%s hat heute Geburtstag!\nHerzlichen Glückwunsch!"),
    LEVELUP("%s ist aufgestuft und jetzt Stufe **%d** \nund erhält %s!"),
    CLANCREATION("Der Clan **%s** wurde von %s gegründet!\n\n[Originalnachricht](%s)"),
    CLANQUARTERCREATION("Der Clan **%s** hat eine %s `Quartierlizenz` verwendet und besitzt jetzt einen privaten Textchannel als auch ein Mitgliederlimit von **10**.\n\n[Originalnachricht](%s)"),
    CLANQUARTEREXPANSION("Der Clan **%s** hat eine %s `Quartiererweiterung` verwendet und sein Mitgliederlimit auf **25** erhöht.\n\n[Originalnachricht](%s)"),
    BOOSTER("%s hat den Server geboostet und damit den Boostcount auf **%d** erhöht!\nWir bedanken uns herzlich dafür und wünschen viel Spaß mit deinen neuen Vorteilen!"),
    BOOSTER28("%s hat 28 Tage lang ununterbrochen den Server geboostet! Vielen Dank für deine Unterstützung und viel Spaß mit deinen Items!"),
    DAILYMESSAGE250("Hinweis: %s %s"),
    VOICEMINUTES30("Hinweis: %s %s"),
    ;

    private final String message;

    EventMessages(final String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

}
