package service;

import java.time.LocalDateTime;
import modele.Message;
import modele.Publication;
import modele.Story;
import modele.Utilisateur;
import structures.ArbreBinaire;
import structures.File;
import structures.Graphe;
import structures.ListeCirculaire;
import structures.ListeDouble;
import structures.ListeSimple;
import structures.Pile;

public class ReseauSocial {

    private static final int INFIXE = 0;
    private static final int PREFIXE = 1;
    private static final int POSTFIXE = 2;

    private ArbreBinaire<Utilisateur> utilisateurs = new ArbreBinaire<>();

    // Relations d'amitié : un sommet par utilisateur, une arête par amitié (graphe non orienté).
    private Graphe<Utilisateur> amities = new Graphe<>();

    private int prochainIdUtilisateur = 1;
    private int prochainIdPublication = 1;
    private int prochainIdStory = 1;
    private int prochainIdMessage = 1;

    // Heure utilisée par le réseau. null = horloge réelle. Une heure fixée permet de tester
    // et de démontrer l'expiration des stories sans attendre 24 h.
    private LocalDateTime heureFixee;

    // ===================== Utilisateurs (arbre binaire de recherche) =====================

    public Utilisateur ajouterUtilisateur(String nom, String prenom, String pseudo,
                                          String email, String motDePasse, String biographie) {
        verifierObligatoire(nom, "nom");
        verifierObligatoire(prenom, "prénom");
        verifierObligatoire(pseudo, "pseudo");
        verifierObligatoire(email, "email");
        verifierObligatoire(motDePasse, "mot de passe");
        if (!email.contains("@")) {
            throw new IllegalArgumentException("L'adresse email doit contenir « @ ».");
        }
        pseudo = pseudo.trim();
        if (trouverUtilisateur(pseudo) != null) {
            throw new IllegalArgumentException("Le pseudo \"" + pseudo + "\" est déjà utilisé.");
        }
        String bio = (biographie == null) ? "" : biographie.trim();
        Utilisateur u = new Utilisateur(prochainIdUtilisateur++, nom.trim(), prenom.trim(),
            pseudo, email.trim(), motDePasse, bio);
        utilisateurs.inserer(u);
        amities.ajouterSommet(u);
        return u;
    }

    // Connexion : même message pour un pseudo inconnu ou un mauvais mot de passe.
    public Utilisateur authentifier(String pseudo, String motDePasse) {
        Utilisateur u = trouverUtilisateur(pseudo);
        if (u == null || !u.getMotDePasse().equals(motDePasse)) {
            throw new IllegalArgumentException("Pseudo ou mot de passe incorrect.");
        }
        return u;
    }

    // Un paramètre null ou vide signifie « inchangé ».
    public Utilisateur modifierProfil(String pseudo, String nouveauNom, String nouveauPrenom,
                                      String nouveauPseudo, String nouvelEmail,
                                      String nouveauMotDePasse, String nouvelleBiographie) {
        Utilisateur u = obtenir(pseudo);
        if (renseigne(nouveauPseudo)) {
            Utilisateur autre = trouverUtilisateur(nouveauPseudo);
            if (autre != null && !autre.equals(u)) {
                throw new IllegalArgumentException("Le pseudo \"" + nouveauPseudo.trim() + "\" est déjà utilisé.");
            }
        }
        if (renseigne(nouvelEmail) && !nouvelEmail.contains("@")) {
            throw new IllegalArgumentException("L'adresse email doit contenir « @ ».");
        }
        if (renseigne(nouveauNom)) {
            u.setNom(nouveauNom.trim());
        }
        if (renseigne(nouveauPrenom)) {
            u.setPrenom(nouveauPrenom.trim());
        }
        if (renseigne(nouveauPseudo)) {
            u.setPseudo(nouveauPseudo.trim());
        }
        if (renseigne(nouvelEmail)) {
            u.setEmail(nouvelEmail.trim());
        }
        if (renseigne(nouveauMotDePasse)) {
            u.setMotDePasse(nouveauMotDePasse);
        }
        if (renseigne(nouvelleBiographie)) {
            u.setBiographie(nouvelleBiographie.trim());
        }
        return u;
    }

    // Retire l'utilisateur de l'arbre ET du graphe (le graphe retire aussi ses amitiés).
    public void supprimerUtilisateur(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        // Ses publications disparaissent : le fil de chacun de ses amis devra être reconstruit.
        ListeSimple<Utilisateur>.Iterateur it = amities.voisins(u).iterateur();
        while (it.aSuivant()) {
            it.suivant().invaliderFil();
        }
        amities.supprimerSommet(u);
        utilisateurs.supprimer(u);
    }

