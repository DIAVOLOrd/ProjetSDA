package structures;

// Graphe non orienté générique. Chaque sommet porte sa liste d'adjacence,
// construite avec ListeSimple (liste chaînée écrite à la main).
// Deux sommets sont considérés identiques si equals() retourne true.
public class Graphe<T> {

    private class Noeud {
        T valeur;
        ListeSimple<Noeud> adjacents = new ListeSimple<>();
        boolean visite;
        Noeud parent;

        Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private ListeSimple<Noeud> noeuds = new ListeSimple<>();
    private int nombreAretes;

    // ---------- Sommets ----------

    public int nombreSommets() {
        return noeuds.taille();
    }

    public int nombreAretes() {
        return nombreAretes;
    }

    public boolean contient(T valeur) {
        return trouver(valeur) != null;
    }

    // Retourne false si le sommet existe déjà.
    public boolean ajouterSommet(T valeur) {
        if (trouver(valeur) != null) {
            return false;
        }
        noeuds.ajouterEnQueue(new Noeud(valeur));
        return true;
    }

    // Retire le sommet ET toutes les arêtes qui le touchent.
    public boolean supprimerSommet(T valeur) {
        Noeud n = trouver(valeur);
        if (n == null) {
            return false;
        }
        ListeSimple<Noeud>.Iterateur it = n.adjacents.iterateur();
        while (it.aSuivant()) {
            it.suivant().adjacents.supprimer(n);
            nombreAretes--;
        }
        noeuds.supprimer(n);
        return true;
    }

    public ListeSimple<T> sommets() {
        ListeSimple<T> resultat = new ListeSimple<>();
        ListeSimple<Noeud>.Iterateur it = noeuds.iterateur();
        while (it.aSuivant()) {
            resultat.ajouterEnQueue(it.suivant().valeur);
        }
        return resultat;
    }

    // ---------- Arêtes ----------

    // Retourne false si un sommet est absent, si a == b (pas de boucle) ou si l'arête existe déjà.
    public boolean ajouterArete(T a, T b) {
        Noeud na = trouver(a);
        Noeud nb = trouver(b);
        if (na == null || nb == null || na == nb) {
            return false;
        }
        if (na.adjacents.contient(nb)) {
            return false;
        }
        na.adjacents.ajouterEnQueue(nb);
        nb.adjacents.ajouterEnQueue(na);
        nombreAretes++;
        return true;
    }

    public boolean supprimerArete(T a, T b) {
        Noeud na = trouver(a);
        Noeud nb = trouver(b);
        if (na == null || nb == null) {
            return false;
        }
        if (!na.adjacents.supprimer(nb)) {
            return false;
        }
        nb.adjacents.supprimer(na);
        nombreAretes--;
        return true;
    }

    public boolean sontAdjacents(T a, T b) {
        Noeud na = trouver(a);
        Noeud nb = trouver(b);
        return na != null && nb != null && na.adjacents.contient(nb);
    }

    // ---------- Voisinage ----------

    // Copie des voisins (null si le sommet est absent).
    public ListeSimple<T> voisins(T valeur) {
        Noeud n = trouver(valeur);
        if (n == null) {
            return null;
        }
        ListeSimple<T> resultat = new ListeSimple<>();
        ListeSimple<Noeud>.Iterateur it = n.adjacents.iterateur();
        while (it.aSuivant()) {
            resultat.ajouterEnQueue(it.suivant().valeur);
        }
        return resultat;
    }

    // Degré = nombre de voisins ; -1 si le sommet est absent.
    public int degre(T valeur) {
        Noeud n = trouver(valeur);
        return (n == null) ? -1 : n.adjacents.taille();
    }

    // Voisins communs à a et b (null si un des deux est absent).
    public ListeSimple<T> amisCommuns(T a, T b) {
        Noeud na = trouver(a);
        Noeud nb = trouver(b);
        if (na == null || nb == null) {
            return null;
        }
        ListeSimple<T> resultat = new ListeSimple<>();
        ListeSimple<Noeud>.Iterateur it = na.adjacents.iterateur();
        while (it.aSuivant()) {
            Noeud v = it.suivant();
            if (nb.adjacents.contient(v)) {
                resultat.ajouterEnQueue(v.valeur);
            }
        }
        return resultat;
    }

