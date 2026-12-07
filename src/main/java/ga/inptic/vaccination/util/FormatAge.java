package ga.inptic.vaccination.util;

public final class FormatAge {
    private FormatAge() {}

    /** Transforme un nombre de jours en texte lisible (ex. 42 -> "6 sem.", 270 -> "9 mois"). */
    public static String jours(long j) {
        if (j <= 0) return "Naissance";
        if (j < 90) return j >= 7 ? (j / 7) + " sem." : j + " j";
        if (j < 730) return (j / 30) + " mois";
        return (j / 365) + " ans";
    }
}
