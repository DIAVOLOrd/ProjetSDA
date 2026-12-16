package UI;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import modele.Publication;
import modele.Utilisateur;
import service.ReseauSocial;
import structures.ListeDouble;
import structures.ListeSimple;

// Interface « réseau social » : menu à gauche, cartes au centre. Toute la logique reste dans ReseauSocial.
public class FenetreAccueil extends JFrame {

    private static final Color FOND = new Color(240, 242, 245);
    private static final Color ACCENT = new Color(57, 73, 171);
    private static final Font GRAS = new Font(Font.SANS_SERIF, Font.BOLD, 14);

    private final ReseauSocial reseau;
    private final Utilisateur moi;
    private final JPanel contenu = new JPanel();
    private Runnable page = this::accueil;

    public FenetreAccueil(ReseauSocial reseau, Utilisateur moi) {
        super("Réseau social");
        this.reseau = reseau;
        this.moi = moi;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 30));
        entree(menu, "Accueil", () -> aller(this::accueil));
        entree(menu, "Amis", () -> aller(this::amis));
        entree(menu, "Messages", () -> aller(this::messages));
        entree(menu, "Mon profil", () -> aller(() -> profil(moi)));
        menu.add(Box.createVerticalGlue());
        entree(menu, "Mode technique", () -> {
            dispose();
            new FenetreReseau(reseau, moi).setVisible(true);
        });
        entree(menu, "Se déconnecter", () -> {
            dispose();
            new FenetreConnexion(reseau).setVisible(true);
        });

        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setBackground(FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JPanel haut = new JPanel(new BorderLayout());   // garde les cartes collées en haut
        haut.setBackground(FOND);
        haut.add(contenu, BorderLayout.NORTH);
        JScrollPane defilement = new JScrollPane(haut);
        defilement.setBorder(null);
        defilement.getVerticalScrollBar().setUnitIncrement(16);

        add(menu, BorderLayout.WEST);
        add(defilement, BorderLayout.CENTER);
        setSize(780, 680);
        setLocationRelativeTo(null);
        rafraichir();
    }

    // ===================== Pages =====================

    private void accueil() {
        JPanel stories = carte(new FlowLayout(FlowLayout.LEFT, 10, 0));
        stories.add(lien("+ Votre story", () -> {
            String t = JOptionPane.showInputDialog(this, "Votre story (visible 24 h) :");
            if (t != null) {
                reseau.publierStory(moi.getPseudo(), t);
            }
        }));
        bulle(stories, moi);
        ListeSimple<Utilisateur>.Iterateur ia = reseau.amis(moi.getPseudo()).iterateur();
        while (ia.aSuivant()) {
            bulle(stories, ia.suivant());
        }

        JPanel composer = carte(new BorderLayout(10, 0));
        JTextField texte = new JTextField();
        texte.setToolTipText("Quoi de neuf ?");
        composer.add(new JLabel("Quoi de neuf ?"), BorderLayout.WEST);
        composer.add(texte, BorderLayout.CENTER);
        composer.add(lien("Publier", () -> reseau.publier(moi.getPseudo(), texte.getText())), BorderLayout.EAST);

        reseau.filActualite(moi.getPseudo());            // construit le fil si nécessaire
        ListeDouble<Publication>.Iterateur it = moi.getFil().iterateur();
        if (!it.aSuivant()) {
            carte(new BorderLayout()).add(new JLabel("Ajoutez des amis pour voir leurs publications."));
        }
        while (it.aSuivant()) {
            publication(it.suivant());
        }
    }

    private void amis() {
        JPanel recherche = carte(new BorderLayout(10, 0));
        JTextField pseudo = new JTextField();
        recherche.add(new JLabel("Rechercher un pseudo"), BorderLayout.WEST);
        recherche.add(pseudo, BorderLayout.CENTER);
        recherche.add(lien("Voir le profil", () -> {
            reseau.consulterProfil(moi.getPseudo(), pseudo.getText());
            Utilisateur u = reseau.trouverUtilisateur(pseudo.getText());
            page = () -> profil(u);
        }), BorderLayout.EAST);

        personnes("Vos amis", reseau.amis(moi.getPseudo()));
        personnes("Suggestions", reseau.suggestionsAmis(moi.getPseudo()));
    }

    private void profil(Utilisateur u) {
        JPanel entete = carte(new BorderLayout(15, 0));
        entete.add(new JLabel(avatar(u, 64)), BorderLayout.WEST);
        entete.add(new JLabel(html("<b>" + propre(u.getPrenom() + " " + u.getNom()) + "</b><br>@"
            + propre(u.getPseudo()) + "<br>" + propre(u.getBiographie()) + "<br>"
            + reseau.nombreAmis(u.getPseudo()) + " ami(s), " + u.nombrePublications() + " publication(s)")));
        if (!u.equals(moi)) {
            entete.add(relation(u), BorderLayout.EAST);
        }
        ListeSimple<Publication>.Iterateur it = u.getPublications().iterateur();
        while (it.aSuivant()) {
            publication(it.suivant());
        }
    }

    private void messages() {
        String p = moi.getPseudo();
        JPanel envoi = carte(new GridLayout(0, 1, 0, 6));
        JTextField a = new JTextField();
        JTextField texte = new JTextField();
        envoi.add(new JLabel("À (pseudo)"));
        envoi.add(a);
        envoi.add(new JLabel("Message"));
        envoi.add(texte);
        envoi.add(lien("Envoyer", () -> reseau.envoyerMessage(p, a.getText(), texte.getText())));

        JPanel recus = carte(new BorderLayout(0, 8));
        recus.add(new JLabel(html(propre(reseau.messagesRecus(p)).replace("\n", "<br>"))));
        recus.add(lien("Traiter le message suivant", () -> reseau.traiterMessage(p)), BorderLayout.SOUTH);
    }

    // ===================== Éléments =====================

    private void publication(Publication pub) {
        Utilisateur auteur = reseau.trouverUtilisateurParId(pub.getIdAuteur());
        JPanel c = carte(new BorderLayout(0, 8));
        JLabel titre = new JLabel("@" + auteur.getPseudo(), avatar(auteur, 34), SwingConstants.LEFT);
        titre.setFont(GRAS);
        c.add(titre, BorderLayout.NORTH);
        c.add(new JLabel(html(propre(pub.getContenu()))));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.add(lien("♥ J'aime (" + pub.getNombreJaime() + ")", () -> reseau.aimerPublication(pub.getId())));
        if (auteur.equals(moi)) {
            actions.add(lien("Supprimer", () -> reseau.supprimerPublication(moi.getPseudo(), pub.getId())));
        }
        c.add(actions, BorderLayout.SOUTH);
    }

    private void personnes(String titre, ListeSimple<Utilisateur> liste) {
        JPanel c = carte(new GridLayout(0, 1, 0, 8));
        JLabel t = new JLabel(titre);
        t.setFont(GRAS);
        c.add(t);
        ListeSimple<Utilisateur>.Iterateur it = liste.iterateur();
        while (it.aSuivant()) {
            Utilisateur u = it.suivant();
            JPanel ligne = new JPanel(new BorderLayout());
            ligne.setOpaque(false);
            ligne.add(new JLabel("@" + u.getPseudo(), avatar(u, 30), SwingConstants.LEFT), BorderLayout.WEST);
            ligne.add(relation(u), BorderLayout.EAST);
            c.add(ligne);
        }
    }

    private JButton relation(Utilisateur u) {
        boolean ami = reseau.sontAmis(moi.getPseudo(), u.getPseudo());
        return lien(ami ? "Retirer" : "Ajouter", () -> {
            if (ami) {
                reseau.supprimerAmi(moi.getPseudo(), u.getPseudo());
            } else {
                reseau.ajouterAmi(moi.getPseudo(), u.getPseudo());
            }
        });
    }

    // Rond de story : un clic ouvre le lecteur (liste circulaire).
    private void bulle(JPanel parent, Utilisateur u) {
        if (reseau.nombreStories(u.getPseudo()) == 0) {
            return;
        }
        JLabel rond = new JLabel(u.getPseudo(), avatar(u, 48), SwingConstants.CENTER);
        rond.setHorizontalTextPosition(SwingConstants.CENTER);
        rond.setVerticalTextPosition(SwingConstants.BOTTOM);
        rond.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rond.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                lireStories(u.getPseudo());
            }
        });
        parent.add(rond);
    }

    private void lireStories(String pseudo) {
        try {
            String story = reseau.storyCourante(pseudo);
            Object[] choix = {"Précédente", "Suivante", "Fermer"};
            int c;
            while ((c = JOptionPane.showOptionDialog(this, story, "Story de @" + pseudo, JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, choix, choix[1])) == 0 || c == 1) {
                story = (c == 0) ? reseau.storyPrecedente(pseudo) : reseau.storySuivante(pseudo);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ===================== Outils =====================

    private void aller(Runnable nouvellePage) {
        page = nouvellePage;
        rafraichir();
    }

    private void rafraichir() {
        contenu.removeAll();
        page.run();
        contenu.revalidate();
        contenu.repaint();
    }

    private JPanel carte(LayoutManager disposition) {
        JPanel c = new JPanel(disposition);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(218, 221, 225), 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        contenu.add(c);
        contenu.add(Box.createVerticalStrut(12));
        return c;
    }

    // Bouton discret, sans fond ni bordure ; la page se met à jour après l'action.
    private JButton lien(String titre, Runnable action) {
        JButton b = new JButton(titre);
        b.setFont(GRAS);
        b.setForeground(ACCENT);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            try {
                action.run();
                if (isDisplayable()) {
                    rafraichir();
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        return b;
    }

    private void entree(JPanel menu, String titre, Runnable action) {
        JButton b = lien(titre, () -> { });
        b.setForeground(Color.DARK_GRAY);
        b.addActionListener(e -> action.run());
        menu.add(b);
        menu.add(Box.createVerticalStrut(6));
    }

    // Pastille ronde avec l'initiale du pseudo.
    private Icon avatar(Utilisateur u, int d) {
        return new Icon() {
            public int getIconWidth() { return d; }
            public int getIconHeight() { return d; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillOval(x, y, d, d);
                g2.setColor(Color.WHITE);
                g2.setFont(GRAS.deriveFont(d / 2f));
                String s = u.getPseudo().substring(0, 1).toUpperCase();
                FontMetrics m = g2.getFontMetrics();
                g2.drawString(s, x + (d - m.stringWidth(s)) / 2, y + (d - m.getHeight()) / 2 + m.getAscent());
                g2.dispose();
            }
        };
    }

    private String html(String corps) {
        return "<html><body style='width:340px'>" + corps + "</body></html>";
    }

    private String propre(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;");
    }
}