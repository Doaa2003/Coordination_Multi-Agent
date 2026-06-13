# TechniqueIA

### Tests locaux

Simulation Java multi‑agents pour la négociation (acheteurs / fournisseurs)

Prérequis
- Java 8 ou supérieur (Java 11 recommandé).

Compilation et exécution
```bash
javac -d out src/*.java
java -cp out Main
```

Description
Ce projet propose deux composantes principales :

- une simulation de négociation bilatérale entre un `AgentAcheteur` et un ou plusieurs `AgentFournisseur` (orchestrée par `SessionNegociation` et `AppelOffres`),
- des expérimentations de formation de coalitions entre agents via `AgentCoordinateurCoalition` (algorithmes `IDP` et `IP`) et une heuristique de couplage (`AlgorithmeCouplage`).

Génération de valeurs de coalition
`AgentCoordinateurCoalition` propose deux méthodes utilitaires pour remplir la table des valeurs de coalition :

- `genererValeursAleatoires(int min, int max)` : génère des valeurs entières uniformes dans l'intervalle [min, max] en utilisant la date/heure courante comme graine (seed).
- `genererValeursAleatoires(int min, int max, long seed)` : même comportement mais reproductible si vous fournissez une `seed` explicite.

Exemple d'utilisation (à placer dans `Main` ou un test) :

```java
AgentCoordinateurCoalition coordinateur = new AgentCoordinateurCoalition("Coordinateur");
// ajouter les agents au coordinateur
coordinateur.genererValeursAleatoires(10, 100);          // valeurs entre 10 et 100, seed automatique
// ou pour reproductibilite
coordinateur.genererValeursAleatoires(10, 100, 42L);     // seed = 42
coordinateur.formerCoalitions(AlgorithmeCoalition.IDP);
```

Structure du projet

- `Main.java` : scénarios de démonstration (appel d'offres, sessions de négociation, tests de coalitions).
- `SessionNegociation.java` : orchestration d'une session acheteur ↔ fournisseur.
- `AppelOffres.java` : wrapper pour interroger plusieurs fournisseurs et retenir la meilleure offre avant négociation.
- `Agent.java`, `AgentAcheteur.java`, `AgentFournisseur.java` : implémentation du cycle agent (raisonner / décider / appliquer / communiquer).
- `Message.java`, `Offre.java`, `Service.java`, `Contrainte.java`, `Preference.java`, `StrategieNegociation.java` : classes utilitaires pour la négociation.
- `AgentCoordinateurCoalition.java`, `AlgorithmeCoalition.java`, `AlgorithmeCouplage.java` : parties coalition et algorithmes de recherche.