    // Suggestions : voisins des voisins, sauf le sommet lui-même et ses voisins actuels, sans doublon.
    public ListeSimple<T> suggestions(T valeur) {
        Noeud n = trouver(valeur);
        if (n == null) {
            return null;
        }
        ListeSimple<T> resultat = new ListeSimple<>();
        ListeSimple<Noeud>.Iterateur ia = n.adjacents.iterateur();
        while (ia.aSuivant()) {
            Noeud ami = ia.suivant();
            ListeSimple<Noeud>.Iterateur iaa = ami.adjacents.iterateur();
            while (iaa.aSuivant()) {
                Noeud candidat = iaa.suivant();
                if (candidat != n
                        && !n.adjacents.contient(candidat)
                        && !resultat.contient(candidat.valeur)) {
                    resultat.ajouterEnQueue(candidat.valeur);
                }
            }
        }
        return resultat;
    }

    // ---------- Parcours ----------

    // BFS : ordre de visite à partir de la source (null si absente).
    public ListeSimple<T> parcoursLargeur(T source) {
        Noeud depart = trouver(source);
        if (depart == null) {
            return null;
        }
        reinitialiser();
        ListeSimple<T> ordre = new ListeSimple<>();
        File<Noeud> file = new File<>();
        depart.visite = true;
        file.enfiler(depart);
        while (!file.estVide()) {
            Noeud courant = file.defiler();
            ordre.ajouterEnQueue(courant.valeur);
            ListeSimple<Noeud>.Iterateur it = courant.adjacents.iterateur();
            while (it.aSuivant()) {
                Noeud voisin = it.suivant();
                if (!voisin.visite) {
                    voisin.visite = true;
                    file.enfiler(voisin);
                }
            }
        }
        return ordre;
    }

    // DFS récursif : ordre de visite à partir de la source (null si absente).
    public ListeSimple<T> parcoursProfondeur(T source) {
        Noeud depart = trouver(source);
        if (depart == null) {
            return null;
        }
        reinitialiser();
        ListeSimple<T> ordre = new ListeSimple<>();
        explorer(depart, ordre);
        return ordre;
    }

    private void explorer(Noeud n, ListeSimple<T> ordre) {
        n.visite = true;
        ordre.ajouterEnQueue(n.valeur);
        ListeSimple<Noeud>.Iterateur it = n.adjacents.iterateur();
        while (it.aSuivant()) {
            Noeud voisin = it.suivant();
            if (!voisin.visite) {
                explorer(voisin, ordre);
            }
        }
    }

    // Plus court chemin (en nombre d'arêtes) par BFS ; null s'il n'existe pas ou si un sommet est absent.
    public ListeSimple<T> chemin(T source, T destination) {
        Noeud depart = trouver(source);
        Noeud arrivee = trouver(destination);
        if (depart == null || arrivee == null) {
            return null;
        }
        reinitialiser();
        File<Noeud> file = new File<>();
        depart.visite = true;
        file.enfiler(depart);
        while (!file.estVide()) {
            Noeud courant = file.defiler();
            if (courant == arrivee) {
                break;
            }
            ListeSimple<Noeud>.Iterateur it = courant.adjacents.iterateur();
            while (it.aSuivant()) {
                Noeud voisin = it.suivant();
                if (!voisin.visite) {
                    voisin.visite = true;
                    voisin.parent = courant;
                    file.enfiler(voisin);
                }
            }
        }
        if (!arrivee.visite) {
            return null;
        }
        // On remonte les parents depuis l'arrivée : ajouterEnTete remet le chemin dans le bon sens.
        ListeSimple<T> chemin = new ListeSimple<>();
        Noeud n = arrivee;
        while (n != null) {
            chemin.ajouterEnTete(n.valeur);
            n = n.parent;
        }
        return chemin;
    }

    // ---------- Outils internes ----------

    private Noeud trouver(T valeur) {
        ListeSimple<Noeud>.Iterateur it = noeuds.iterateur();
        while (it.aSuivant()) {
            Noeud n = it.suivant();
            if (n.valeur.equals(valeur)) {
                return n;
            }
        }
        return null;
    }

    private void reinitialiser() {
        ListeSimple<Noeud>.Iterateur it = noeuds.iterateur();
        while (it.aSuivant()) {
            Noeud n = it.suivant();
            n.visite = false;
            n.parent = null;
        }
    }
}