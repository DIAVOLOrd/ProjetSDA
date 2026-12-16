package structures;

public class ArbreBinaire<T extends Comparable<T>> {

    // Action appliquée à chaque élément lors d'un parcours (remplace java.util.function).
    public interface Visiteur<T> {
        void visiter(T valeur);
    }

    // Condition utilisée pour chercher un élément autrement que par la clé de tri.
    public interface Critere<T> {
        boolean verifie(T valeur);
    }

    private class Noeud {
        T valeur;
        Noeud gauche;
        Noeud droite;

        Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud racine;
    private int taille;

    public boolean estVide() {
        return racine == null;
    }

    public int taille() {
        return taille;
    }

    // ---------- Insertion ----------
    // Retourne false (et n'insère rien) si une valeur « égale » (compareTo == 0) existe déjà.
    public boolean inserer(T valeur) {
        if (rechercher(valeur) != null) {
            return false;
        }
        racine = inserer(racine, valeur);
        taille++;
        return true;
    }

    private Noeud inserer(Noeud n, T valeur) {
        if (n == null) {
            return new Noeud(valeur);
        }
        if (valeur.compareTo(n.valeur) < 0) {
            n.gauche = inserer(n.gauche, valeur);
        } else {
            n.droite = inserer(n.droite, valeur);
        }
        return n;
    }

    // ---------- Recherche ----------
    // Retourne l'élément stocké dont compareTo vaut 0 avec la valeur donnée, sinon null.
    public T rechercher(T valeur) {
        Noeud courant = racine;
        while (courant != null) {
            int c = valeur.compareTo(courant.valeur);
            if (c == 0) {
                return courant.valeur;
            }
            courant = (c < 0) ? courant.gauche : courant.droite;
        }
        return null;
    }

    // Recherche par un critère quelconque (ex. le pseudo) : parcours préfixe, coût O(n).
    public T trouverPremier(Critere<T> critere) {
        return trouverPremier(racine, critere);
    }

    private T trouverPremier(Noeud n, Critere<T> critere) {
        if (n == null) {
            return null;
        }
        if (critere.verifie(n.valeur)) {
            return n.valeur;
        }
        T g = trouverPremier(n.gauche, critere);
        if (g != null) {
            return g;
        }
        return trouverPremier(n.droite, critere);
    }

    // ---------- Suppression ----------
    public boolean supprimer(T valeur) {
        if (rechercher(valeur) == null) {
            return false;
        }
        racine = supprimer(racine, valeur);
        taille--;
        return true;
    }

    private Noeud supprimer(Noeud n, T valeur) {
        int c = valeur.compareTo(n.valeur);
        if (c < 0) {
            n.gauche = supprimer(n.gauche, valeur);
        } else if (c > 0) {
            n.droite = supprimer(n.droite, valeur);
        } else {
            // Cas 1 et 2 : zéro ou un enfant -> on remplace le noeud par son enfant (ou null).
            if (n.gauche == null) {
                return n.droite;
            }
            if (n.droite == null) {
                return n.gauche;
            }
            // Cas 3 : deux enfants -> on recopie le successeur infixe (minimum du sous-arbre
            // droit) puis on supprime ce successeur, qui n'a pas d'enfant gauche.
            Noeud successeur = n.droite;
            while (successeur.gauche != null) {
                successeur = successeur.gauche;
            }
            n.valeur = successeur.valeur;
            n.droite = supprimer(n.droite, successeur.valeur);
        }
        return n;
    }

    // ---------- Parcours ----------
    public void parcoursInfixe(Visiteur<T> v) {
        infixe(racine, v);
    }

    public void parcoursPrefixe(Visiteur<T> v) {
        prefixe(racine, v);
    }

    public void parcoursPostfixe(Visiteur<T> v) {
        postfixe(racine, v);
    }

    private void infixe(Noeud n, Visiteur<T> v) {
        if (n == null) {
            return;
        }
        infixe(n.gauche, v);
        v.visiter(n.valeur);
        infixe(n.droite, v);
    }

    private void prefixe(Noeud n, Visiteur<T> v) {
        if (n == null) {
            return;
        }
        v.visiter(n.valeur);
        prefixe(n.gauche, v);
        prefixe(n.droite, v);
    }

    private void postfixe(Noeud n, Visiteur<T> v) {
        if (n == null) {
            return;
        }
        postfixe(n.gauche, v);
        postfixe(n.droite, v);
        v.visiter(n.valeur);
    }
}