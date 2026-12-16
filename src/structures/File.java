package structures;

public class File<T> {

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

    public void enfiler(T valeur) {
        Noeud n = new Noeud(valeur);
        if (estVide()) {
            tete = n;
        } else {
            queue.suivant = n;
        }
        queue = n;
        taille++;
    }

    public T defiler() {
        if (estVide()) {
            throw new IllegalStateException("File vide");
        }
        T v = tete.valeur;
        tete = tete.suivant;
        if (tete == null) {
            queue = null;
        }
        taille--;
        return v;
    }

    // Consulte le premier élément (le plus ancien arrivé) sans le retirer.
    public T premier() {
        if (estVide()) {
            throw new IllegalStateException("File vide");
        }
        return tete.valeur;
    }

    // Parcours de la tête (premier arrivé) vers la queue (dernier arrivé), sans modifier la file.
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