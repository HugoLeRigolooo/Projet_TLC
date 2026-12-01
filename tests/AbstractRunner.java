package tests;
import java.io.File;

public abstract class AbstractRunner {

    public abstract void lancerTests(String pathDossier);
        
    public abstract void analyserFichier(File fichier);
}
