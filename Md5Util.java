package passwordcracker;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Classe utilitaire centralisant le calcul du hash MD5.
 * Évite la duplication de code entre les différentes stratégies.
 */
public final class Md5Util {

    private Md5Util() {
        // classe utilitaire non instanciable
    }

    public static String md5(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Impossible de calculer le hash MD5", e);
        }
    }
}
