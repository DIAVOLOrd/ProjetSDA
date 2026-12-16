package structures;

// Liste doublement chaînée avec un curseur interne (position courante) :
// on peut parcourir dans les deux sens, avancer ou reculer le curseur d'un cran.
public class ListeDouble<T> {

    // Condition de recherche (ex. « l'identifiant vaut 5 »).
    public interface Critere<T> {
        boolean verifie(T valeur);
    }

    private class Noeud {
        T valeur;
        Noeud precedent;
        Noeud suivant;

        Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud tete;
    private Noeud queue;
    private Noeud curseur;
    private int taille;

    public boolean estVide() {
        return tete == null;
    }

    public int taille() {
        return taille;
    }

    // ---------- Ajout ----------

    // Ajout en queue.
    public void ajouter(T valeur) {
        Noeud n = new Noeud(valeur);
        if (estVide()) {
            tete = n;
            curseur = n;
        } else {
            n.precedent = queue;
            queue.suivant = n;
        }
        queue = n;
        taille++;
    }

    // Ajout en tête : le curseur ne bouge pas (sauf dans une liste vide).
    public void ajouterEnTete(T valeur) {
        Noeud n = new Noeud(valeur);
        if (estVide()) {
            queue = n;
            curseur = n;
        } else {
            n.suivant = tete;
            tete.precedent = n;
        }
        tete = n;
        taille++;
    }

    // ---------- Suppression ----------

    // Si l'élément supprimé est sous le curseur, celui-ci passe au suivant (ou au précédent s'il n'y en a pas).
    public boolean supprimer(T valeur) {
        Noeud n = trouver(valeur);
        if (n == null) {
            return false;
        }
        if (n == curseur) {
            curseur = (n.suivant != null) ? n.suivant : n.precedent;
        }
        if (n.precedent == null) {
            tete = n.suivant;
        } else {
            n.precedent.suivant = n.suivant;
        }
        if (n.suivant == null) {
            queue = n.precedent;
        } else {
            n.suivant.precedent = n.precedent;
        }
        taille--;
        return true;
    }

    // ---------- Recherche ----------

    public boolean contient(T valeur) {
        return trouver(valeur) != null;
    }

    // Premier élément (depuis la tête) qui vérifie le critère, sinon null. Ne bouge pas le curseur.
    public T trouverPremier(Critere<T> critere) {
        Noeud n = tete;
        while (n != null) {
            if (critere.verifie(n.valeur)) {
                return n.valeur;
            }
            n = n.suivant;
        }
        return null;
    }

    // Place le curseur sur le premier élément qui vérifie le critère ; false si aucun.
    public boolean positionner(Critere<T> critere) {
        Noeud n = tete;
        while (n != null) {
            if (critere.verifie(n.valeur)) {
                curseur = n;
                return true;
            }
            n = n.suivant;
        }
        return false;
    }

    private Noeud trouver(T valeur) {
        Noeud n = tete;
        while (n != null) {
            if (n.valeur.equals(valeur)) {
                return n;
            }
            n = n.suivant;
        }
        return null;
    }

    // ---------- Curseur ----------

    // Élément sous le curseur (null si la liste est vide).
    public T courant() {
        return (curseur == null) ? null : curseur.valeur;
    }

    // Position du curseur à partir de 1 (0 si la liste est vide).
    public int position() {
        int rang = 0;
        Noeud n = tete;
        while (n != null) {
            rang++;
            if (n == curseur) {
                return rang;
            }
            n = n.suivant;
        }
        return 0;
    }

    // Avance d'un cran ; false (sans bouger) si le curseur est déjà sur le dernier élément.
    public boolean avancer() {
        if (curseur == null || curseur.suivant == null) {
            return false;
        }
        curseur = curseur.suivant;
        return true;
    }

    // Recule d'un cran ; false (sans bouger) si le curseur est déjà sur le premier élément.
    public boolean reculer() {
        if (curseur == null || curseur.precedent == null) {
            return false;
        }
        curseur = curseur.precedent;
        return true;
    }

    public void allerAuDebut() {
        curseur = tete;
    }

    public void allerALaFin() {
        curseur = queue;
    }

    // ---------- Parcours ----------

    // Sens avant : de la tête vers la queue.
    public Iterateur iterateur() {
        return new Iterateur();
    }

    public class Iterateur {
        private Noeud courant = tete;

        public boolean aSuivant() {
            return courant != null;
        }

        public T suivant() {
            T v = courant.valeur;
            courant = courant.suivant;
            return v;
        }
    }

    // Sens arrière : de la queue vers la tête.
    public IterateurInverse iterateurInverse() {
        return new IterateurInverse();
    }

    public class IterateurInverse {
        private Noeud courant = queue;

        public boolean aPrecedent() {
            return courant != null;
        }

        public T precedent() {
            T v = courant.valeur;
            courant = courant.precedent;
            return v;
        }
    }
}