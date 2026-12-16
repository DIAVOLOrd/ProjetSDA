import service.ReseauSocial;

public class TestStats {

    static void erreur(Runnable action) {
        try {
            action.run();
            System.out.println("PAS D'ERREUR (anormal)");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    static void inscrire(ReseauSocial r, String pseudo) {
        r.ajouterUtilisateur("Nom" + pseudo, "Prenom" + pseudo, pseudo, pseudo + "@mail.com", "pw", "");
    }

    public static void main(String[] args) {
        // Réseau vide : aucune statistique possible.
        ReseauSocial vide = new ReseauSocial();
        System.out.println(vide.plusDAmis() == null);               // true
        System.out.println(vide.plusDePublications() == null);      // true
        System.out.println(vide.publicationPlusAimee() == null);    // true
        System.out.println(vide.publicationPlusAimeeTexte());       // Aucune publication.

        ReseauSocial r = new ReseauSocial();
        for (String s : new String[] {"alice", "bob", "chloe", "david"}) {
            inscrire(r, s);
        }
        // Utilisateurs sans publication : on retourne quand même le premier (0 publication).
        System.out.println(r.plusDePublications().getPseudo());     // alice
        System.out.println(r.publicationPlusAimee() == null);       // true : aucune publication

        r.ajouterAmi("alice", "bob");
        r.ajouterAmi("alice", "chloe");
        r.ajouterAmi("alice", "david");
        r.ajouterAmi("bob", "chloe");

        r.publier("bob", "a");      // #1
        r.publier("bob", "b");      // #2
        r.publier("chloe", "c");    // #3
        r.aimerPublication(3);
        r.aimerPublication(3);
        r.aimerPublication(1);

        System.out.println(r.plusDAmis().getPseudo() + " " + r.nombreAmis("alice"));             // alice 3
        System.out.println(r.plusDePublications().getPseudo() + " " + r.nombrePublications("bob"));  // bob 2
        System.out.println(r.publicationPlusAimee().getId());          // 3
        System.out.println(r.publicationPlusAimeeTexte().startsWith("[@chloe] Publication #3"));  // true

        // En cas d'égalité, c'est la première rencontrée (ordre croissant des id) qui l'emporte.
        r.aimerPublication(1);
        System.out.println(r.publicationPlusAimee().getId());          // 1 (2 J'aime comme #3, mais bob passe avant chloe)

        // Les statistiques suivent les suppressions.
        r.supprimerUtilisateur("alice");
        System.out.println(r.plusDAmis().getPseudo() + " " + r.nombreAmis("bob"));               // bob 1
        r.supprimerPublication("bob", 1);
        System.out.println(r.publicationPlusAimee().getId());          // 3
        erreur(() -> r.nombreAmis("alice"));
    }
}