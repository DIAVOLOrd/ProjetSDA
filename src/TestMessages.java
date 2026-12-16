import java.time.LocalDateTime;
import service.ReseauSocial;
import structures.File;

public class TestMessages {

    static void erreur(Runnable action) {
        try {
            action.run();
            System.out.println("PAS D'ERREUR (anormal)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    static String contenu(File<Integer> f) {
        StringBuilder sb = new StringBuilder();
        File<Integer>.Iterateur it = f.iterateur();
        while (it.aSuivant()) {
            sb.append(it.suivant()).append(' ');
        }
        return sb.toString().trim() + " (" + f.taille() + ")";
    }

    static void inscrire(ReseauSocial r, String pseudo) {
        r.ajouterUtilisateur("Nom" + pseudo, "Prenom" + pseudo, pseudo, pseudo + "@mail.com", "pw", "");
    }

    public static void main(String[] args) {
        // ---------- 1. File seule ----------
        File<Integer> f = new File<>();
        System.out.println(f.estVide() + " " + f.taille());          // true 0
        erreur(() -> f.premier());                                    // File vide
        erreur(() -> f.defiler());                                    // File vide
        f.enfiler(1);
        f.enfiler(2);
        f.enfiler(3);
        System.out.println(f.premier() + " " + contenu(f));           // 1 1 2 3 (3) : premier ne retire rien
        System.out.println(f.defiler() + " " + f.premier() + " " + contenu(f));  // 1 2 2 3 (2)
        f.defiler();
        f.defiler();
        f.enfiler(4);
        System.out.println(f.premier() + " " + contenu(f));           // 4 4 (1) : file vidée puis réutilisée

        // ---------- 2. Messages dans le réseau ----------
        ReseauSocial r = new ReseauSocial();
        for (String s : new String[] {"a", "b", "c"}) {
            inscrire(r, s);
        }
        r.definirHeure(LocalDateTime.of(2026, 12, 10, 9, 0));
        r.envoyerMessage("b", "a", "Salut");              // #1
        r.definirHeure(LocalDateTime.of(2026, 12, 10, 9, 5));
        r.envoyerMessage("c", "a", "Coucou");             // #2
        r.envoyerMessage("b", "a", "Tu viens ?");         // #3
        r.envoyerMessage("a", "b", "Oui");                // #4
        erreur(() -> r.envoyerMessage("a", "a", "moi"));
        erreur(() -> r.envoyerMessage("a", "zoe", "x"));
        erreur(() -> r.envoyerMessage("a", "b", "  "));

        System.out.println("--- boîte de a ---");
        System.out.print(r.messagesEnAttente("a"));        // #1, #2, #3 non lus, dans l'ordre d'arrivée
        System.out.println(r.nombreMessagesNonLus("a"));  // 3
        System.out.println(r.premierMessage("a"));        // #1 (non lu)
        System.out.println(r.nombreMessagesEnAttente("a"));  // 3 : consulter le premier ne retire rien

        System.out.println("--- marquer comme lu ---");
        r.marquerMessageLu("a", 2);
        System.out.println(r.nombreMessagesNonLus("a") + " " + r.nombreMessagesEnAttente("a"));  // 2 3 : #2 reste en attente
        erreur(() -> r.marquerMessageLu("a", 2));         // déjà lu
        erreur(() -> r.marquerMessageLu("a", 99));        // inexistant
        erreur(() -> r.marquerMessageLu("a", 4));         // envoyé par a, pas reçu

        System.out.println("--- traitement dans l'ordre d'arrivée ---");
        System.out.println(r.traiterMessage("a"));        // #1, maintenant lu
        System.out.println(r.traiterMessage("a"));        // #2
        System.out.print(r.messagesEnAttente("a"));        // #3 seulement
        System.out.print(r.messagesRecus("a"));            // traités #1 #2, en attente #3
        erreur(() -> r.marquerMessageLu("a", 1));         // traité donc déjà lu

        System.out.println("--- messages envoyés ---");
        System.out.print(r.messagesEnvoyes("b"));          // #1, #3
        System.out.print(r.messagesEnvoyes("a"));          // #4
        System.out.println(r.messagesEnvoyes("c").startsWith("Messages envoyés par c (1)"));  // true

        System.out.println("--- file vidée ---");
        r.traiterMessage("a");                             // #3
        System.out.println(r.messagesEnAttente("a"));
        erreur(() -> r.traiterMessage("a"));
        erreur(() -> r.premierMessage("a"));
        System.out.println(r.nombreMessagesNonLus("a"));  // 0

        System.out.println("--- expéditeur supprimé ---");
        r.supprimerUtilisateur("c");
        System.out.print(r.messagesRecus("a"));            // #2 de @#3 (compte supprimé)

        System.out.println("--- boîte de b ---");
        System.out.print(r.messagesEnAttente("b"));        // #4 de @a
        System.out.println(r.nombreMessagesNonLus("b"));   // 1
        erreur(() -> r.messagesRecus("c"));                // c n'existe plus
    }
}