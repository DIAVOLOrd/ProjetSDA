package structures;

// Liste circulaire doublement chaînée avec un curseur (élément courant).
// Le dernier noeud pointe vers le premier (et le premier vers le dernier) : il n'y a jamais de null
// dans le chaînage d'une liste non vide. Avancer depuis le dernier élément ramène donc au premier,
// et reculer depuis le premier mène au dernier : c'est le parcours circulaire.
public class ListeCirculaire<T> {

    // Condition de recherche (ex. « le texte contient tel mot »).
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

    // tete = premier élément ; le dernier est tete.precedent (pas besoin d'un pointeur de queue).
    private Noeud tete;
    private Noeud curseur;
    private int taille;

    public boolean estVide() {
        return tete == null;
    }

    public int taille() {
        return taille;
    }

    // ---------- Ajout ----------

    // Ajout à la fin (juste avant la tête dans le cercle). Le curseur ne bouge pas,
    // sauf dans une liste vide où il se place sur le nouvel élément. O(1).
    public void ajouter(T valeur) {
        Noeud n = new Noeud(valeur);
        if (estVide()) {
            n.suivant = n;              // un seul noeud : il est son propre suivant et précédent
            n.precedent = n;
            tete = n;
            curseur = n;
        } else {
            Noeud dernier = tete.precedent;
            n.precedent = dernier;
            n.suivant = tete;
            dernier.suivant = n;
            tete.precedent = n;
        }
        taille++;
    }

    // ---------- Suppression ----------

    public boolean supprimer(T valeur) {
        Noeud n = trouver(valeur);
        if (n == null) {
            return false;
        }
        retirer(n);
        return true;
    }

    // Supprime tous les éléments qui vérifient le critère ; retourne le nombre supprimé.
    // On fait exactement « taille » pas : dans un cercle, il n'y a pas de null pour s'arrêter.
    public int supprimerSi(Critere<T> critere) {
        int supprimes = 0;
        int restants = taille;
        Noeud n = tete;
        while (restants > 0) {
            Noeud suivant = n.suivant;  // mémorisé avant un éventuel retrait
            if (critere.verifie(n.valeur)) {
                retirer(n);
                supprimes++;
            }
            n = suivant;
            restants--;
        }
        return supprimes;
    }

    // Si le noeud retiré est sous le curseur, celui-ci passe au suivant (qui existe toujours
    // dans un cercle) ; si c'était le dernier élément de la liste, tout devient null.
    private void retirer(Noeud n) {
        if (taille == 1) {
            tete = null;
            curseur = null;
        } else {
            n.precedent.suivant = n.suivant;
            n.suivant.precedent = n.precedent;
            if (n == tete) {
                tete = n.suivant;
            }
            if (n == curseur) {
                curseur = n.suivant;
            }
        }
        taille--;
    }

    // ---------- Recherche ----------

    public boolean contient(T valeur) {
        return trouver(valeur) != null;
    }

    // Premier élément (depuis la tête) qui vérifie le critère, sinon null. Ne bouge pas le curseur.
    public T trouverPremier(Critere<T> critere) {
        Noeud n = tete;
        for (int i = 0; i < taille; i++) {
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
        for (int i = 0; i < taille; i++) {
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
        for (int i = 0; i < taille; i++) {
            if (n.valeur.equals(valeur)) {
                return n;
            }
            n = n.suivant;
        }
        return null;
    }

    // ---------- Curseur (navigation circulaire) ----------

    // Élément courant (null si la liste est vide).
    public T courant() {
        return (curseur == null) ? null : curseur.valeur;
    }

    // Position du curseur à partir de 1 (0 si la liste est vide).
    public int position() {
        Noeud n = tete;
        for (int i = 1; i <= taille; i++) {
            if (n == curseur) {
                return i;
            }
            n = n.suivant;
        }
        return 0;
    }

    // Passe à l'élément suivant : après le dernier, on revient au premier. Retourne le nouvel élément.
    public T avancer() {
        if (curseur == null) {
            return null;
        }
        curseur = curseur.suivant;
        return curseur.valeur;
    }

    // Passe à l'élément précédent : avant le premier, on va au dernier. Retourne le nouvel élément.
    public T reculer() {
        if (curseur == null) {
            return null;
        }
        curseur = curseur.precedent;
        return curseur.valeur;
    }

    public void allerAuDebut() {
        curseur = tete;
    }

    // ---------- Parcours ----------

    // Un tour complet à partir de la tête (chaque élément une fois).
    public Iterateur iterateur() {
        return new Iterateur(tete);
    }

    // Un tour complet à partir du curseur : après le dernier, on continue au premier
    // jusqu'à revenir au point de départ.
    public Iterateur tourDepuisCourant() {
        return new Iterateur(curseur);
    }

    public class Iterateur {
        private Noeud courant;
        private int restants = taille;   // on compte les pas : le cercle n'a pas de fin

        private Iterateur(Noeud depart) {
            this.courant = depart;
        }

        public boolean aSuivant() {
            return restants > 0;
        }

        public T suivant() {
            T v = courant.valeur;
            courant = courant.suivant;
            restants--;
            return v;
        }
    }
}