    // Recherche par identifiant : descente dans l'arbre, O(hauteur).
    public Utilisateur trouverUtilisateurParId(int id) {
        return utilisateurs.rechercher(Utilisateur.temoin(id));
    }

    // Recherche par pseudo : l'arbre est trié par id, on doit donc parcourir, O(n).
    public Utilisateur trouverUtilisateur(String pseudo) {
        if (pseudo == null) {
            return null;
        }
        String cherche = pseudo.trim();
        return utilisateurs.trouverPremier(u -> u.getPseudo().equalsIgnoreCase(cherche));
    }

    public int nombreUtilisateurs() {
        return utilisateurs.taille();
    }

    // Liste dans l'ordre croissant des id (parcours infixe).
    public ListeSimple<Utilisateur> listerUtilisateurs() {
        return tous();
    }

    public String utilisateursInfixe() {
        return parcourir(INFIXE);
    }

    public String utilisateursPrefixe() {
        return parcourir(PREFIXE);
    }

    public String utilisateursPostfixe() {
        return parcourir(POSTFIXE);
    }

    private String parcourir(int ordre) {
        if (utilisateurs.estVide()) {
            return "Aucun utilisateur.";
        }
        StringBuilder sb = new StringBuilder();
        ArbreBinaire.Visiteur<Utilisateur> v = u -> sb.append(u).append("\n");
        if (ordre == INFIXE) {
            utilisateurs.parcoursInfixe(v);
        } else if (ordre == PREFIXE) {
            utilisateurs.parcoursPrefixe(v);
        } else {
            utilisateurs.parcoursPostfixe(v);
        }
        return sb.toString();
    }

    // Copie de l'arbre dans une liste, ordre croissant des id.
    // ajouterEnTete inverse l'ordre : on copie donc deux fois pour le rétablir.
    private ListeSimple<Utilisateur> tous() {
        ListeSimple<Utilisateur> decroissant = new ListeSimple<>();
        utilisateurs.parcoursInfixe(u -> decroissant.ajouterEnTete(u));
        ListeSimple<Utilisateur> croissant = new ListeSimple<>();
        ListeSimple<Utilisateur>.Iterateur it = decroissant.iterateur();
        while (it.aSuivant()) {
            croissant.ajouterEnTete(it.suivant());
        }
        return croissant;
    }

    // ===================== Relations d'amitié (graphe non orienté) =====================

    public void ajouterAmi(String pseudoA, String pseudoB) {
        Utilisateur a = obtenir(pseudoA);
        Utilisateur b = obtenir(pseudoB);
        if (a.equals(b)) {
            throw new IllegalArgumentException("Un utilisateur ne peut pas être son propre ami.");
        }
        if (amities.sontAdjacents(a, b)) {
            throw new IllegalArgumentException(a.getPseudo() + " et " + b.getPseudo() + " sont déjà amis.");
        }
        amities.ajouterArete(a, b);
        a.invaliderFil();
        b.invaliderFil();
    }

    public void supprimerAmi(String pseudoA, String pseudoB) {
        Utilisateur a = obtenir(pseudoA);
        Utilisateur b = obtenir(pseudoB);
        if (!amities.supprimerArete(a, b)) {
            throw new IllegalArgumentException(a.getPseudo() + " et " + b.getPseudo() + " ne sont pas amis.");
        }
        a.invaliderFil();
        b.invaliderFil();
    }

    public ListeSimple<Utilisateur> amis(String pseudo) {
        return amities.voisins(obtenir(pseudo));
    }

    public boolean sontAmis(String pseudoA, String pseudoB) {
        return amities.sontAdjacents(obtenir(pseudoA), obtenir(pseudoB));
    }

    public int nombreAmis(String pseudo) {
        return amities.degre(obtenir(pseudo));
    }

    public ListeSimple<Utilisateur> amisCommuns(String pseudoA, String pseudoB) {
        Utilisateur a = obtenir(pseudoA);
        Utilisateur b = obtenir(pseudoB);
        if (a.equals(b)) {
            throw new IllegalArgumentException("Choisissez deux utilisateurs différents.");
        }
        return amities.amisCommuns(a, b);
    }

    public ListeSimple<Utilisateur> suggestionsAmis(String pseudo) {
        return amities.suggestions(obtenir(pseudo));
    }

    public ListeSimple<Utilisateur> parcoursLargeur(String pseudo) {
        return amities.parcoursLargeur(obtenir(pseudo));
    }

    public ListeSimple<Utilisateur> parcoursProfondeur(String pseudo) {
        return amities.parcoursProfondeur(obtenir(pseudo));
    }

