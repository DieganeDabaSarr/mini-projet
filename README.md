# PasswordCracker v1 — Mise en œuvre du patron Simple Factory

## 1. Introduction

Ce projet est réalisé dans le cadre du Mini-Projet 1 du module de Génie Logiciel.
Il s'agit de développer une première version d'un outil en ligne de commande,
`passwordCracker`, capable de retrouver un mot de passe à partir de son
empreinte MD5, en s'appuyant sur le patron de conception créationnel
**Simple Factory**.

## 2. Présentation du problème

Les mots de passe ne sont en général jamais stockés en clair : ils sont
transformés par une fonction de hachage cryptographique (ici MD5). Lors d'un
audit de sécurité, on peut avoir besoin de vérifier la robustesse d'un mot de
passe en tentant de retrouver sa valeur en clair à partir de son hash.

Deux approches sont mises en œuvre :

- **Attaque par dictionnaire (DICO)** : on teste une liste de mots courants.
- **Attaque par force brute (BRUTE)** : on génère toutes les combinaisons de
  lettres minuscules possibles, jusqu'à 4 caractères.

## 3. Architecture

Le programme principal ne manipule jamais directement les classes concrètes
de cassage : il passe systématiquement par une fabrique (`HashCrackerFactory`)
qui centralise leur création. Cela permet de découpler le code appelant des
implémentations concrètes et de respecter le principe de responsabilité
unique.

Composants :

- `HashCracker` : interface commune, définit `crack(hash)` et
  `getAttemptCount()`.
- `DictionaryHashCracker` : implémentation par dictionnaire.
- `BruteForceHashCracker` : implémentation par force brute.
- `HashCrackerFactory` : fabrique simple, instancie la bonne stratégie selon
  la méthode demandée (`"DICO"` ou `"BRUTE"`).
- `Md5Util` : classe utilitaire centralisant le calcul du hash MD5 (évite la
  duplication de code entre les deux stratégies).
- `PasswordCracker` : point d'entrée, lit les arguments `-m` et `-h`, obtient
  la stratégie via la fabrique, exécute le cassage et affiche le résultat.

### Description des responsabilités des classes

| Classe                   | Responsabilité                                                       |
|--------------------------|-----------------------------------------------------------------------|
| `HashCracker`            | Contrat commun à toutes les stratégies de cassage                     |
| `DictionaryHashCracker`  | Charger un dictionnaire et tester chaque mot                          |
| `BruteForceHashCracker`  | Générer et tester toutes les combinaisons possibles                   |
| `HashCrackerFactory`     | Centraliser la création des objets `HashCracker`                      |
| `Md5Util`                | Calculer un hash MD5 à partir d'une chaîne                            |
| `PasswordCracker`        | Interface en ligne de commande, orchestration globale                 |

## 4. Diagramme UML

```mermaid
classDiagram
    class HashCracker {
        <<interface>>
        +crack(hash: String) String
        +getAttemptCount() long
    }
    class DictionaryHashCracker {
        -dictionaryPath: String
        -attemptCount: long
        +crack(hash: String) String
        +getAttemptCount() long
    }
    class BruteForceHashCracker {
        -attemptCount: long
        +crack(hash: String) String
        +getAttemptCount() long
    }
    class HashCrackerFactory {
        +create(method: String)$ HashCracker
    }
    class Md5Util {
        +md5(input: String)$ String
    }
    class PasswordCracker {
        +main(args: String[])
    }

    HashCracker <|.. DictionaryHashCracker
    HashCracker <|.. BruteForceHashCracker
    HashCrackerFactory ..> HashCracker : crée
    PasswordCracker ..> HashCrackerFactory : utilise
    DictionaryHashCracker ..> Md5Util
    BruteForceHashCracker ..> Md5Util
```

## 5. Usage du patron Simple Factory

Le principal de l'application ne fait jamais `new DictionaryHashCracker()` ou
`new BruteForceHashCracker()`. Il appelle uniquement :

