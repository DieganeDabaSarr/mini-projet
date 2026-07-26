package passwordcracker;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Stratégie de cassage par dictionnaire.
 * Parcourt une liste de mots issue d'un fichier et compare
 * le hash MD5 de chaque mot au hash recherché.
 */
public class DictionaryHashCracker implements HashCracker {

    private static final String DEFAULT_DICTIONARY_PATH = "dictionary.txt";

    private final String dictionaryPath;
    private long attemptCount = 0;

    public DictionaryHashCracker() {
        this(DEFAULT_DICTIONARY_PATH);
    }

    public DictionaryHashCracker(String dictionaryPath) {
        this.dictionaryPath = dictionaryPath;
    }

    @Override
    public String crack(String hash) {
        attemptCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(dictionaryPath))) {
            String word;
            while ((word = reader.readLine()) != null) {
                word = word.trim();
                if (word.isEmpty()) {
                    continue;
                }
                attemptCount++;
                if (Md5Util.md5(word).equals(hash)) {
                    return word;
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur de lecture du dictionnaire (" + dictionaryPath + ") : " + e.getMessage());
        }
        return null;
    }

    @Override
    public long getAttemptCount() {
        return attemptCount;
    }
}