    public ListeSimple<Utilisateur> chemin(String pseudoA, String pseudoB) {
        return amities.chemin(obtenir(pseudoA), obtenir(pseudoB));
    }

    // ===================== Publications =====================

    public Publication publier(String pseudo, String contenu) {
        Utilisateur u = obtenir(pseudo);
        verifierContenu(contenu);
        Publication p = new Publication(prochainIdPublication++, contenu.trim(), u.getId());
        u.ajouterPublication(p);
        // C'est la publication la plus récente du réseau : elle va en tête du fil de chaque ami
        // dont le fil est déjà construit (les autres l'inclueront à leur première consultation).
        ListeSimple<Utilisateur>.Iterateur it = amities.voisins(u).iterateur();
        while (it.aSuivant()) {
            Utilisateur ami = it.suivant();
            if (ami.isFilInitialise()) {
                ami.getFil().ajouterEnTete(p);
            }
        }
        return p;
    }

    public Publication modifierPublication(String pseudo, int idPublication, String nouveauContenu) {
        Utilisateur u = obtenir(pseudo);
        Publication p = publicationDe(u, idPublication);
        verifierContenu(nouveauContenu);
        p.setContenu(nouveauContenu.trim());
        return p;
    }

    public void supprimerPublication(String pseudo, int idPublication) {
        Utilisateur u = obtenir(pseudo);
        Publication p = publicationDe(u, idPublication);
        u.supprimerPublication(p);
        ListeSimple<Utilisateur>.Iterateur it = amities.voisins(u).iterateur();
        while (it.aSuivant()) {
            it.suivant().getFil().supprimer(p);
        }
    }

    // Recherche globale par identifiant (null si absente).
    public Publication rechercherPublication(int idPublication) {
        return trouverPublication(idPublication);
    }

    public int nombrePublications(String pseudo) {
        return obtenir(pseudo).nombrePublications();
    }

    public Publication aimerPublication(int idPublication) {
        Publication p = obtenirPublication(idPublication);
        p.aimer();
        return p;
    }

    public Publication retirerJaime(int idPublication) {
        Publication p = obtenirPublication(idPublication);
        if (!p.retirerJaime()) {
            throw new IllegalArgumentException("La publication #" + idPublication + " n'a aucun « J'aime » à retirer.");
        }
        return p;
    }

