package UI;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;
import modele.Utilisateur;
import service.ReseauSocial;

// Page d'accueil : inscription ou connexion avant d'entrer dans l'interface.
public class FenetreConnexion extends JFrame {

    private final ReseauSocial reseau;
    private final JTabbedPane onglets = new JTabbedPane();
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

    private final JTextField pseudoConnexion = new JTextField(20);
    private final JPasswordField mdpConnexion = new JPasswordField();

    public FenetreConnexion(ReseauSocial reseau) {
        super("Réseau social - Bienvenue");
        this.reseau = reseau;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        onglets.addTab("Connexion", pageConnexion());
        onglets.addTab("Inscription", pageInscription());
        message.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        add(onglets, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        pack();
        setSize(Math.max(getWidth(), 460), getHeight());
        setLocationRelativeTo(null);
    }

    private JPanel pageConnexion() {
        JPanel saisie = grille();
        ajouter(saisie, "Pseudo", pseudoConnexion);
        ajouter(saisie, "Mot de passe", mdpConnexion);
        JButton bouton = new JButton("Se connecter");
        bouton.addActionListener(e -> connecter());
        mdpConnexion.addActionListener(e -> connecter());   // touche Entrée
        return page(saisie, bouton);
    }

    private JPanel pageInscription() {
        JTextField nom = new JTextField(20);
        JTextField prenom = new JTextField();
        JTextField pseudo = new JTextField();
        JTextField email = new JTextField();
        JPasswordField mdp = new JPasswordField();
        JPasswordField confirmation = new JPasswordField();
        JTextField bio = new JTextField();

        JPanel saisie = grille();
        ajouter(saisie, "Nom", nom);
        ajouter(saisie, "Prénom", prenom);
        ajouter(saisie, "Pseudo", pseudo);
        ajouter(saisie, "Email", email);
        ajouter(saisie, "Mot de passe", mdp);
        ajouter(saisie, "Confirmer le mot de passe", confirmation);
        ajouter(saisie, "Biographie (facultatif)", bio);

        JButton bouton = new JButton("S'inscrire");
        bouton.addActionListener(e -> {
            String motDePasse = new String(mdp.getPassword());
            if (!motDePasse.equals(new String(confirmation.getPassword()))) {
                message.setText("Les deux mots de passe sont différents.");
                return;
            }
            try {
                Utilisateur u = reseau.ajouterUtilisateur(nom.getText(), prenom.getText(), pseudo.getText(),
                    email.getText(), motDePasse, bio.getText());
                for (JTextField c : new JTextField[] {nom, prenom, pseudo, email, mdp, confirmation, bio}) {
                    c.setText("");
                }
                pseudoConnexion.setText(u.getPseudo());
                onglets.setSelectedIndex(0);
                mdpConnexion.requestFocusInWindow();
                message.setText("Compte créé. Saisissez votre mot de passe.");
            } catch (IllegalArgumentException ex) {
                message.setText(ex.getMessage());
            }
        });
        return page(saisie, bouton);
    }

    private void connecter() {
        try {
            Utilisateur u = reseau.authentifier(pseudoConnexion.getText(), new String(mdpConnexion.getPassword()));
            dispose();
            new FenetreAccueil(reseau, u).setVisible(true);
        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage());
        }
    }

    private JPanel grille() {
        return new JPanel(new GridLayout(0, 2, 5, 8));
    }

    private void ajouter(JPanel saisie, String libelle, JTextField champ) {
        saisie.add(new JLabel(libelle));
        saisie.add(champ);
    }

    private JPanel page(JPanel saisie, JButton bouton) {
        JPanel page = new JPanel(new BorderLayout(5, 15));
        page.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        JPanel haut = new JPanel(new BorderLayout(5, 15));
        haut.add(saisie, BorderLayout.NORTH);
        haut.add(bouton, BorderLayout.SOUTH);
        page.add(haut, BorderLayout.NORTH);
        return page;
    }
}