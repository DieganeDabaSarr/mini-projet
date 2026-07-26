package passwordcracker;

/**
 * Stratégie de cassage par force brute.
 * Génère toutes les combinaisons possibles de lettres minuscules
 * (a-z) jusqu'à une longueur maximale, et compare leur hash MD5
 * au hash recherché.
 */
public class BruteForceHashCracker implements HashCracker {

    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";
    private static final int MAX_LENGTH = 4;

    private long attemptCount = 0;

    @Override
    public String crack(String hash) {
        attemptCount = 0;
        char[] buffer = new char[MAX_LENGTH];
        for (int length = 1; length <= MAX_LENGTH; length++) {
            String result = tryLengths(hash, buffer, 0, length);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    /**
     * Génère récursivement toutes les combinaisons de la longueur donnée
     * et teste chacune d'entre elles.
     */
    private String tryLengths(String hash, char[] buffer, int position, int length) {
        if (position == length) {
            String candidate = new String(buffer, 0, length);
            attemptCount++;
            if (Md5Util.md5(candidate).equals(hash)) {
                return candidate;
            }
            return null;
        }
        for (int i = 0; i < ALPHABET.length(); i++) {
            buffer[position] = ALPHABET.charAt(i);
            String result = tryLengths(hash, buffer, position + 1, length);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    @Override
    public long getAttemptCount() {
        return attemptCount;
    }
}
