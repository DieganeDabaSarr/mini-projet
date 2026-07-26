package passwordcracker;

/**
 * Fabrique simple (Simple Factory) responsable de la création
 * centralisée des objets HashCracker.
 *
 * Le programme principal ne doit jamais instancier directement
 * DictionaryHashCracker ou BruteForceHashCracker : il passe
 * uniquement par cette fabrique.
 *
 * Limite connue (cf. section "Questions de réflexion") : ajouter une
 * nouvelle stratégie nécessite de modifier cette classe, ce qui viole
 * le principe Open/Closed. Ce point sera corrigé dans le mini-projet
 * suivant (ex. via Factory Method ou enregistrement dynamique).
 */
public class HashCrackerFactory {

    public static final String METHOD_BRUTE = "BRUTE";
    public static final String METHOD_DICO = "DICO";

    private HashCrackerFactory() {
        // fabrique statique, non instanciable
    }

    public static HashCracker create(String method) {
        if (method == null) {
            throw new IllegalArgumentException("La méthode ne peut pas être nulle");
        }
        switch (method.toUpperCase()) {
            case METHOD_BRUTE:
                return new BruteForceHashCracker();
            case METHOD_DICO:
                return new DictionaryHashCracker();
            default:
                throw new IllegalArgumentException("Méthode inconnue : " + method
                        + " (attendu : " + METHOD_BRUTE + " ou " + METHOD_DICO + ")");
        }
    }
}
