import service.ReseauSocial;
import structures.ListeDouble;

public class TestFil {

    static void erreur(Runnable action) {
        try {
            action.run();
            System.out.println("PAS D'ERREUR (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    static String avant(ListeDouble<Integer> l) {
        StringBuilder sb = new StringBuilder();
        ListeDouble<Integer>.Iterateur it = l.iterateur();
        while (it.aSuivant()) {
            sb.append(it.suivant()).append(' ');
        }
        return sb.toString().trim() + " (" + l.taille() + ")";
    }

    static String arriere(ListeDouble<Integer> l) {
        StringBuilder sb = new StringBuilder();
        ListeDouble<Integer>.IterateurInverse it = l.iterateurInverse();
        while (it.aPrecedent()) {
            sb.append(it.precedent()).append(' ');
        }
        return sb.toString().trim();
    }

    static void inscrire(ReseauSocial r, String pseudo) {
        r.ajouterUtilisateur("Nom" + pseudo, "Prenom" + pseudo, pseudo, pseudo + "@mail.com", "pw", "");
    }

    public static void main(String[] args) {
        // ---------- 1. ListeDouble seule ----------
        ListeDouble<Integer> l = new ListeDouble<>();
        System.out.println(l.courant() + " " + l.avancer() + " " + l.position());   // null false 0
        l.ajouter(1);
        l.ajouter(2);
        l.ajouter(3);
        l.ajouterEnTete(0);
        System.out.println(avant(l) + " | " + arriere(l));                           // 0 1 2 3 (4) | 3 2 1 0
        System.out.println(l.courant() + " " + l.position());                         // 0 1
        l.avancer();
        l.avancer();
        l.avancer();
        System.out.println(l.courant() + " " + l.avancer() + " " + l.position());    // 3 false 4
        l.supprimer(3);                                                               // curseur sur 3 -> passe au précédent (2)
        System.out.println(l.courant() + " " + avant(l) + " | " + arriere(l));       // 2 0 1 2 (3) | 2 1 0
        l.allerAuDebut();
        l.supprimer(0);                                                               // curseur sur 0 -> passe au suivant (1)
        System.out.println(l.courant() + " " + avant(l));                             // 1 1 2 (2)
        System.out.println(l.positionner(x -> x == 2) + " " + l.courant() + " " + l.positionner(x -> x == 9));  // true 2 false
        l.supprimer(1);
        l.supprimer(2);
        System.out.println(l.courant() + " " + l.estVide() + " " + l.taille() + " " + l.avancer() + " " + l.reculer());  // null true 0 false false
        l.ajouterEnTete(7);
        System.out.println(l.courant() + " " + avant(l));                             // 7 7 (1)

        // ---------- 2. Fil d'actualité ----------
        ReseauSocial r = new ReseauSocial();
        for (String p : new String[] {"a", "b", "c", "d", "x"}) {
            inscrire(r, p);
        }
        r.ajouterAmi("a", "b");
        r.ajouterAmi("a", "c");

        r.publier("b", "p1");   // id 1
        r.publier("c", "p2");   // id 2
        r.publier("d", "p3");   // id 3 (d n'est pas ami de a)
        r.publier("b", "p4");   // id 4

        System.out.println("--- fil de a : avant puis arrière ---");
        System.out.print(r.filActualite("a"));            // 4, 2, 1 (curseur sur 4)
        System.out.print(r.filActualiteInverse("a"));     // 1, 2, 4

        System.out.println("--- navigation ---");
        System.out.println(r.filCourante("a"));           // (1/3) #4
        System.out.println(r.filSuivante("a"));           // (2/3) #2
        System.out.println(r.filSuivante("a"));           // (3/3) #1
        erreur(() -> r.filSuivante("a"));                 // fin du fil
        System.out.println(r.filPrecedente("a"));         // (2/3) #2
        System.out.println(r.filPrecedente("a"));         // (1/3) #4
        erreur(() -> r.filPrecedente("a"));               // début du fil

        System.out.println("--- une nouvelle publication d'un ami arrive en tête ---");
        r.publier("c", "p5");                             // id 5
        System.out.println(r.filCourante("a"));           // (2/4) #4 : le curseur n'a pas bougé de publication
        System.out.print(r.filActualite("a"));            // 5, 4(>), 2, 1

        System.out.println("--- recherche et retrait du fil ---");
        System.out.println(r.rechercherDansFil("a", 1));  // (4/4) #1
        erreur(() -> r.rechercherDansFil("a", 3));        // #3 n'est pas dans le fil de a
        r.supprimerDuFil("a", 4);
        System.out.println(r.filCourante("a"));           // (3/3) #1
        r.filPrecedente("a");                             // sur #2
        r.supprimerDuFil("a", 2);                         // supprime la publication sous le curseur
        System.out.println(r.filCourante("a"));           // (2/2) #1
        erreur(() -> r.supprimerDuFil("a", 99));

        System.out.println("--- l'auteur supprime sa publication ---");
        r.supprimerPublication("b", 1);                   // retirée du fil de a
        System.out.print(r.filActualite("a"));            // 5 seulement
        System.out.println(r.filCourante("a"));           // (1/1) #5

        System.out.println("--- changement d'amis : fil reconstruit ---");
        r.ajouterAmi("a", "d");
        System.out.print(r.filActualite("a"));            // 5, 4, 3, 2 (curseur sur 5)
        r.supprimerAmi("a", "b");
        System.out.print(r.filActualite("a"));            // 5, 3, 2
        r.supprimerUtilisateur("c");
        System.out.print(r.filActualite("a"));            // 3 seulement
        r.supprimerDuFil("a", 3);
        System.out.println(r.filActualite("a"));          // vide
        r.actualiserFil("a");
        System.out.print(r.filActualite("a"));            // 3 de nouveau

        System.out.println("--- fil vide ---");
        System.out.println(r.filActualite("x"));
        erreur(() -> r.filSuivante("x"));
        erreur(() -> r.filActualite("zoe"));
    }
}