    // Les n publications les plus récentes du réseau.
    public String publicationsRecentes(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Le nombre de publications doit être positif.");
        }
        ListeSimple<Utilisateur> tous = tous();
        StringBuilder sb = new StringBuilder();
        int borne = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            Publication p = plusRecenteAvant(tous, borne);
            if (p == null) {
                break;
            }
            sb.append(avecAuteur(p)).append("\n");
            borne = p.getId();
        }
        return sb.length() == 0 ? "Aucune publication." : sb.toString();
    }

    // Les identifiants sont attribués dans l'ordre de création : un id plus grand = plus récent.
    // Retourne, parmi les publications des auteurs donnés, celle d'id maximal strictement inférieur
    // à « borne » (null s'il n'y en a plus). Appelée en boucle avec borne = id précédent, elle
    // énumère les publications de la plus récente à la plus ancienne, sans aucune collection Java.
    private Publication plusRecenteAvant(ListeSimple<Utilisateur> auteurs, int borne) {
        Publication meilleure = null;
        ListeSimple<Utilisateur>.Iterateur iu = auteurs.iterateur();
        while (iu.aSuivant()) {
            ListeSimple<Publication>.Iterateur ip = iu.suivant().getPublications().iterateur();
            while (ip.aSuivant()) {
                Publication p = ip.suivant();
                if (p.getId() < borne && (meilleure == null || p.getId() > meilleure.getId())) {
                    meilleure = p;
                }
            }
        }
        return meilleure;
    }

    private String avecAuteur(Publication p) {
        Utilisateur auteur = trouverUtilisateurParId(p.getIdAuteur());
        return "[@" + auteur.getPseudo() + "] " + p;
    }

    public String publicationsDe(String pseudo) {
        return texte(obtenir(pseudo));
    }

    // ===================== Fil d'actualité (liste doublement chaînée) =====================

    // Reconstruit le fil depuis les publications des amis ; le curseur revient sur la plus récente.
    public void actualiserFil(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        u.invaliderFil();
        fil(u);
    }

    // Parcours avant : du plus récent au plus ancien. Le curseur est repéré par « > ».
    public String filActualite(String pseudo) {
        ListeDouble<Publication> fil = fil(obtenir(pseudo));
        if (fil.estVide()) {
            return "Fil d'actualité vide.";
        }
        StringBuilder sb = new StringBuilder();
        ListeDouble<Publication>.Iterateur it = fil.iterateur();
        while (it.aSuivant()) {
            Publication p = it.suivant();
            sb.append(p == fil.courant() ? "> " : "  ").append(avecAuteur(p)).append("\n");
        }
        return sb.toString();
    }

    // Parcours arrière : du plus ancien au plus récent.
    public String filActualiteInverse(String pseudo) {
        ListeDouble<Publication> fil = fil(obtenir(pseudo));
        if (fil.estVide()) {
            return "Fil d'actualité vide.";
        }
        StringBuilder sb = new StringBuilder();
        ListeDouble<Publication>.IterateurInverse it = fil.iterateurInverse();
        while (it.aPrecedent()) {
            Publication p = it.precedent();
            sb.append(p == fil.courant() ? "> " : "  ").append(avecAuteur(p)).append("\n");
        }
        return sb.toString();
    }

    public String filCourante(String pseudo) {
        ListeDouble<Publication> fil = fil(obtenir(pseudo));
        if (fil.estVide()) {
            return "Fil d'actualité vide.";
        }
        return descriptionCourante(fil);
    }

    public String filSuivante(String pseudo) {
        ListeDouble<Publication> fil = fil(obtenir(pseudo));
        if (fil.estVide()) {
            throw new IllegalArgumentException("Fil d'actualité vide.");
        }
        if (!fil.avancer()) {
            throw new IllegalArgumentException("Fin du fil : il n'y a pas de publication suivante.");
        }
        return descriptionCourante(fil);
    }

    public String filPrecedente(String pseudo) {
        ListeDouble<Publication> fil = fil(obtenir(pseudo));
        if (fil.estVide()) {
            throw new IllegalArgumentException("Fil d'actualité vide.");
        }
        if (!fil.reculer()) {
            throw new IllegalArgumentException("Début du fil : il n'y a pas de publication précédente.");
        }
        return descriptionCourante(fil);
    }

    // Place le curseur sur la publication cherchée.
    public String rechercherDansFil(String pseudo, int idPublication) {
        ListeDouble<Publication> fil = fil(obtenir(pseudo));
        if (!fil.positionner(p -> p.getId() == idPublication)) {
            throw new IllegalArgumentException("Publication #" + idPublication + " absente du fil de " + pseudo.trim() + ".");
        }
        return descriptionCourante(fil);
    }

    // Retire la publication du fil seulement (elle n'est pas supprimée du réseau).
    // Elle réapparaîtra si le fil est reconstruit (actualisation, changement d'amis).
    public void supprimerDuFil(String pseudo, int idPublication) {
        ListeDouble<Publication> fil = fil(obtenir(pseudo));
        Publication p = fil.trouverPremier(x -> x.getId() == idPublication);
        if (p == null) {
            throw new IllegalArgumentException("Publication #" + idPublication + " absente du fil de " + pseudo.trim() + ".");
        }
        fil.supprimer(p);
    }

    private String descriptionCourante(ListeDouble<Publication> fil) {
        return "(" + fil.position() + "/" + fil.taille() + ") " + avecAuteur(fil.courant());
    }

    private ListeDouble<Publication> fil(Utilisateur u) {
        if (!u.isFilInitialise()) {
            construireFil(u);
        }
        return u.getFil();
    }

    private void construireFil(Utilisateur u) {
        ListeDouble<Publication> fil = new ListeDouble<>();
        ListeSimple<Utilisateur> amis = amities.voisins(u);
        int borne = Integer.MAX_VALUE;
        Publication p = plusRecenteAvant(amis, borne);
        while (p != null) {
            fil.ajouter(p);
            borne = p.getId();
            p = plusRecenteAvant(amis, borne);
        }
        u.remplacerFil(fil);
    }

    private String texte(Utilisateur u) {
        StringBuilder sb = new StringBuilder("Publications de " + u.getPseudo() + " :");
        if (u.getPublications().estVide()) {
            return sb.append("\n  (aucune publication)").toString();
        }
        ListeSimple<Publication>.Iterateur it = u.getPublications().iterateur();
        while (it.aSuivant()) {
            sb.append("\n  ").append(it.suivant());
        }
        return sb.toString();
    }

    private Publication publicationDe(Utilisateur u, int idPublication) {
        Publication p = u.trouverPublication(idPublication);
        if (p == null) {
            throw new IllegalArgumentException("Publication #" + idPublication + " introuvable pour " + u.getPseudo() + ".");
        }
        return p;
    }

    private Publication obtenirPublication(int idPublication) {
        Publication p = trouverPublication(idPublication);
        if (p == null) {
            throw new IllegalArgumentException("Publication #" + idPublication + " introuvable.");
        }
        return p;
    }

    private Publication trouverPublication(int id) {
        ListeSimple<Utilisateur>.Iterateur iu = tous().iterateur();
        while (iu.aSuivant()) {
            ListeSimple<Publication>.Iterateur ip = iu.suivant().getPublications().iterateur();
            while (ip.aSuivant()) {
                Publication p = ip.suivant();
                if (p.getId() == id) {
                    return p;
                }
            }
        }
        return null;
    }

    // ===================== Stories (liste circulaire) =====================

    public Story publierStory(String pseudo, String texte) {
        Utilisateur u = obtenir(pseudo);
        verifierContenu(texte);
        Story s = new Story(prochainIdStory++, u.getId(), texte.trim(), maintenant());
        u.getStories().ajouter(s);
        return s;
    }

    // Toutes les stories encore valides de l'utilisateur, en un tour complet du cercle.
    // Les stories expirées de cet utilisateur sont d'abord retirées : on n'affiche jamais une story expirée.
    public String storiesDe(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        ListeCirculaire<Story> stories = storiesValides(u);
        if (stories.estVide()) {
            return "Aucune story pour " + u.getPseudo() + ".";
        }
        StringBuilder sb = new StringBuilder("Stories de " + u.getPseudo() + " (" + stories.taille() + ") :\n");
        LocalDateTime t = maintenant();
        ListeCirculaire<Story>.Iterateur it = stories.iterateur();
        while (it.aSuivant()) {
            Story s = it.suivant();
            sb.append(s == stories.courant() ? "> " : "  ").append(s.description(t)).append("\n");
        }
        return sb.toString();
    }

    // Parcours circulaire à partir de la story courante : après la dernière, on revient à la première.
    public String storiesDepuisCourante(String pseudo) {
        ListeCirculaire<Story> stories = storiesValides(obtenir(pseudo));
        if (stories.estVide()) {
            return "Aucune story.";
        }
        StringBuilder sb = new StringBuilder();
        LocalDateTime t = maintenant();
        ListeCirculaire<Story>.Iterateur it = stories.tourDepuisCourant();
        while (it.aSuivant()) {
            sb.append("  ").append(it.suivant().description(t)).append("\n");
        }
        return sb.toString();
    }

    public String storyCourante(String pseudo) {
        ListeCirculaire<Story> stories = storiesNonVides(obtenir(pseudo));
        return descriptionStory(stories);
    }

    public String storySuivante(String pseudo) {
        ListeCirculaire<Story> stories = storiesNonVides(obtenir(pseudo));
        stories.avancer();
        return descriptionStory(stories);
    }

    public String storyPrecedente(String pseudo) {
        ListeCirculaire<Story> stories = storiesNonVides(obtenir(pseudo));
        stories.reculer();
        return descriptionStory(stories);
    }

    // Recherche par mot-clé (sans tenir compte de la casse) ; le curseur se place sur la story trouvée.
    public String rechercherStory(String pseudo, String motCle) {
        verifierObligatoire(motCle, "mot-clé");
        String cherche = motCle.trim().toLowerCase();
        ListeCirculaire<Story> stories = storiesValides(obtenir(pseudo));
        if (!stories.positionner(s -> s.getTexte().toLowerCase().contains(cherche))) {
            throw new IllegalArgumentException("Aucune story de " + pseudo.trim() + " ne contient « " + motCle.trim() + " ».");
        }
        return descriptionStory(stories);
    }

    // Seul l'auteur peut supprimer sa story : on cherche dans sa propre liste.
    public void supprimerStory(String pseudo, int idStory) {
        ListeCirculaire<Story> stories = obtenir(pseudo).getStories();
        Story s = stories.trouverPremier(x -> x.getId() == idStory);
        if (s == null) {
            throw new IllegalArgumentException("Story #" + idStory + " introuvable pour " + pseudo.trim() + ".");
        }
        stories.supprimer(s);
    }

    // Supprime les stories expirées de tout le réseau ; retourne le nombre supprimé.
    public int supprimerStoriesExpirees() {
        int total = 0;
        ListeSimple<Utilisateur>.Iterateur it = tous().iterateur();
        while (it.aSuivant()) {
            total += retirerExpirees(it.suivant());
        }
        return total;
    }

    public int nombreStories(String pseudo) {
        return storiesValides(obtenir(pseudo)).taille();
    }

    // Fixe l'heure du réseau (null pour revenir à l'horloge réelle).
    public void definirHeure(LocalDateTime heure) {
        this.heureFixee = heure;
    }

    private LocalDateTime maintenant() {
        return (heureFixee != null) ? heureFixee : LocalDateTime.now();
    }

    private int retirerExpirees(Utilisateur u) {
        LocalDateTime t = maintenant();
        return u.getStories().supprimerSi(s -> s.estExpiree(t));
    }

    private ListeCirculaire<Story> storiesValides(Utilisateur u) {
        retirerExpirees(u);
        return u.getStories();
    }

    private ListeCirculaire<Story> storiesNonVides(Utilisateur u) {
        ListeCirculaire<Story> stories = storiesValides(u);
        if (stories.estVide()) {
            throw new IllegalArgumentException("Aucune story pour " + u.getPseudo() + ".");
        }
        return stories;
    }

    private String descriptionStory(ListeCirculaire<Story> stories) {
        return "(" + stories.position() + "/" + stories.taille() + ") " + stories.courant().description(maintenant());
    }

    // ===================== Messages (file des messages reçus) =====================

    // Le message est enfilé à la fin de la boîte de réception du destinataire (ordre d'arrivée)
    // et ajouté aux messages envoyés de l'expéditeur.
    public Message envoyerMessage(String pseudoExpediteur, String pseudoDestinataire, String contenu) {
        Utilisateur exp = obtenir(pseudoExpediteur);
        Utilisateur dest = obtenir(pseudoDestinataire);
        if (exp.equals(dest)) {
            throw new IllegalArgumentException("On ne peut pas s'envoyer un message à soi-même.");
        }
        verifierContenu(contenu);
        Message m = new Message(prochainIdMessage++, exp.getId(), dest.getId(), contenu.trim(), maintenant());
        dest.getBoiteReception().enfiler(m);
        exp.getMessagesEnvoyes().ajouterEnQueue(m);
        return m;
    }

    // Consulter le premier message en attente (le plus ancien) sans le retirer de la file.
    public String premierMessage(String pseudo) {
        File<Message> boite = boiteNonVide(obtenir(pseudo));
        return descriptionMessage(boite.premier());
    }

    // Traiter le message suivant dans l'ordre d'arrivée : on le défile, il est marqué comme lu
    // et rangé dans les messages traités.
    public String traiterMessage(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        Message m = boiteNonVide(u).defiler();
        m.marquerCommeLu();
        u.getMessagesTraites().ajouterEnQueue(m);
        return descriptionMessage(m);
    }

    // Marquer un message reçu comme lu, sans le traiter : s'il est en attente, il reste dans la file.
    public void marquerMessageLu(String pseudo, int idMessage) {
        Utilisateur u = obtenir(pseudo);
        Message m = messageRecu(u, idMessage);
        if (m == null) {
            throw new IllegalArgumentException("Message #" + idMessage + " introuvable parmi les messages reçus par "
                + u.getPseudo() + ".");
        }
        if (!m.marquerCommeLu()) {
            throw new IllegalArgumentException("Le message #" + idMessage + " est déjà lu.");
        }
    }

    // Afficher les messages en attente : parcours de la file du premier au dernier arrivé.
    public String messagesEnAttente(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        File<Message> boite = u.getBoiteReception();
        if (boite.estVide()) {
            return "Aucun message en attente pour " + u.getPseudo() + ".";
        }
        StringBuilder sb = new StringBuilder("Messages en attente de " + u.getPseudo() + " (" + boite.taille()
            + ", le premier arrivé en tête) :\n");
        File<Message>.Iterateur it = boite.iterateur();
        while (it.aSuivant()) {
            sb.append("  ").append(descriptionMessage(it.suivant())).append("\n");
        }
        return sb.toString();
    }

    // Tous les messages reçus : d'abord ceux déjà traités, puis ceux encore en attente.
    public String messagesRecus(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        int total = u.getMessagesTraites().taille() + u.getBoiteReception().taille();
        if (total == 0) {
            return "Aucun message reçu par " + u.getPseudo() + ".";
        }
        StringBuilder sb = new StringBuilder("Messages reçus par " + u.getPseudo() + " (" + total + ") :\n");
        ListeSimple<Message>.Iterateur it = u.getMessagesTraites().iterateur();
        while (it.aSuivant()) {
            sb.append("  [traité]     ").append(descriptionMessage(it.suivant())).append("\n");
        }
        File<Message>.Iterateur itf = u.getBoiteReception().iterateur();
        while (itf.aSuivant()) {
            sb.append("  [en attente] ").append(descriptionMessage(itf.suivant())).append("\n");
        }
        return sb.toString();
    }

    public String messagesEnvoyes(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        ListeSimple<Message> envoyes = u.getMessagesEnvoyes();
        if (envoyes.estVide()) {
            return "Aucun message envoyé par " + u.getPseudo() + ".";
        }
        StringBuilder sb = new StringBuilder("Messages envoyés par " + u.getPseudo() + " (" + envoyes.taille() + ") :\n");
        ListeSimple<Message>.Iterateur it = envoyes.iterateur();
        while (it.aSuivant()) {
            sb.append("  ").append(descriptionMessage(it.suivant())).append("\n");
        }
        return sb.toString();
    }

    public int nombreMessagesEnAttente(String pseudo) {
        return obtenir(pseudo).getBoiteReception().taille();
    }

    public int nombreMessagesNonLus(String pseudo) {
        int n = 0;
        File<Message>.Iterateur it = obtenir(pseudo).getBoiteReception().iterateur();
        while (it.aSuivant()) {
            if (!it.suivant().estLu()) {
                n++;
            }
        }
        return n;   // les messages traités sont tous lus
    }

    // Recherche d'un message reçu par identifiant : dans la file (sans la modifier), puis dans les traités.
    private Message messageRecu(Utilisateur u, int idMessage) {
        File<Message>.Iterateur it = u.getBoiteReception().iterateur();
        while (it.aSuivant()) {
            Message m = it.suivant();
            if (m.getId() == idMessage) {
                return m;
            }
        }
        return u.getMessagesTraites().trouverPremier(m -> m.getId() == idMessage);
    }

    // La file lève IllegalStateException si elle est vide : on vérifie avant, avec un message clair.
    private File<Message> boiteNonVide(Utilisateur u) {
        if (u.getBoiteReception().estVide()) {
            throw new IllegalArgumentException("Aucun message en attente pour " + u.getPseudo() + ".");
        }
        return u.getBoiteReception();
    }

    private String descriptionMessage(Message m) {
        return "Message #" + m.getId() + " (" + m.dateFormatee() + ", " + (m.estLu() ? "lu" : "non lu") + ") de @"
            + pseudoOuSupprime(m.getIdExpediteur()) + " à @" + pseudoOuSupprime(m.getIdDestinataire())
            + " : " + m.getContenu();
    }

    private String pseudoOuSupprime(int id) {
        Utilisateur u = trouverUtilisateurParId(id);
        return (u == null) ? "#" + id + " (compte supprimé)" : u.getPseudo();
    }

    // ===================== Historique de navigation (pile) =====================

    // Le visiteur consulte le profil de la cible : la cible est empilée (sauf si c'est déjà le
    // profil affiché, pour ne pas empiler deux fois de suite le même profil en le rafraîchissant).
    public String consulterProfil(String pseudoVisiteur, String pseudoCible) {
        Utilisateur visiteur = obtenir(pseudoVisiteur);
        Utilisateur cible = obtenir(pseudoCible);
        Pile<Utilisateur> h = visiteur.getHistorique();
        if (h.estVide() || !h.sommet().equals(cible)) {
            h.empiler(cible);
        }
        return descriptionProfil(cible);
    }

    // Consulter le sommet : le profil actuellement affiché.
    public String profilActuel(String pseudo) {
        Pile<Utilisateur> h = obtenir(pseudo).getHistorique();
        if (h.estVide()) {
            throw new IllegalArgumentException("Historique vide : aucun profil consulté.");
        }
        Utilisateur u = h.sommet();
        return existe(u) ? descriptionProfil(u) : "Le profil affiché a été supprimé (@" + u.getPseudo() + ").";
    }

    // Revenir au profil précédent : on dépile le profil actuel.
    // Une pile ne permet pas de retirer un élément au milieu : quand un utilisateur est supprimé,
    // il reste dans l'historique des autres. On saute donc les comptes supprimés en dépilant.
    // On vérifie d'abord (sans modifier la pile) qu'il existe bien un profil valide en dessous :
    // en cas d'erreur, l'historique reste intact.
    public String revenirProfilPrecedent(String pseudo) {
        Pile<Utilisateur> h = obtenir(pseudo).getHistorique();
        Pile<Utilisateur>.Iterateur it = h.iterateur();
        if (it.aSuivant()) {
            it.suivant();                       // profil actuel, ignoré
        }
        Utilisateur precedent = null;
        while (precedent == null && it.aSuivant()) {
            Utilisateur u = it.suivant();
            if (existe(u)) {
                precedent = u;
            }
        }
        if (precedent == null) {
            throw new IllegalArgumentException("Aucun profil précédent dans l'historique.");
        }
        h.depiler();                            // on quitte le profil actuel
        while (h.sommet() != precedent) {
            h.depiler();                        // comptes supprimés entre les deux
        }
        return descriptionProfil(precedent);
    }

    // Affichage du plus récent au plus ancien (parcours du sommet vers le fond).
    public String historique(String pseudo) {
        Utilisateur u = obtenir(pseudo);
        Pile<Utilisateur> h = u.getHistorique();
        if (h.estVide()) {
            return "Historique vide.";
        }
        StringBuilder sb = new StringBuilder("Historique de " + u.getPseudo() + " (" + h.taille()
            + " consultation(s), la plus récente en premier) :\n");
        Pile<Utilisateur>.Iterateur it = h.iterateur();
        boolean premier = true;
        while (it.aSuivant()) {
            Utilisateur v = it.suivant();
            sb.append(premier ? "> " : "  ").append("@").append(v.getPseudo());
            if (!existe(v)) {
                sb.append(" (compte supprimé)");
            }
            sb.append("\n");
            premier = false;
        }
        return sb.toString();
    }

    // Supprimer les n dernières consultations (n plus grand que la taille : tout l'historique).
    public int supprimerDernieresConsultations(String pseudo, int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Le nombre de consultations à supprimer doit être positif.");
        }
        Pile<Utilisateur> h = obtenir(pseudo).getHistorique();
        if (h.estVide()) {
            throw new IllegalArgumentException("Historique vide : rien à supprimer.");
        }
        return h.supprimerDerniers(n);
    }

    public boolean historiqueVide(String pseudo) {
        return obtenir(pseudo).getHistorique().estVide();
    }

    private String descriptionProfil(Utilisateur u) {
        String bio = (u.getBiographie() == null || u.getBiographie().isEmpty()) ? "(aucune)" : u.getBiographie();
        return u + "\n  Biographie : " + bio
            + "\n  " + amities.degre(u) + " ami(s), " + u.nombrePublications() + " publication(s)";
    }

    // Vrai si l'utilisateur est toujours inscrit (il est encore dans l'arbre).
    private boolean existe(Utilisateur u) {
        return trouverUtilisateurParId(u.getId()) != null;
    }

    // ===================== Statistiques =====================

    public Utilisateur plusDAmis() {
        Utilisateur meilleur = null;
        int max = -1;
        ListeSimple<Utilisateur>.Iterateur it = tous().iterateur();
        while (it.aSuivant()) {
            Utilisateur u = it.suivant();
            int n = amities.degre(u);
            if (n > max) {
                max = n;
                meilleur = u;
            }
        }
        return meilleur;
    }

    public Utilisateur plusDePublications() {
        Utilisateur meilleur = null;
        int max = -1;
        ListeSimple<Utilisateur>.Iterateur it = tous().iterateur();
        while (it.aSuivant()) {
            Utilisateur u = it.suivant();
            if (u.nombrePublications() > max) {
                max = u.nombrePublications();
                meilleur = u;
            }
        }
        return meilleur;
    }

    // Publication avec le plus de « J'aime » (null s'il n'y a aucune publication).
    public Publication publicationPlusAimee() {
        Publication meilleure = null;
        int max = -1;
        ListeSimple<Utilisateur>.Iterateur iu = tous().iterateur();
        while (iu.aSuivant()) {
            ListeSimple<Publication>.Iterateur ip = iu.suivant().getPublications().iterateur();
            while (ip.aSuivant()) {
                Publication p = ip.suivant();
                if (p.getNombreJaime() > max) {
                    max = p.getNombreJaime();
                    meilleure = p;
                }
            }
        }
        return meilleure;
    }

    public String publicationPlusAimeeTexte() {
        Publication p = publicationPlusAimee();
        return (p == null) ? "Aucune publication." : avecAuteur(p);
    }

    // ===================== Outils internes =====================

    private Utilisateur obtenir(String pseudo) {
        Utilisateur u = trouverUtilisateur(pseudo);
        if (u == null) {
            throw new IllegalArgumentException("Utilisateur \"" + pseudo + "\" introuvable.");
        }
        return u;
    }

    private void verifierObligatoire(String valeur, String libelle) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new IllegalArgumentException("Le champ « " + libelle + " » ne peut pas être vide.");
        }
    }

    private boolean renseigne(String valeur) {
        return valeur != null && !valeur.trim().isEmpty();
    }

    private void verifierContenu(String contenu) {
        if (contenu == null || contenu.trim().isEmpty()) {
            throw new IllegalArgumentException("Le contenu ne peut pas être vide.");
        }
    }
}