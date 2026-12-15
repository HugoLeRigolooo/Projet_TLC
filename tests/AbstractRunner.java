package tests;
import java.io.File;

public abstract class AbstractRunner {

    protected boolean estTestInvalide(File fichier) {
        return "invalides".equals(fichier.getParentFile().getName());
    }

    protected void afficherResultat(File fichier, boolean erreurDetectee) {
        boolean reussi = estTestInvalide(fichier) == erreurDetectee;
        System.out.println("Test '" + fichier.getName() + "': " + (reussi ? "Succès" : "Échec"));
        System.out.flush();
    }

    protected void afficherEchec(File fichier) {
        System.out.println("Test '" + fichier.getName() + "': Échec");
        System.out.flush();
    }

    public abstract void lancerTests(String pathDossier);
        
    public abstract void analyserFichier(File fichier);
}
