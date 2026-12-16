package structures;

// Pile générique (LIFO) : le dernier élément empilé est le premier dépilé.
// Chaque noeud pointe vers celui qui est « en dessous » ; le haut de la pile est le seul point d'accès.
public class Pile<T> {

    private class Noeud {
        T valeur;
        Noeud dessous;

        Noeud(T valeur, Noeud dessous) {
            this.valeur = valeur;
            this.dessous = dessous;
        }
    }

    private Noeud haut;
    private int taille;

    public boolean estVide() {
        return haut == null;
    }

    public int taille() {
        return taille;
    }

    public void empiler(T valeur) {
        haut = new Noeud(valeur, haut);
        taille++;
    }

    // Retire et retourne le sommet.
    public T depiler() {
        if (estVide()) {
            throw new IllegalStateException("Pile vide");
        }
        T valeur = haut.valeur;
        haut = haut.dessous;
        taille--;
        return valeur;
    }

    // Retourne le sommet sans le retirer.
    public T sommet() {
        if (estVide()) {
            throw new IllegalStateException("Pile vide");
        }
        return haut.valeur;
    }

    // Dépile les n éléments du haut (les n dernières consultations).
    // Si n dépasse la taille, la pile est vidée. Retourne le nombre d'éléments réellement retirés.
    public int supprimerDerniers(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Le nombre d'éléments à retirer doit être positif.");
        }
        int retires = 0;
        while (retires < n && !estVide()) {
            depiler();
            retires++;
        }
        return retires;
    }

    // Parcours du sommet vers le fond (sans modifier la pile).
    public Iterateur iterateur() {
        return new Iterateur();
    }

    public class Iterateur {
        private Noeud courant = haut;

        public boolean aSuivant() {
            return courant != null;
        }

        public T suivant() {
            T v = courant.valeur;
            courant = courant.dessous;
            return v;
        }
    }
}