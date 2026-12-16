import modele.Utilisateur;
import service.ReseauSocial;
import structures.ArbreBinaire;

public class TestUtilisateurs {

    static void parcours(ArbreBinaire<Integer> a) {
        StringBuilder sb = new StringBuilder();
        a.parcoursInfixe(v -> sb.append(v).append(' '));
        sb.append("| ");
        a.parcoursPrefixe(v -> sb.append(v).append(' '));
        sb.append("| ");
        a.parcoursPostfixe(v -> sb.append(v).append(' '));
        System.out.println(sb + "(taille " + a.taille() + ")");
    }

    public static void main(String[] args) {
        // --- Arbre seul : infixe | préfixe | postfixe ---
        ArbreBinaire<Integer> a = new ArbreBinaire<>();
        int[] valeurs = {50, 30, 70, 20, 40, 60, 80};
        for (int v : valeurs) {
            a.inserer(v);
        }
        System.out.println(a.inserer(40));   // false : doublon
        parcours(a);
        a.supprimer(20);                      // cas 1 : feuille
        parcours(a);
        a.supprimer(80);
        a.supprimer(70);                      // cas 2 : un seul enfant (60)
        parcours(a);
        a.supprimer(50);                      // cas 3 : deux enfants (racine)
        parcours(a);
        System.out.println(a.supprimer(99));  // false : absent
        System.out.println(a.rechercher(40) + " " + a.rechercher(99));

        // --- Réseau : utilisateurs dans l'arbre ---
        ReseauSocial r = new ReseauSocial();
        r.ajouterUtilisateur("Dupont", "Alice", "alice", "alice@mail.com", "pw1", "Salut");
        r.ajouterUtilisateur("Martin", "Bob", "bob", "bob@mail.com", "pw2", "");
        r.ajouterUtilisateur("Durand", "Chloe", "chloe", "chloe@mail.com", "pw3", null);

        try {
            r.ajouterUtilisateur("X", "Y", "ALICE", "x@mail.com", "pw", "");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            r.ajouterUtilisateur("X", "Y", "zoe", "sans-arobase", "pw", "");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            r.ajouterUtilisateur("X", " ", "zoe", "z@mail.com", "pw", "");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println(r.nombreUtilisateurs());
        Utilisateur bob = r.trouverUtilisateur("BOB");
        System.out.println(bob.getId() + " " + (r.trouverUtilisateurParId(3) == r.trouverUtilisateur("chloe")));
        System.out.println(r.trouverUtilisateurParId(99) == null);

        r.modifierProfil("bob", null, "Robert", "bobby", "", null, "Nouvelle bio");
        System.out.println(r.trouverUtilisateur("bob") == null);
        System.out.println(r.trouverUtilisateur("bobby").getPrenom());
        try {
            r.modifierProfil("bobby", null, null, "alice", null, null, null);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.print(r.utilisateursInfixe());
        System.out.print(r.utilisateursPrefixe());
        r.supprimerUtilisateur("alice");
        System.out.println(r.nombreUtilisateurs());
        System.out.print(r.utilisateursPostfixe());
        System.out.println(r.trouverUtilisateurParId(1) == null);
    }
}