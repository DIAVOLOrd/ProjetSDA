import modele.Utilisateur;
import service.ReseauSocial;
import structures.ListeSimple;

public class TestAmis {

    static void inscrire(ReseauSocial r, String pseudo) {
        r.ajouterUtilisateur("Nom" + pseudo, "Prenom" + pseudo, pseudo, pseudo + "@mail.com", "pw", "");
    }

    static void afficher(String titre, ListeSimple<Utilisateur> l) {
        StringBuilder sb = new StringBuilder(titre + " : ");
        if (l == null) {
            sb.append("null");
        } else {
            ListeSimple<Utilisateur>.Iterateur it = l.iterateur();
            while (it.aSuivant()) {
                sb.append(it.suivant().getPseudo()).append(' ');
            }
        }
        System.out.println(sb.toString().trim());
    }

    static void erreur(Runnable action) {
        try {
            action.run();
            System.out.println("PAS D'ERREUR (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ReseauSocial r = new ReseauSocial();
        for (String p : new String[] {"a", "b", "c", "d", "e"}) {
            inscrire(r, p);
        }
        r.ajouterAmi("a", "b");
        r.ajouterAmi("a", "c");
        r.ajouterAmi("b", "d");
        r.ajouterAmi("c", "d");
        r.ajouterAmi("d", "e");

        erreur(() -> r.ajouterAmi("a", "a"));
        erreur(() -> r.ajouterAmi("b", "a"));
        erreur(() -> r.ajouterAmi("a", "zoe"));
        erreur(() -> r.amisCommuns("a", "a"));
        erreur(() -> r.supprimerAmi("a", "e"));

        System.out.println(r.sontAmis("a", "b") + " " + r.sontAmis("b", "a") + " " + r.sontAmis("a", "d"));
        System.out.println(r.nombreAmis("d") + " " + r.nombreAmis("a"));
        afficher("amis de d", r.amis("d"));
        afficher("communs b,c", r.amisCommuns("b", "c"));
        afficher("suggestions a", r.suggestionsAmis("a"));
        afficher("BFS a", r.parcoursLargeur("a"));
        afficher("DFS a", r.parcoursProfondeur("a"));
        afficher("chemin a->e", r.chemin("a", "e"));
        System.out.println(r.plusDAmis().getPseudo());

        r.publier("b", "post de b");
        r.publier("c", "post de c");
        System.out.print(r.filActualite("a"));     // posts de c puis de b
        System.out.println(r.filActualite("e"));   // l'ami d n'a rien publié

        r.supprimerUtilisateur("d");
        System.out.println(r.nombreUtilisateurs() + " " + r.nombreAmis("b") + " " + r.nombreAmis("e"));
        afficher("chemin a->e", r.chemin("a", "e"));
        erreur(() -> r.nombreAmis("d"));

        r.supprimerAmi("a", "b");
        erreur(() -> r.supprimerAmi("b", "a"));
        System.out.println(r.nombreAmis("a") + " " + r.nombreAmis("b"));
    }
}