package UI;

import java.util.Scanner;
import modele.Message;
import modele.Publication;
import modele.Story;
import modele.Utilisateur;
import service.ReseauSocial;
import structures.ListeSimple;

public class MenuConsole {

    private ReseauSocial reseau = new ReseauSocial();
    private Scanner clavier = new Scanner(System.in);

    public void demarrer() {
        int choix = -1;
        while (choix != 0) {
            afficherMenu();
            try {
                choix = lireEntier("Votre choix : ");
                executer(choix);
            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        System.out.println("Au revoir.");
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== RESEAU SOCIAL =====");
        System.out.println("-- Utilisateurs --");
        System.out.println(" 1. Inscrire un utilisateur");
        System.out.println(" 2. Modifier le profil d'un utilisateur");
        System.out.println(" 3. Supprimer un utilisateur");
        System.out.println(" 4. Rechercher un utilisateur par identifiant");
        System.out.println(" 5. Rechercher un utilisateur par pseudo");
        System.out.println(" 6. Afficher les utilisateurs (infixe : ordre croissant des id)");
        System.out.println(" 7. Afficher les utilisateurs (préfixe)");
        System.out.println(" 8. Afficher les utilisateurs (postfixe)");
        System.out.println(" 9. Nombre total d'utilisateurs");
        System.out.println("-- Relations d'amitié --");
        System.out.println("10. Ajouter une relation d'amitié");
        System.out.println("11. Supprimer une relation d'amitié");
        System.out.println("12. Afficher la liste des amis d'un utilisateur");
        System.out.println("13. Vérifier si deux utilisateurs sont amis");
        System.out.println("14. Nombre d'amis d'un utilisateur (degré)");
        System.out.println("15. Amis communs de deux utilisateurs");
        System.out.println("16. Suggestions d'amis");
        System.out.println("17. Parcours en largeur (BFS) depuis un utilisateur");
        System.out.println("18. Parcours en profondeur (DFS) depuis un utilisateur");
        System.out.println("19. Plus court chemin entre deux utilisateurs");
        System.out.println("-- Publications --");
        System.out.println("20. Publier");
        System.out.println("21. Modifier une publication");
        System.out.println("22. Supprimer une publication");
        System.out.println("23. Rechercher une publication par identifiant");
        System.out.println("24. Afficher les publications d'un utilisateur");
        System.out.println("25. Compter les publications d'un utilisateur");
        System.out.println("26. Afficher les publications les plus récentes");
        System.out.println("27. Aimer une publication");
        System.out.println("28. Retirer un « J'aime »");
        System.out.println("29. Publication la plus aimée");
        System.out.println("-- Fil d'actualité --");
        System.out.println("30. Afficher le fil d'actualité (parcours avant)");
        System.out.println("31. Afficher le fil d'actualité (parcours arrière)");
        System.out.println("32. Publication courante du fil");
        System.out.println("33. Publication suivante du fil");
        System.out.println("34. Publication précédente du fil");
        System.out.println("35. Rechercher une publication dans le fil");
        System.out.println("36. Retirer une publication du fil");
        System.out.println("37. Actualiser le fil");
        System.out.println("-- Historique de navigation --");
        System.out.println("38. Consulter un profil");
        System.out.println("39. Profil actuellement affiché");
        System.out.println("40. Revenir au profil précédent");
        System.out.println("41. Afficher l'historique");
        System.out.println("42. Supprimer les dernières consultations");
        System.out.println("-- Stories (visibles 24 h) --");
        System.out.println("43. Publier une story");
        System.out.println("44. Afficher les stories d'un utilisateur");
        System.out.println("45. Parcours circulaire à partir de la story courante");
        System.out.println("46. Story courante");
        System.out.println("47. Story suivante (après la dernière : retour à la première)");
        System.out.println("48. Story précédente (avant la première : la dernière)");
        System.out.println("49. Rechercher une story par mot-clé");
        System.out.println("50. Supprimer une story");
        System.out.println("51. Supprimer les stories expirées du réseau");
        System.out.println("-- Messages --");
        System.out.println("52. Envoyer un message");
        System.out.println("53. Consulter le premier message en attente");
        System.out.println("54. Traiter le message suivant (ordre d'arrivée)");
        System.out.println("55. Afficher les messages en attente");
        System.out.println("56. Afficher tous les messages reçus");
        System.out.println("57. Afficher les messages envoyés");
        System.out.println("58. Marquer un message comme lu");
        System.out.println("-- Statistiques --");
        System.out.println("59. Utilisateur avec le plus d'amis");
        System.out.println("60. Utilisateur avec le plus de publications");
        System.out.println(" 0. Quitter");
    }

    private void executer(int choix) {
        switch (choix) {
            case 0:
                break;
            case 1: {
                String nom = lire("Nom : ");
                String prenom = lire("Prénom : ");
                String pseudo = lire("Pseudo : ");
                String email = lire("Email : ");
                String mdp = lire("Mot de passe : ");
                String bio = lire("Biographie (facultatif) : ");
                Utilisateur u = reseau.ajouterUtilisateur(nom, prenom, pseudo, email, mdp, bio);
                System.out.println("Inscrit : " + u);
                break;
            }
            case 2: {
                String pseudo = lire("Pseudo de l'utilisateur à modifier : ");
                System.out.println("(Appuyez sur Entrée pour laisser un champ inchangé)");
                String nom = lire("Nouveau nom : ");
                String prenom = lire("Nouveau prénom : ");
                String nouveauPseudo = lire("Nouveau pseudo : ");
                String email = lire("Nouvel email : ");
                String mdp = lire("Nouveau mot de passe : ");
                String bio = lire("Nouvelle biographie : ");
                Utilisateur u = reseau.modifierProfil(pseudo, nom, prenom, nouveauPseudo, email, mdp, bio);
                System.out.println("Profil mis à jour : " + u);
                break;
            }
            case 3:
                reseau.supprimerUtilisateur(lire("Pseudo de l'utilisateur à supprimer : "));
                System.out.println("Utilisateur supprimé.");
                break;
            case 4: {
                Utilisateur u = reseau.trouverUtilisateurParId(lireEntier("Identifiant : "));
                System.out.println(u == null ? "Utilisateur introuvable." : u.toString());
                break;
            }
            case 5: {
                Utilisateur u = reseau.trouverUtilisateur(lire("Pseudo recherché : "));
                System.out.println(u == null ? "Utilisateur introuvable." : u.toString());
                break;
            }
            case 6:
                System.out.print(reseau.utilisateursInfixe());
                break;
            case 7:
                System.out.print(reseau.utilisateursPrefixe());
                break;
            case 8:
                System.out.print(reseau.utilisateursPostfixe());
                break;
            case 9:
                System.out.println("Nombre d'utilisateurs : " + reseau.nombreUtilisateurs());
                break;
            case 10:
                reseau.ajouterAmi(lire("Pseudo du premier utilisateur : "), lire("Pseudo du second utilisateur : "));
                System.out.println("Amitié ajoutée.");
                break;
            case 11:
                reseau.supprimerAmi(lire("Pseudo du premier utilisateur : "), lire("Pseudo du second utilisateur : "));
                System.out.println("Amitié supprimée.");
                break;
            case 12:
                afficherLignes(reseau.amis(lire("Pseudo : ")), "Aucun ami.");
                break;
            case 13: {
                String a = lire("Pseudo du premier utilisateur : ");
                String b = lire("Pseudo du second utilisateur : ");
                System.out.println(reseau.sontAmis(a, b) ? "Ils sont amis." : "Ils ne sont pas amis.");
                break;
            }
            case 14: {
                String pseudo = lire("Pseudo : ");
                System.out.println(pseudo.trim() + " a " + reseau.nombreAmis(pseudo) + " ami(s).");
                break;
            }
            case 15:
                afficherLignes(reseau.amisCommuns(lire("Pseudo du premier utilisateur : "),
                    lire("Pseudo du second utilisateur : ")), "Aucun ami commun.");
                break;
            case 16:
                afficherLignes(reseau.suggestionsAmis(lire("Pseudo : ")), "Aucune suggestion.");
                break;
            case 17:
                afficherSuite(reseau.parcoursLargeur(lire("Pseudo de départ : ")), " -> ", "Aucun résultat.");
                break;
            case 18:
                afficherSuite(reseau.parcoursProfondeur(lire("Pseudo de départ : ")), " -> ", "Aucun résultat.");
                break;
            case 19:
                afficherSuite(reseau.chemin(lire("Pseudo de départ : "), lire("Pseudo d'arrivée : ")),
                    " -> ", "Aucun chemin.");
                break;
            case 20: {
                Publication p = reseau.publier(lire("Pseudo de l'auteur : "), lire("Contenu : "));
                System.out.println("Publié : " + p);
                break;
            }
            case 21: {
                String pseudo = lire("Pseudo de l'auteur : ");
                int id = lireEntier("Numéro de la publication : ");
                Publication p = reseau.modifierPublication(pseudo, id, lire("Nouveau contenu : "));
                System.out.println("Modifiée : " + p);
                break;
            }
            case 22: {
                String pseudo = lire("Pseudo de l'auteur : ");
                int id = lireEntier("Numéro de la publication : ");
                reseau.supprimerPublication(pseudo, id);
                System.out.println("Publication supprimée.");
                break;
            }
            case 23: {
                Publication p = reseau.rechercherPublication(lireEntier("Numéro de la publication : "));
                System.out.println(p == null ? "Publication introuvable." : p.toString());
                break;
            }
            case 24:
                System.out.println(reseau.publicationsDe(lire("Pseudo : ")));
                break;
            case 25: {
                String pseudo = lire("Pseudo : ");
                System.out.println(pseudo.trim() + " a " + reseau.nombrePublications(pseudo) + " publication(s).");
                break;
            }
            case 26:
                System.out.print(reseau.publicationsRecentes(lireEntier("Combien de publications ? ")));
                break;
            case 27: {
                Publication p = reseau.aimerPublication(lireEntier("Numéro de la publication : "));
                System.out.println("« J'aime » ajouté : " + p.getNombreJaime() + " au total.");
                break;
            }
            case 28: {
                Publication p = reseau.retirerJaime(lireEntier("Numéro de la publication : "));
                System.out.println("« J'aime » retiré : " + p.getNombreJaime() + " au total.");
                break;
            }
            case 29:
                System.out.println(reseau.publicationPlusAimeeTexte());
                break;
            case 30:
                System.out.print(reseau.filActualite(lire("Pseudo : ")));
                break;
            case 31:
                System.out.print(reseau.filActualiteInverse(lire("Pseudo : ")));
                break;
            case 32:
                System.out.println(reseau.filCourante(lire("Pseudo : ")));
                break;
            case 33:
                System.out.println(reseau.filSuivante(lire("Pseudo : ")));
                break;
            case 34:
                System.out.println(reseau.filPrecedente(lire("Pseudo : ")));
                break;
            case 35: {
                String pseudo = lire("Pseudo : ");
                System.out.println(reseau.rechercherDansFil(pseudo, lireEntier("Numéro de la publication : ")));
                break;
            }
            case 36: {
                String pseudo = lire("Pseudo : ");
                reseau.supprimerDuFil(pseudo, lireEntier("Numéro de la publication : "));
                System.out.println("Publication retirée du fil.");
                break;
            }
            case 37:
                reseau.actualiserFil(lire("Pseudo : "));
                System.out.println("Fil actualisé.");
                break;
            case 38: {
                String visiteur = lire("Votre pseudo : ");
                System.out.println(reseau.consulterProfil(visiteur, lire("Pseudo du profil à consulter : ")));
                break;
            }
            case 39:
                System.out.println(reseau.profilActuel(lire("Votre pseudo : ")));
                break;
            case 40:
                System.out.println(reseau.revenirProfilPrecedent(lire("Votre pseudo : ")));
                break;
            case 41:
                System.out.print(reseau.historique(lire("Votre pseudo : ")));
                break;
            case 42: {
                String pseudo = lire("Votre pseudo : ");
                int n = reseau.supprimerDernieresConsultations(pseudo, lireEntier("Combien de consultations ? "));
                System.out.println(n + " consultation(s) supprimée(s).");
                break;
            }
            case 43: {
                Story s = reseau.publierStory(lire("Pseudo de l'auteur : "), lire("Texte de la story : "));
                System.out.println("Story publiée : " + s);
                break;
            }
            case 44:
                System.out.print(reseau.storiesDe(lire("Pseudo : ")));
                break;
            case 45:
                System.out.print(reseau.storiesDepuisCourante(lire("Pseudo : ")));
                break;
            case 46:
                System.out.println(reseau.storyCourante(lire("Pseudo : ")));
                break;
            case 47:
                System.out.println(reseau.storySuivante(lire("Pseudo : ")));
                break;
            case 48:
                System.out.println(reseau.storyPrecedente(lire("Pseudo : ")));
                break;
            case 49: {
                String pseudo = lire("Pseudo : ");
                System.out.println(reseau.rechercherStory(pseudo, lire("Mot-clé : ")));
                break;
            }
            case 50: {
                String pseudo = lire("Pseudo de l'auteur : ");
                reseau.supprimerStory(pseudo, lireEntier("Numéro de la story : "));
                System.out.println("Story supprimée.");
                break;
            }
            case 51:
                System.out.println(reseau.supprimerStoriesExpirees() + " story(s) expirée(s) supprimée(s).");
                break;
            case 52: {
                String exp = lire("Pseudo de l'expéditeur : ");
                String dest = lire("Pseudo du destinataire : ");
                Message m = reseau.envoyerMessage(exp, dest, lire("Message : "));
                System.out.println("Message #" + m.getId() + " envoyé.");
                break;
            }
            case 53:
                System.out.println(reseau.premierMessage(lire("Votre pseudo : ")));
                break;
            case 54:
                System.out.println("Traité : " + reseau.traiterMessage(lire("Votre pseudo : ")));
                break;
            case 55:
                System.out.print(reseau.messagesEnAttente(lire("Votre pseudo : ")));
                break;
            case 56:
                System.out.print(reseau.messagesRecus(lire("Votre pseudo : ")));
                break;
            case 57:
                System.out.print(reseau.messagesEnvoyes(lire("Votre pseudo : ")));
                break;
            case 58: {
                String pseudo = lire("Votre pseudo : ");
                reseau.marquerMessageLu(pseudo, lireEntier("Numéro du message : "));
                System.out.println("Message marqué comme lu.");
                break;
            }
            case 59: {
                Utilisateur u = reseau.plusDAmis();
                if (u == null) {
                    System.out.println("Aucun utilisateur.");
                } else {
                    System.out.println(u.getPseudo() + " : " + reseau.nombreAmis(u.getPseudo()) + " ami(s).");
                }
                break;
            }
            case 60: {
                Utilisateur actif = reseau.plusDePublications();
                if (actif == null) {
                    System.out.println("Aucun utilisateur.");
                } else {
                    System.out.println(actif.getPseudo() + " : " + actif.nombrePublications() + " publication(s).");
                }
                break;
            }
            default:
                System.out.println("Choix invalide.");
        }
    }

    // Une ligne par utilisateur.
    private void afficherLignes(ListeSimple<Utilisateur> liste, String messageVide) {
        if (liste == null || liste.estVide()) {
            System.out.println(messageVide);
            return;
        }
        ListeSimple<Utilisateur>.Iterateur it = liste.iterateur();
        while (it.aSuivant()) {
            System.out.println(it.suivant());
        }
    }

    // Pseudos sur une seule ligne, séparés par « separateur » (parcours, chemin).
    private void afficherSuite(ListeSimple<Utilisateur> liste, String separateur, String messageVide) {
        if (liste == null || liste.estVide()) {
            System.out.println(messageVide);
            return;
        }
        StringBuilder sb = new StringBuilder();
        ListeSimple<Utilisateur>.Iterateur it = liste.iterateur();
        while (it.aSuivant()) {
            sb.append(it.suivant().getPseudo());
            if (it.aSuivant()) {
                sb.append(separateur);
            }
        }
        System.out.println(sb);
    }

    private String lire(String message) {
        System.out.print(message);
        return clavier.nextLine();
    }

    private int lireEntier(String message) {
        try {
            return Integer.parseInt(lire(message).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Veuillez saisir un nombre.");
        }
    }
}