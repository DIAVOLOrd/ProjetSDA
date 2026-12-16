import modele.Publication;
import service.ReseauSocial;

public class TestPublications {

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
        r.ajouterUtilisateur("Dupont", "Alice", "alice", "alice@mail.com", "pw", "");
        r.ajouterUtilisateur("Martin", "Bob", "bob", "bob@mail.com", "pw", "");

        r.publier("alice", "p1");   // id 1
        r.publier("bob", "p2");     // id 2
        r.publier("alice", "p3");   // id 3
        r.publier("bob", "p4");     // id 4
        r.publier("alice", "p5");   // id 5

        System.out.println(r.nombrePublications("alice") + " " + r.nombrePublications("bob"));  // 3 2
        System.out.println(r.publicationsDe("alice"));   // 5, 3, 1 (plus récent en tête)

        System.out.println("--- récentes (3) ---");
        System.out.print(r.publicationsRecentes(3));      // 5, 4, 3
        System.out.println("--- récentes (10) ---");
        System.out.print(r.publicationsRecentes(10));     // 5, 4, 3, 2, 1
        erreur(() -> r.publicationsRecentes(0));

        System.out.println("--- modification ---");
        System.out.println(r.modifierPublication("alice", 3, "  p3 modifié  ").getContenu());
        erreur(() -> r.modifierPublication("alice", 2, "x"));      // appartient à bob
        erreur(() -> r.modifierPublication("alice", 3, "   "));    // vide
        erreur(() -> r.modifierPublication("zoe", 3, "x"));        // utilisateur absent

        System.out.println("--- recherche ---");
        System.out.println(r.rechercherPublication(4).getContenu());
        System.out.println(r.rechercherPublication(99) == null);

        System.out.println("--- J'aime ---");
        r.aimerPublication(5);
        System.out.println(r.aimerPublication(5).getNombreJaime());     // 2
        System.out.println(r.retirerJaime(5).getNombreJaime());         // 1
        System.out.println(r.retirerJaime(5).getNombreJaime());         // 0
        erreur(() -> r.retirerJaime(5));                                 // ne descend pas sous 0
        erreur(() -> r.aimerPublication(99));

        System.out.println("--- suppression ---");
        r.supprimerPublication("alice", 1);                              // queue de la liste
        System.out.println(r.rechercherPublication(1) == null);
        r.supprimerPublication("alice", 5);                              // tête de la liste
        r.supprimerPublication("alice", 3);                              // dernier élément restant
        System.out.println(r.nombrePublications("alice"));               // 0
        System.out.println(r.publicationsDe("alice"));
        erreur(() -> r.supprimerPublication("alice", 3));                // déjà supprimée

        r.publier("alice", "p6");                                        // id 6, liste vide puis réutilisée
        System.out.println(r.nombrePublications("alice"));               // 1
        System.out.print(r.publicationsRecentes(10));                    // 6, 4, 2
        Publication p = r.rechercherPublication(6);
        System.out.println(p.getIdAuteur() + " " + p.getNombreJaime());  // 1 0
    }
}