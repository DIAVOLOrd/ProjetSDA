package modele;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Story : un texte court visible pendant 24 heures après sa publication.
public class Story {

    public static final Duration VALIDITE = Duration.ofHours(24);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int id;
    private final int idAuteur;
    private final String texte;
    private final LocalDateTime datePublication;

    // La date est passée en paramètre (au lieu de LocalDateTime.now()) pour que le service
    // puisse fixer l'heure dans les tests : on vérifie ainsi l'expiration sans attendre 24 h.
    public Story(int id, int idAuteur, String texte, LocalDateTime datePublication) {
        this.id = id;
        this.idAuteur = idAuteur;
        this.texte = texte;
        this.datePublication = datePublication;
    }

    public int getId() {
        return id;
    }

    public int getIdAuteur() {
        return idAuteur;
    }

    public String getTexte() {
        return texte;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public LocalDateTime getDateExpiration() {
        return datePublication.plus(VALIDITE);
    }

    // Expirée dès que 24 h se sont écoulées (l'instant exact de l'expiration compte comme expiré).
    public boolean estExpiree(LocalDateTime maintenant) {
        return !maintenant.isBefore(getDateExpiration());
    }

    // Texte avec le temps restant avant expiration, calculé à l'instant donné.
    public String description(LocalDateTime maintenant) {
        String etat;
        if (estExpiree(maintenant)) {
            etat = "expirée";
        } else {
            long minutes = Duration.between(maintenant, getDateExpiration()).toMinutes();
            etat = "expire dans " + (minutes / 60) + " h " + (minutes % 60) + " min";
        }
        return "Story #" + id + " (" + datePublication.format(FORMAT) + ", " + etat + ") : " + texte;
    }

    @Override
    public String toString() {
        return "Story #" + id + " (" + datePublication.format(FORMAT) + ") : " + texte;
    }
}