package passwordcracker;

/**
 * Interface commune à toutes les stratégies de cassage de hash.
 * Chaque implémentation reçoit un hash MD5 et tente de retrouver
 * le mot de passe en clair qui lui correspond.
 */
public interface HashCracker {

    /**
     * Tente de retrouver le mot de passe correspondant au hash donné.
     *
     * @param hash le hash MD5 (en hexadécimal) à casser
     * @return le mot de passe trouvé, ou null si aucun résultat n'est obtenu
     */
    String crack(String hash);

    /**
     * Nombre de tentatives effectuées lors du dernier appel à crack().
     * Utile pour l'affichage des statistiques d'exécution.
     */
    long getAttemptCount();
}
