package UI;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;
import modele.Utilisateur;
import service.ReseauSocial;
import structures.ListeSimple;

// Interface graphique : un onglet par module, une zone de résultat commune en bas.
// Aucune logique ici : chaque bouton appelle ReseauSocial, comme le menu console.
public class FenetreReseau extends JFrame {

    private interface Action {
        String executer();
    }

    private final ReseauSocial reseau;
    private final Utilisateur connecte;
    private String pseudoConnecte;
    private final JLabel bandeau = new JLabel();
    // Champs préremplis avec le pseudo de la personne connectée.
    private final ListeSimple<JTextField> champsConnecte = new ListeSimple<>();
    private final JTextArea sortie = new JTextArea(18, 80);
    private final JTabbedPane onglets = new JTabbedPane();

    public FenetreReseau(ReseauSocial reseau, Utilisateur connecte) {
        super("Réseau social");
        this.reseau = reseau;
        this.connecte = connecte;
        this.pseudoConnecte = connecte.getPseudo();
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        ongletUtilisateurs();
        ongletAmis();
        ongletPublications();
        ongletFil();
        ongletStories();
        ongletMessages();
        ongletHistorique();
        ongletStatistiques();

        sortie.setEditable(false);
        sortie.setLineWrap(true);
        sortie.setWrapStyleWord(true);
        sortie.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JButton deconnexion = new JButton("Se déconnecter");
        deconnexion.addActionListener(e -> deconnecter());
        bandeau.setText("Connecté : @" + pseudoConnecte);
        JPanel haut = new JPanel(new BorderLayout());
        haut.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        haut.add(bandeau, BorderLayout.WEST);
        haut.add(deconnexion, BorderLayout.EAST);

        JPanel centre = new JPanel(new BorderLayout());
        centre.add(haut, BorderLayout.NORTH);
        centre.add(onglets, BorderLayout.CENTER);
        add(centre, BorderLayout.NORTH);
        add(new JScrollPane(sortie), BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    // ===================== Onglets =====================

    private void ongletUtilisateurs() {
        JPanel s = grille();
        JTextField pseudo = champ(s, "Pseudo");
        JTextField nouveau = champ(s, "Nouveau pseudo (modification)");
        JTextField nom = champ(s, "Nom");
        JTextField prenom = champ(s, "Prénom");
        JTextField email = champ(s, "Email");
        JPasswordField mdp = new JPasswordField();
        s.add(new JLabel("Mot de passe"));
        s.add(mdp);
        JTextField bio = champ(s, "Biographie");
        JTextField id = champ(s, "Identifiant (recherche)");

        JPanel b = onglet("Utilisateurs", s);
        bouton(b, "Inscrire", () -> "Inscrit : " + reseau.ajouterUtilisateur(nom.getText(), prenom.getText(),
            pseudo.getText(), email.getText(), new String(mdp.getPassword()), bio.getText()));
        bouton(b, "Modifier le profil", () -> "Modifié : " + reseau.modifierProfil(pseudo.getText(),
            nom.getText(), prenom.getText(), nouveau.getText(), email.getText(),
            new String(mdp.getPassword()), bio.getText()));
        bouton(b, "Supprimer", () -> {
            reseau.supprimerUtilisateur(pseudo.getText());
            return "Utilisateur supprimé.";
        });
        bouton(b, "Rechercher par pseudo", () -> profil(reseau.trouverUtilisateur(pseudo.getText())));
        bouton(b, "Rechercher par identifiant", () -> profil(reseau.trouverUtilisateurParId(nombre(id))));
        bouton(b, "Afficher (infixe)", () -> reseau.utilisateursInfixe());
        bouton(b, "Afficher (préfixe)", () -> reseau.utilisateursPrefixe());
        bouton(b, "Afficher (postfixe)", () -> reseau.utilisateursPostfixe());
        bouton(b, "Nombre d'utilisateurs", () -> "Nombre d'utilisateurs : " + reseau.nombreUtilisateurs());
    }

    private void ongletAmis() {
        JPanel s = grille();
        JTextField a = champ(s, "Pseudo");
        JTextField c = champ(s, "Deuxième pseudo");

        JPanel b = onglet("Amis", s);
        bouton(b, "Ajouter l'amitié", () -> {
            reseau.ajouterAmi(a.getText(), c.getText());
            return "Amitié ajoutée.";
        });
        bouton(b, "Supprimer l'amitié", () -> {
            reseau.supprimerAmi(a.getText(), c.getText());
            return "Amitié supprimée.";
        });
        bouton(b, "Liste des amis", () -> liste(reseau.amis(a.getText()), "Aucun ami.", "\n"));
        bouton(b, "Sont-ils amis ?", () -> reseau.sontAmis(a.getText(), c.getText()) ? "Oui." : "Non.");
        bouton(b, "Nombre d'amis", () -> "Nombre d'amis : " + reseau.nombreAmis(a.getText()));
        bouton(b, "Amis communs", () ->
            liste(reseau.amisCommuns(a.getText(), c.getText()), "Aucun ami commun.", "\n"));
        bouton(b, "Suggestions", () -> liste(reseau.suggestionsAmis(a.getText()), "Aucune suggestion.", "\n"));
        bouton(b, "Parcours en largeur", () -> liste(reseau.parcoursLargeur(a.getText()), "Vide.", " -> "));
        bouton(b, "Parcours en profondeur", () -> liste(reseau.parcoursProfondeur(a.getText()), "Vide.", " -> "));
        bouton(b, "Plus court chemin", () -> liste(reseau.chemin(a.getText(), c.getText()), "Aucun chemin.", " -> "));
    }

    private void ongletPublications() {
        JPanel s = grille();
        JTextField pseudo = champ(s, "Pseudo");
        JTextField contenu = champ(s, "Contenu");
        JTextField id = champ(s, "N° de publication");
        JTextField n = champ(s, "Combien (récentes)");

        JPanel b = onglet("Publications", s);
        bouton(b, "Publier", () -> "Publié : " + reseau.publier(pseudo.getText(), contenu.getText()));
        bouton(b, "Modifier", () ->
            "Modifié : " + reseau.modifierPublication(pseudo.getText(), nombre(id), contenu.getText()));
        bouton(b, "Supprimer", () -> {
            reseau.supprimerPublication(pseudo.getText(), nombre(id));
            return "Publication supprimée.";
        });
        bouton(b, "Rechercher par numéro", () -> {
            Object p = reseau.rechercherPublication(nombre(id));
            return p == null ? "Publication introuvable." : p.toString();
        });
        bouton(b, "Publications du pseudo", () -> reseau.publicationsDe(pseudo.getText()));
        bouton(b, "Compter", () -> "Publications : " + reseau.nombrePublications(pseudo.getText()));
        bouton(b, "Les plus récentes", () -> reseau.publicationsRecentes(nombre(n)));
        bouton(b, "J'aime", () -> reseau.aimerPublication(nombre(id)).toString());
        bouton(b, "Retirer un J'aime", () -> reseau.retirerJaime(nombre(id)).toString());
    }

    private void ongletFil() {
        JPanel s = grille();
        JTextField pseudo = champ(s, "Pseudo");
        JTextField id = champ(s, "N° de publication");

        JPanel b = onglet("Fil", s);
        bouton(b, "Fil (parcours avant)", () -> reseau.filActualite(pseudo.getText()));
        bouton(b, "Fil (parcours arrière)", () -> reseau.filActualiteInverse(pseudo.getText()));
        bouton(b, "Courante", () -> reseau.filCourante(pseudo.getText()));
        bouton(b, "Précédente", () -> reseau.filPrecedente(pseudo.getText()));
        bouton(b, "Suivante", () -> reseau.filSuivante(pseudo.getText()));
        bouton(b, "Rechercher dans le fil", () -> reseau.rechercherDansFil(pseudo.getText(), nombre(id)));
        bouton(b, "Retirer du fil", () -> {
            reseau.supprimerDuFil(pseudo.getText(), nombre(id));
            return "Publication retirée du fil.";
        });
        bouton(b, "Actualiser le fil", () -> {
            reseau.actualiserFil(pseudo.getText());
            return reseau.filActualite(pseudo.getText());
        });
    }

    private void ongletStories() {
        JPanel s = grille();
        JTextField pseudo = champ(s, "Pseudo");
        JTextField texte = champ(s, "Texte ou mot-clé");
        JTextField id = champ(s, "N° de story");

        JPanel b = onglet("Stories", s);
        bouton(b, "Publier la story", () -> "Publiée : " + reseau.publierStory(pseudo.getText(), texte.getText()));
        bouton(b, "Afficher les stories", () -> reseau.storiesDe(pseudo.getText()));
        bouton(b, "Tour depuis la courante", () -> reseau.storiesDepuisCourante(pseudo.getText()));
        bouton(b, "Courante", () -> reseau.storyCourante(pseudo.getText()));
        bouton(b, "Précédente", () -> reseau.storyPrecedente(pseudo.getText()));
        bouton(b, "Suivante", () -> reseau.storySuivante(pseudo.getText()));
        bouton(b, "Rechercher par mot-clé", () -> reseau.rechercherStory(pseudo.getText(), texte.getText()));
        bouton(b, "Supprimer la story", () -> {
            reseau.supprimerStory(pseudo.getText(), nombre(id));
            return "Story supprimée.";
        });
        bouton(b, "Supprimer les expirées", () -> "Stories expirées supprimées : " + reseau.supprimerStoriesExpirees());
    }

    private void ongletMessages() {
        JPanel s = grille();
        JTextField pseudo = champ(s, "Pseudo (expéditeur ou boîte)");
        JTextField destinataire = champ(s, "Destinataire");
        JTextField contenu = champ(s, "Message");
        JTextField id = champ(s, "N° de message");

        JPanel b = onglet("Messages", s);
        bouton(b, "Envoyer", () -> "Envoyé : "
            + reseau.envoyerMessage(pseudo.getText(), destinataire.getText(), contenu.getText()));
        bouton(b, "Premier en attente", () -> reseau.premierMessage(pseudo.getText()));
        bouton(b, "Traiter le suivant", () -> reseau.traiterMessage(pseudo.getText()));
        bouton(b, "En attente", () -> reseau.messagesEnAttente(pseudo.getText()));
        bouton(b, "Tous les reçus", () -> reseau.messagesRecus(pseudo.getText()));
        bouton(b, "Envoyés", () -> reseau.messagesEnvoyes(pseudo.getText()));
        bouton(b, "Marquer comme lu", () -> {
            reseau.marquerMessageLu(pseudo.getText(), nombre(id));
            return "Message marqué comme lu.";
        });
    }

    private void ongletHistorique() {
        JPanel s = grille();
        JTextField visiteur = champ(s, "Pseudo (visiteur)");
        JTextField cible = champ(s, "Profil à consulter");
        JTextField n = champ(s, "Combien à supprimer");

        JPanel b = onglet("Historique", s);
        bouton(b, "Consulter le profil", () -> reseau.consulterProfil(visiteur.getText(), cible.getText()));
        bouton(b, "Profil affiché", () -> reseau.profilActuel(visiteur.getText()));
        bouton(b, "Revenir au précédent", () -> reseau.revenirProfilPrecedent(visiteur.getText()));
        bouton(b, "Afficher l'historique", () -> reseau.historique(visiteur.getText()));
        bouton(b, "Supprimer les dernières", () -> "Consultations supprimées : "
            + reseau.supprimerDernieresConsultations(visiteur.getText(), nombre(n)));
    }

    private void ongletStatistiques() {
        JPanel b = onglet("Statistiques", grille());
        bouton(b, "Le plus d'amis", () -> {
            Utilisateur u = reseau.plusDAmis();
            return u == null ? "Aucun utilisateur."
                : u.getPseudo() + " : " + reseau.nombreAmis(u.getPseudo()) + " ami(s).";
        });
        bouton(b, "Le plus de publications", () -> {
            Utilisateur u = reseau.plusDePublications();
            return u == null ? "Aucun utilisateur."
                : u.getPseudo() + " : " + u.nombrePublications() + " publication(s).";
        });
        bouton(b, "Publication la plus aimée", () -> reseau.publicationPlusAimeeTexte());
    }

    // ===================== Outils =====================

    private JPanel grille() {
        return new JPanel(new GridLayout(0, 2, 5, 5));
    }

    private JTextField champ(JPanel saisie, String libelle) {
        JTextField champ = new JTextField();
        saisie.add(new JLabel(libelle));
        saisie.add(champ);
        if (libelle.startsWith("Pseudo")) {
            champ.setText(pseudoConnecte);
            champsConnecte.ajouterEnQueue(champ);
        }
        return champ;
    }

    // Crée l'onglet (champs en haut, boutons dessous) et retourne le panneau des boutons.
    private JPanel onglet(String titre, JPanel saisie) {
        JPanel page = new JPanel(new BorderLayout(5, 10));
        page.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel boutons = new JPanel(new GridLayout(0, 3, 5, 5));
        page.add(saisie, BorderLayout.NORTH);
        page.add(boutons, BorderLayout.CENTER);
        onglets.addTab(titre, page);
        return boutons;
    }

    // Toutes les erreurs du service s'affichent dans la zone de résultat.
    private void bouton(JPanel panneau, String titre, Action action) {
        JButton b = new JButton(titre);
        b.addActionListener(e -> {
            try {
                sortie.setText(action.executer());
            } catch (IllegalArgumentException | IllegalStateException ex) {
                sortie.setText("Erreur : " + ex.getMessage());
            }
            sortie.setCaretPosition(0);
            suivreCompte();
        });
        panneau.add(b);
    }

    // Après chaque action : le compte connecté a pu être supprimé ou changer de pseudo.
    private void suivreCompte() {
        if (reseau.trouverUtilisateurParId(connecte.getId()) == null) {
            JOptionPane.showMessageDialog(this, "Votre compte a été supprimé.");
            deconnecter();
        } else if (!connecte.getPseudo().equals(pseudoConnecte)) {
            ListeSimple<JTextField>.Iterateur it = champsConnecte.iterateur();
            while (it.aSuivant()) {
                JTextField c = it.suivant();
                if (c.getText().equals(pseudoConnecte)) {
                    c.setText(connecte.getPseudo());
                }
            }
            pseudoConnecte = connecte.getPseudo();
            bandeau.setText("Connecté : @" + pseudoConnecte);
        }
    }

    // Le même réseau est transmis à la page de connexion : les données sont conservées.
    private void deconnecter() {
        dispose();
        new FenetreConnexion(reseau).setVisible(true);
    }

    private int nombre(JTextField champ) {
        try {
            return Integer.parseInt(champ.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Saisissez un nombre entier.");
        }
    }

    private String profil(Utilisateur u) {
        return u == null ? "Utilisateur introuvable." : u + "\nBiographie : " + u.getBiographie();
    }

    private String liste(ListeSimple<Utilisateur> l, String messageVide, String separateur) {
        if (l == null || l.estVide()) {
            return messageVide;
        }
        StringBuilder sb = new StringBuilder();
        ListeSimple<Utilisateur>.Iterateur it = l.iterateur();
        while (it.aSuivant()) {
            sb.append('@').append(it.suivant().getPseudo());
            if (it.aSuivant()) {
                sb.append(separateur);
            }
        }
        return sb.toString();
    }
}