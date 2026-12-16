import structures.Graphe;
import structures.ListeSimple;

public class TestGraphe {

    static void afficher(String titre, ListeSimple<String> l) {
        StringBuilder sb = new StringBuilder(titre + " : ");
        if (l == null) {
            sb.append("null");
        } else {
            ListeSimple<String>.Iterateur it = l.iterateur();
            while (it.aSuivant()) {
                sb.append(it.suivant()).append(' ');
            }
        }
        System.out.println(sb.toString().trim());
    }

    public static void main(String[] args) {
        Graphe<String> g = new Graphe<>();
        String[] noms = {"A", "B", "C", "D", "E", "F"};
        for (String s : noms) {
            g.ajouterSommet(s);
        }
        System.out.println(g.ajouterSommet("A"));          // false : doublon

        g.ajouterArete("A", "B");
        g.ajouterArete("A", "C");
        g.ajouterArete("B", "D");
        g.ajouterArete("C", "D");
        g.ajouterArete("D", "E");
        System.out.println(g.ajouterArete("A", "A"));      // false : boucle
        System.out.println(g.ajouterArete("B", "A"));      // false : déjà là (non orienté)
        System.out.println(g.ajouterArete("A", "Z"));      // false : sommet absent
        System.out.println(g.nombreSommets() + " " + g.nombreAretes());   // 6 5
        System.out.println(g.sontAdjacents("A", "B") + " " + g.sontAdjacents("B", "A")
            + " " + g.sontAdjacents("A", "D"));            // true true false

        System.out.println(g.degre("D") + " " + g.degre("F") + " " + g.degre("Z"));  // 3 0 -1
        afficher("voisins de D", g.voisins("D"));          // B C E
        afficher("BFS depuis A", g.parcoursLargeur("A"));  // A B C D E
        afficher("DFS depuis A", g.parcoursProfondeur("A")); // A B D C E
        afficher("BFS depuis F", g.parcoursLargeur("F"));  // F
        afficher("communs B,C", g.amisCommuns("B", "C"));  // A D
        afficher("communs A,D", g.amisCommuns("A", "D"));  // B C
        afficher("suggestions A", g.suggestions("A"));     // D
        afficher("suggestions E", g.suggestions("E"));     // B C
        afficher("suggestions F", g.suggestions("F"));     // (vide)
        afficher("chemin A->E", g.chemin("A", "E"));       // A B D E
        afficher("chemin A->F", g.chemin("A", "F"));       // null
        afficher("chemin A->A", g.chemin("A", "A"));       // A

        System.out.println(g.supprimerArete("A", "B"));    // true
        System.out.println(g.supprimerArete("A", "B"));    // false
        System.out.println(g.nombreAretes() + " " + g.degre("A") + " " + g.degre("B"));  // 4 1 1
        g.ajouterArete("A", "B");

        System.out.println(g.supprimerSommet("D"));        // true
        System.out.println(g.nombreSommets() + " " + g.nombreAretes());   // 5 2
        System.out.println(g.degre("B") + " " + g.degre("C") + " " + g.degre("E"));  // 1 1 0
        afficher("chemin A->E", g.chemin("A", "E"));       // null
        System.out.println(g.supprimerSommet("D"));        // false
    }
}