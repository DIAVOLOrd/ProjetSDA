import java.time.LocalDateTime;
import service.ReseauSocial;
import structures.ListeCirculaire;

public class TestStories {

    static void erreur(Runnable action) {
        try {
            action.run();
            System.out.println("PAS D'ERREUR (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    static String tour(ListeCirculaire<Integer>.Iterateur it, int taille) {
        StringBuilder sb = new StringBuilder();
        while (it.aSuivant()) {
            sb.append(it.suivant()).append(' ');
        }
        return sb.toString().trim() + " (" + taille + ")";
    }

    static String tour(ListeCirculaire<Integer> l) {
        return tour(l.iterateur(), l.taille());
    }

    static void inscrire(ReseauSocial r, String pseudo) {
        r.ajouterUtilisateur("Nom" + pseudo, "Prenom" + pseudo, pseudo, pseudo + "@mail.com", "pw", "");
    }

    public static void main(String[] args) {
        // ---------- 1. ListeCirculaire seule ----------
        ListeCirculaire<Integer> l = new ListeCirculaire<>();
        System.out.println(l.courant() + " " + l.avancer() + " " + l.position() + " [" + tour(l) + "]");  // null null 0 [ (0)]
        for (int i = 1; i <= 4; i++) {
            l.ajouter(i);
        }
        System.out.println(tour(l) + " courant " + l.courant() + " pos " + l.position());  // 1 2 3 4 (4) courant 1 pos 1
        System.out.println(l.reculer() + " pos " + l.position());     // 4 pos 4 : avant le premier, le dernier
        System.out.println(l.avancer() + " pos " + l.position());     // 1 pos 1 : après le dernier, le premier
        l.avancer();
        l.avancer();
        System.out.println(l.courant() + " | tour depuis le courant : " + tour(l.tourDepuisCourant(), l.taille()));  // 3 | 3 4 1 2 (4)
        l.supprimer(3);                                                // sous le curseur -> passe au suivant (4)
        System.out.println(tour(l) + " courant " + l.courant());      // 1 2 4 (3) courant 4
        l.supprimer(1);                                                // la tête
        System.out.println(tour(l) + " courant " + l.courant() + " suivant " + l.avancer());  // 2 4 (2) courant 4 suivant 2
        System.out.println(l.supprimer(99) + " " + l.contient(4));    // false true
        System.out.println(l.supprimerSi(x -> x % 2 == 0) + " " + l.estVide() + " " + l.courant());  // 2 true null
        for (int i = 5; i <= 8; i++) {
            l.ajouter(i);
        }
        System.out.println(l.supprimerSi(x -> x > 6) + " " + tour(l) + " recule " + l.reculer());  // 2 5 6 (2) recule 6
        l.supprimer(5);
        System.out.println(tour(l) + " " + l.avancer() + " " + l.reculer());  // 6 (1) 6 6 : un seul élément, il se suit lui-même
        l.ajouter(9);
        System.out.println(l.positionner(x -> x == 9) + " " + l.courant() + " " + l.positionner(x -> x == 0)
            + " " + l.trouverPremier(x -> x > 5));                   // true 9 false 6

        // ---------- 2. Stories dans le réseau (heure fixée) ----------
        ReseauSocial r = new ReseauSocial();
        inscrire(r, "a");
        inscrire(r, "b");
        LocalDateTime t0 = LocalDateTime.of(2026, 12, 10, 10, 0);

        r.definirHeure(t0);
        r.publierStory("a", "Bonjour");                     // #1, expire à t0+24h
        r.definirHeure(t0.plusHours(2));
        r.publierStory("a", "Café du matin");               // #2, expire à t0+26h
        r.definirHeure(t0.plusHours(5));
        r.publierStory("a", "Soirée Java");                 // #3, expire à t0+29h
        r.publierStory("b", "Story de b");                  // #4, expire à t0+29h
        erreur(() -> r.publierStory("a", "   "));

        System.out.println("--- à t0+5h ---");
        System.out.print(r.storiesDe("a"));                  // #1 (19 h 0 min), #2 (21 h), #3 (24 h)
        System.out.println(r.storySuivante("a"));            // (2/3) #2
        System.out.println(r.storySuivante("a"));            // (3/3) #3
        System.out.println(r.storySuivante("a"));            // (1/3) #1 : retour à la première
        System.out.println(r.storyPrecedente("a"));          // (3/3) #3 : avant la première, la dernière
        System.out.print(r.storiesDepuisCourante("a"));      // #3, #1, #2
        System.out.println(r.rechercherStory("a", "CAFÉ"));  // (2/3) #2
        erreur(() -> r.rechercherStory("a", "xyz"));
        System.out.println(r.nombreStories("a") + " " + r.nombreStories("b"));  // 3 1

        System.out.println("--- à t0+24h : #1 expire pile maintenant ---");
        r.definirHeure(t0.plusHours(24));
        System.out.print(r.storiesDe("a"));                  // #2 (2 h), #3 (5 h), curseur toujours sur #2
        System.out.println(r.storyCourante("a"));            // (1/2) #2

        System.out.println("--- à t0+26h : #2 expire ---");
        r.definirHeure(t0.plusHours(26));
        System.out.println(r.supprimerStoriesExpirees());    // 1 (#2) ; #3 et #4 sont encore valides
        System.out.println(r.storyCourante("a"));            // (1/1) #3 : le curseur a suivi

        System.out.println("--- à t0+30h : tout est expiré ---");
        r.definirHeure(t0.plusHours(30));
        System.out.println(r.supprimerStoriesExpirees());    // 2 (#3 et #4)
        System.out.println(r.supprimerStoriesExpirees());    // 0
        System.out.println(r.storiesDe("a"));                // Aucune story pour a.
        erreur(() -> r.storyCourante("a"));
        erreur(() -> r.storySuivante("b"));

        System.out.println("--- suppression par l'auteur ---");
        r.publierStory("b", "Nouvelle");                     // #5
        erreur(() -> r.supprimerStory("a", 5));              // appartient à b
        r.supprimerStory("b", 5);
        System.out.println(r.nombreStories("b"));            // 0
        erreur(() -> r.supprimerStory("b", 5));              // déjà supprimée
        erreur(() -> r.storiesDe("zoe"));

        System.out.println("--- horloge réelle ---");
        r.definirHeure(null);
        r.publierStory("a", "En direct");
        System.out.println(r.nombreStories("a"));            // 1 (valide pendant 24 h)
    }
}