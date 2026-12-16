package modele;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Publication {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int id;
    private String contenu;
    private final LocalDateTime dateHeure;
    private final int idAuteur;
    private int nombreJaime;

    public Publication(int id, String contenu, int idAuteur) {
        this.id = id;
        this.contenu = contenu;
        this.idAuteur = idAuteur;
        this.dateHeure = LocalDateTime.now();
        this.nombreJaime = 0;
    }

    public int getId() {
        return id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public int getIdAuteur() {
        return idAuteur;
    }

    public int getNombreJaime() {
        return nombreJaime;
    }

    public void aimer() {
        nombreJaime++;
    }

    // Retourne false si le compteur est déjà à 0 (il ne peut pas devenir négatif).
    public boolean retirerJaime() {
        if (nombreJaime == 0) {
            return false;
        }
        nombreJaime--;
        return true;
    }

    @Override
    public String toString() {
        return "Publication #" + id + " (" + dateHeure.format(FORMAT) + ", auteur #" + idAuteur
            + ", " + nombreJaime + " J'aime) : " + contenu;
    }
}