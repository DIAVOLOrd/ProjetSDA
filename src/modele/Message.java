package modele;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Message privé d'un utilisateur à un autre.
// Comme Publication (idAuteur), on garde les identifiants des utilisateurs et non les objets :
// le message reste lisible même si l'un des deux comptes est supprimé ensuite.
public class Message {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int id;
    private final int idExpediteur;
    private final int idDestinataire;
    private final String contenu;
    private final LocalDateTime dateEnvoi;
    private boolean lu;

    public Message(int id, int idExpediteur, int idDestinataire, String contenu, LocalDateTime dateEnvoi) {
        this.id = id;
        this.idExpediteur = idExpediteur;
        this.idDestinataire = idDestinataire;
        this.contenu = contenu;
        this.dateEnvoi = dateEnvoi;
        this.lu = false;
    }

    public int getId() {
        return id;
    }

    public int getIdExpediteur() {
        return idExpediteur;
    }

    public int getIdDestinataire() {
        return idDestinataire;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public boolean estLu() {
        return lu;
    }

    // Retourne false si le message était déjà lu (rien ne change).
    public boolean marquerCommeLu() {
        if (lu) {
            return false;
        }
        lu = true;
        return true;
    }

    public String dateFormatee() {
        return dateEnvoi.format(FORMAT);
    }

    @Override
    public String toString() {
        return "Message #" + id + " (" + dateFormatee() + ", " + (lu ? "lu" : "non lu") + ", de #"
            + idExpediteur + " à #" + idDestinataire + ") : " + contenu;
    }
}