```java
HashCracker cracker = HashCrackerFactory.create(method);
```

`HashCrackerFactory.create` est une méthode statique qui, selon la chaîne
passée en paramètre (`"DICO"` ou `"BRUTE"`), instancie et retourne la bonne
implémentation de `HashCracker`. Le code appelant ne manipule que
l'interface, jamais les classes concrètes.

## 6. Résultats obtenus

Voici les résultats des tests d'exécution (OpenJDK 21) :

```
$ java passwordcracker.PasswordCracker -m DICO -h 86207cceebe2d60794083c05ed524423
Méthode utilisée   : DICO
Tentatives         : 10
Temps d'exécution  : 104 ms
Password found: dakar

$ java passwordcracker.PasswordCracker -m BRUTE -h 098f6bcd4621d373cade4e832627b4f6
Méthode utilisée   : BRUTE
Tentatives         : 355414
Temps d'exécution  : 4388 ms
Password found: test

$ java passwordcracker.PasswordCracker -m DICO -h ffffffffffffffffffffffffffffffff
Méthode utilisée   : DICO
Tentatives         : 10
Temps d'exécution  : 69 ms
Password not found
```

### Vidéo de démonstration

[![Regarder la vidéo de démonstration](https://img.youtube.com/vi/9C86Rlmr0pY/0.jpg)](https://www.youtube.com/watch?v=9C86Rlmr0pY)

Cliquez sur l'image ci-dessus pour visionner la vidéo de présentation de
l'exécution de l'outil (durée : environ 9 minutes).

## 7. Difficultés rencontrées

- Générer efficacement toutes les combinaisons de force brute jusqu'à 4
  caractères sans dupliquer de code entre les longueurs → résolu par une
  génération récursive paramétrée par la longueur.
- Éviter la duplication du calcul MD5 entre les deux stratégies → extrait
  dans une classe utilitaire dédiée (`Md5Util`).
- S'assurer que le programme principal ne dépende que de l'interface
  `HashCracker` et jamais des classes concrètes.

## 8. Conclusion

Ce mini-projet a permis de mettre en pratique le patron Simple Factory dans
un cas concret, en centralisant la création des objets de cassage de hash
dans une fabrique unique. Cette approche facilite la lisibilité du code
principal, mais montre aussi ses limites : ajouter une nouvelle stratégie
impose de modifier `HashCrackerFactory`, ce qui sera étudié et corrigé dans
le mini-projet suivant.

---

## Compilation et exécution

```bash
# Compilation
javac -d out $(find src -name "*.java")

# Exécution (le fichier dictionary.txt doit être dans le répertoire courant
# pour la méthode DICO)
cd out
cp ../dictionary.txt .
java passwordcracker.PasswordCracker -m DICO -h <hashMD5>
java passwordcracker.PasswordCracker -m BRUTE -h <hashMD5>
```

## 10. Questions de réflexion

**1. Quels avantages apporte la fabrique simple ?**
Elle centralise la logique de création des objets, découple le code
appelant des classes concrètes, et simplifie l'ajout de code client (qui ne
manipule que l'interface `HashCracker`).

**2. Quels sont ses inconvénients ?**
La fabrique doit connaître toutes les classes concrètes possibles, et son
code (le `switch`/`if-else`) grossit à chaque nouvelle stratégie ajoutée.
Elle n'est pas extensible sans modification.

**3. Que faut-il modifier lorsqu'une nouvelle stratégie est ajoutée ?**
Il faut modifier directement le corps de `HashCrackerFactory.create()` pour
y ajouter un nouveau cas correspondant à la nouvelle stratégie.

**4. La fabrique respecte-t-elle le principe Open/Closed ?**
Non. Le principe Open/Closed demande qu'une classe soit ouverte à
l'extension mais fermée à la modification. Ici, ajouter une stratégie oblige
à modifier `HashCrackerFactory`, ce qui viole ce principe. C'est précisément
la limitation que le mini-projet suivant se propose de corriger.
