import service.ReseauSocial;
import structures.Pile;

public class TestHistorique {

    static void erreur(Runnable action) {
        try {
            action.run();
            System.out.println("PAS D'ERREUR (anormal)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    static String contenu(Pile<Integer> p) {
        StringBuilder sb = new StringBuilder();
        Pile<Integer>.Iterateur it = p.iterateur();
        while (it.aSuivant()) {
            sb.append(it.suivant()).append(' ');
        }
        return sb.toString().trim() + " (" + p.taille() + ")";
    }

    static void inscrire(ReseauSocial r, String pseudo) {
        r.ajouterUtilisateur("Nom" + pseudo, "Prenom" + pseudo, pseudo, pseudo + "@mail.com", "pw", "");
    }

    // Début du profil seulement (« Utilisateur #2 : Prenomb Nomb ») : le reste contient la date du jour.
    static String ligne1(String s) {
        int i = s.indexOf(" (@");
        return i < 0 ? s : s.substring(0, i);
    }

    public static void main(String[] args) {
        // ---------- 1. Pile seule ----------
        Pile<Integer> p = new Pile<>();
        System.out.println(p.estVide() + " " + p.taille());              // true 0
        erreur(() -> p.depiler());                                        // Pile vide
        erreur(() -> p.sommet());                                         // Pile vide
        for (int i = 1; i <= 5; i++) {
            p.empiler(i);
        }
        System.out.println(contenu(p));                                   // 5 4 3 2 1 (5)
        System.out.println(p.sommet() + " " + p.taille());                // 5 5 (sommet ne retire rien)
        System.out.println(p.depiler() + " " + contenu(p));               // 5 4 3 2 1 (4)
        System.out.println(p.supprimerDerniers(2) + " " + contenu(p));    // 2 2 1 (2)
        System.out.println(p.supprimerDerniers(10) + " " + p.estVide());  // 2 true
        erreur(() -> p.supprimerDerniers(-1));
        p.empiler(9);
        System.out.println(contenu(p));                                   // 9 (1) : réutilisable

        // ---------- 2. Historique dans le réseau ----------
        ReseauSocial r = new ReseauSocial();
        for (String s : new String[] {"a", "b", "c", "d"}) {
            inscrire(r, s);
        }
        System.out.print(r.historique("a"));                              // Historique vide.
        System.out.println();
        erreur(() -> r.profilActuel("a"));
        erreur(() -> r.revenirProfilPrecedent("a"));

        System.out.println(ligne1(r.consulterProfil("a", "b")));          // Utilisateur #2 ...
        r.consulterProfil("a", "c");
        r.consulterProfil("a", "c");                                      // même profil : pas empilé deux fois
        r.consulterProfil("a", "d");
        System.out.print(r.historique("a"));                              // > d, c, b (3)
        System.out.println(ligne1(r.profilActuel("a")));                  // #4 (d)

        System.out.println("--- retour arrière ---");
        System.out.println(ligne1(r.revenirProfilPrecedent("a")));        // #3 (c)
        System.out.println(ligne1(r.revenirProfilPrecedent("a")));        // #2 (b)
        erreur(() -> r.revenirProfilPrecedent("a"));                      // b est le seul restant
        System.out.print(r.historique("a"));                              // > b (1) : intact après l'erreur

        System.out.println("--- compte supprimé dans l'historique ---");
        r.consulterProfil("a", "c");
        r.consulterProfil("a", "d");                                      // pile : d, c, b
        r.supprimerUtilisateur("c");
        System.out.print(r.historique("a"));                              // > d, c (compte supprimé), b
        System.out.println(ligne1(r.revenirProfilPrecedent("a")));        // saute c : #2 (b)
        System.out.print(r.historique("a"));                              // > b (1)

        r.consulterProfil("a", "d");
        r.supprimerUtilisateur("d");
        System.out.println(r.profilActuel("a"));                          // profil affiché supprimé
        System.out.println(ligne1(r.revenirProfilPrecedent("a")));        // #2 (b)

        System.out.println("--- supprimer les dernières consultations ---");
        r.consulterProfil("a", "a");                                      // on peut consulter son propre profil
        System.out.print(r.historique("a"));                              // > a, b (2)
        System.out.println(r.supprimerDernieresConsultations("a", 1));    // 1
        System.out.print(r.historique("a"));                              // > b (1)
        System.out.println(r.supprimerDernieresConsultations("a", 50));   // 1 (pile vidée)
        System.out.println(r.historiqueVide("a"));                        // true
        erreur(() -> r.supprimerDernieresConsultations("a", 1));          // historique vide
        erreur(() -> r.supprimerDernieresConsultations("b", 0));          // n invalide
        erreur(() -> r.consulterProfil("a", "zoe"));                      // cible absente
        erreur(() -> r.historique("zoe"));                                // visiteur absent

        System.out.println("--- historiques indépendants ---");
        r.consulterProfil("b", "a");
        System.out.print(r.historique("b"));                              // > a (1)
        System.out.print(r.historique("a"));                              // Historique vide.
        System.out.println();
    }
}