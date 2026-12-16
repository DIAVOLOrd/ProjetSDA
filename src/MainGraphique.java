import javax.swing.SwingUtilities;
import service.ReseauSocial;
import UI.FenetreConnexion;

public class MainGraphique {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetreConnexion(new ReseauSocial()).setVisible(true));
    }
}