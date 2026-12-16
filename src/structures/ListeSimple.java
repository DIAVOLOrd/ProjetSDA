package structures;

public class ListeSimple<T> {

    private class Noeud {
        T valeur;
        Noeud suivant;

        Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud tete;
    private Noeud queue;
    private int taille;

    public boolean estVide() {
        return tete == null;
    }

    public int taille() {
        return taille;
    }

    public void ajouterEnTete(T valeur) {
        Noeud n = new Noeud(valeur);
        n.suivant = tete;
        tete = n;
        if (queue == null) {
            queue = n;
        }
        taille++;
    }

    // Ajout en O(1) grâce au pointeur de queue : conserve l'ordre d'arrivée.
    public void ajouterEnQueue(T valeur) {
        Noeud n = new Noeud(valeur);
        if (tete == null) {
            tete = n;
        } else {
            queue.suivant = n;
        }
        queue = n;
        taille++;
    }

    public boolean supprimer(T valeur) {
        Noeud precedent = null;
        Noeud courant = tete;
        while (courant != null) {
            if (courant.valeur.equals(valeur)) {
                if (precedent == null) {
                    tete = courant.suivant;
                } else {
                    precedent.suivant = courant.suivant;
                }
                if (courant == queue) {
                    queue = precedent;
                }
                taille--;
                return true;
            }
            precedent = courant;
            courant = courant.suivant;
        }
        return false;
    }

    public boolean contient(T valeur) {
        Noeud courant = tete;
        while (courant != null) {
            if (courant.valeur.equals(valeur)) {
                return true;
            }
            courant = courant.suivant;
        }
        return false;
    }

    // Condition de recherche (ex. « l'identifiant vaut 5 »).
    public interface Critere<T> {
        boolean verifie(T valeur);
    }

    // Premier élément (depuis la tête) qui vérifie le critère, sinon null.
    public T trouverPremier(Critere<T> critere) {
        Noeud courant = tete;
        while (courant != null) {
            if (critere.verifie(courant.valeur)) {
                return courant.valeur;
            }
            courant = courant.suivant;
        }
        return null;
    }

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
}