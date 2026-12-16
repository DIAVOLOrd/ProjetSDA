package modele;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import structures.File;
import structures.ListeCirculaire;
import structures.ListeDouble;
import structures.ListeSimple;
import structures.Pile;

public class Utilisateur implements Comparable<Utilisateur> {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int id;
    private String nom;
    private String prenom;
    private String pseudo;
    private String email;
    private String motDePasse;
    private final LocalDate dateInscription;
    private String biographie;

    private ListeSimple<Publication> publications;

    // Fil d'actualité : publications des amis, du plus récent au plus ancien (liste doublement chaînée).
    // Il n'est construit qu'à la première consultation ; invaliderFil() force une reconstruction.
    private ListeDouble<Publication> fil;
    private boolean filInitialise;

    // Historique de navigation : profils consultés par cet utilisateur (pile).
    // Le sommet est le profil actuellement affiché ; dépiler revient au précédent.
    private Pile<Utilisateur> historique;

    // Stories de cet utilisateur, de la plus ancienne à la plus récente (liste circulaire).
    private ListeCirculaire<Story> stories;

    // Messages reçus en attente de traitement, dans l'ordre d'arrivée (file : premier arrivé, premier traité).
    private File<Message> boiteReception;
    // Messages reçus déjà traités (retirés de la file), dans l'ordre où ils ont été traités.
    private ListeSimple<Message> messagesTraites;
    // Messages envoyés, dans l'ordre d'envoi.
    private ListeSimple<Message> messagesEnvoyes;

    public Utilisateur(int id, String nom, String prenom, String pseudo,
                       String email, String motDePasse, String biographie) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.pseudo = pseudo;
        this.email = email;
        this.motDePasse = motDePasse;
        this.biographie = biographie;
        this.dateInscription = LocalDate.now();
        this.publications = new ListeSimple<>();
        this.fil = new ListeDouble<>();
        this.historique = new Pile<>();
        this.stories = new ListeCirculaire<>();
        this.boiteReception = new File<>();
        this.messagesTraites = new ListeSimple<>();
        this.messagesEnvoyes = new ListeSimple<>();
    }

    // Objet « témoin » : ne sert qu'à comparer par id (recherche / suppression dans l'arbre).
    private Utilisateur(int id) {
        this.id = id;
        this.dateInscription = null;
    }

    public static Utilisateur temoin(int id) {
        return new Utilisateur(id);
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public String getBiographie() {
        return biographie;
    }

    // Modification du profil (l'id et la date d'inscription ne changent jamais).
    // L'unicité du pseudo est vérifiée par le service avant d'appeler setPseudo.
    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public void setBiographie(String biographie) {
        this.biographie = biographie;
    }

    public ListeSimple<Publication> getPublications() {
        return publications;
    }

    public void ajouterPublication(Publication p) {
        publications.ajouterEnTete(p);
    }

    public int nombrePublications() {
        return publications.taille();
    }

    // Recherche d'une publication de cet utilisateur par identifiant (null si absente).
    public Publication trouverPublication(int idPublication) {
        return publications.trouverPremier(p -> p.getId() == idPublication);
    }

    public boolean supprimerPublication(Publication p) {
        return publications.supprimer(p);
    }

    public ListeDouble<Publication> getFil() {
        return fil;
    }

    public boolean isFilInitialise() {
        return filInitialise;
    }

    public void remplacerFil(ListeDouble<Publication> nouveauFil) {
        this.fil = nouveauFil;
        this.filInitialise = true;
    }

    public void invaliderFil() {
        this.fil = new ListeDouble<>();
        this.filInitialise = false;
    }

    public Pile<Utilisateur> getHistorique() {
        return historique;
    }

    public ListeCirculaire<Story> getStories() {
        return stories;
    }

    public File<Message> getBoiteReception() {
        return boiteReception;
    }

    public ListeSimple<Message> getMessagesTraites() {
        return messagesTraites;
    }

    public ListeSimple<Message> getMessagesEnvoyes() {
        return messagesEnvoyes;
    }

    @Override
    public int compareTo(Utilisateur autre) {
        return Integer.compare(this.id, autre.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Utilisateur)) {
            return false;
        }
        return id == ((Utilisateur) o).id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return "Utilisateur #" + id + " : " + prenom + " " + nom + " (@" + pseudo + ", " + email
            + ", inscrit le " + dateInscription.format(FORMAT) + ")";
    }
}