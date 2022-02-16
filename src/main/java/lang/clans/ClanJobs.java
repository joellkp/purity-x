package lang.clans;

public enum ClanJobs {

    DEFAULT("Kein Job ausgewählt", 400276L, "Wähl einen der Jobs unten im Menü aus.", 0, 0.0, 0, 0, 0, 0),
    LEVEL_1("Im Schrott wühlen", 400276L, "Schlichter Anfängerjob, wenn dies noch als \"Job\" bezeichnet werden kann..", 300, 5500.0, 0, 5, 0, 0),
    LEVEL_2("value_329", 400276L, "Metallwaren Herstellung mit Mindestlohn.", 480, 25000.0, 50, 1, 1, 0),
    LEVEL_3("Feinmechaniker", 400276L, "Mindestlohn, aber im Vergleich zur Fabrikarbeit bleiben mehr wertvolle Überreste da.", 600, 75000.0, 50, 3, 2, 0),
    LEVEL_4("Stadtreinigung", 400276L, "Unangenehme Düfte, doch für den Lohn bei schneller Bearbeitung definitiv lohnenswert.", 4320, 115000.0, 450, 5, 0, 0),
    LEVEL_5("Organisierte Diebstähle", 400276L, "Wieso arbeiten, wenn man's nicht einfach nehmen kann?", 1320, 250000.0, 50, 0, 3, 1),
    LEVEL_6("Cyberspinds hacken", 400276L, "So mancher Spind mag wertvolle Güter enthalten.", 6000, 750000.0, 100, 0, 0, 3),
    LEVEL_7("Waffenbeschaffung", 400276L, "Waffen, Munition, Messer, Knüppel. Nehmt alles mit, was ihr findet - so schnell wie möglich!", 2880, 1200000.0, 500, 10, 4, 0),
    LEVEL_8("Schutzgeld erpressen", 400276L, "Schutzgeld Erpressung findet tagtäglich statt, da dort gutes Geld mit gemacht wird.", 14400, 2000000.0, 1000, 0, 0, 1),
    LEVEL_9("Illegale Exporte", 400276L, "Exportiert Waren nach korrupte Staaten für einen hohen Lohn in Form von Geld und wertvollen Gütern.", 20160, 5000000.0, 500, 0, 5, 2),
    LEVEL_10("Regierungsübernahme", 400276L, "Putschversuch... Jedoch lohnt sich der Aufwand aufgrund der Besitztümer, die dabei gewonnen werden.", 14400, 12000000.0, 500, 10, 2, 8);

    private final String name;
    private final long emoteId;
    private final String description;
    private final int duration; // in minutes
    private final double requiredXp;
    private final int moneyAmount;
    private final int junkAmount;
    private final int metalAmount;
    private final int jewelryAmount;

    ClanJobs(final String name, final long emoteId, final String description, final int duration, final Double requiredXp, final int moneyAmount, final int junkAmount, final int metalAmount, final int jewelryAmount) {
        this.name = name;
        this.emoteId = emoteId;
        this.description = description;
        this.duration = duration;
        this.requiredXp = requiredXp;
        this.moneyAmount = moneyAmount;
        this.junkAmount = junkAmount;
        this.metalAmount = metalAmount;
        this.jewelryAmount = jewelryAmount;
    }

    public String getName() {
        return name;
    }

    public long getEmoteId() {
        return emoteId;
    }

    public String getDescription() {
        return description;
    }

    public int getDuration() {
        return duration;
    }

    public Double getRequiredXp() {
        return requiredXp;
    }

    public int getMoneyAmount() {
        return moneyAmount;
    }

    public int getJunkAmount() {
        return junkAmount;
    }

    public int getMetalAmount() {
        return metalAmount;
    }

    public int getJewelryAmount() {
        return jewelryAmount;
    }
}
