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

Note importante : Dans les scénarios fournis (fichiers `Main.java` et `AlgorithmeCouplage`), les coalitions sont démontrées sur des `AgentAcheteur` (acheteurs). Si vous préférez former des coalitions entre vendeurs, remplacez les instances `AgentAcheteur` par des `AgentFournisseur` lorsque vous ajoutez les agents au `AgentCoordinateurCoalition`.

Génération de valeurs de coalition
`AgentCoordinateurCoalition` propose deux méthodes utilitaires pour remplir la table des valeurs de coalition :

- `genererValeursAleatoires(int min, int max)` : génère des valeurs entières uniformes dans l'intervalle [min, max] en utilisant la date/heure courante comme graine (seed).
- `genererValeursAleatoires(int min, int max, long seed)` : même comportement mais reproductible si vous fournissez une `seed` explicite.

Exemple d'utilisation (à placer dans `Main` ou un test) :

```java
AgentCoordinateurCoalition coordinateur = new AgentCoordinateurCoalition("Coordinateur");
// ajouter les agents au coordinateur
// exemple: ajouter des acheteurs (exemples du projet utilisent des `AgentAcheteur`)
// coordinateur.ajouterAgent(new AgentAcheteur("A1", new Preference(List.of(), List.of()), new Contrainte(600, "2026-12-31", 5), new StrategieNegociation(0.75, 0.10)));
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






=== Scenario 1: appel d'offres - 3 fournisseurs pour Lyon->Rome ===
--- Alice consulte 3 fournisseur(s) ---
Debut session pour service: S-A [Lyon -> Rome, date=2026-12-15]
Besoin acheteur: Lyon -> Rome, date=2026-12-15
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Vendeur propose: 700 EUR
Vendeur propose: 680 EUR
Vendeur propose: 660 EUR
Offres recues: 
- CompagnieAlpha (prix min=480 EUR) propose 700 EUR
- CompagnieBeta (prix min=520 EUR) propose 680 EUR
- CompagnieGamma (prix min=560 EUR) propose 660 EUR
Vendeur choisi: CompagnieGamma (prix min=560 EUR) avec une offre initiale de 660 EUR
Offre acheteur: 488 EUR au tour 1
Vendeur contre-propose: 635 EUR
Offre acheteur: 537 EUR au tour 2
Vendeur contre-propose: 617 EUR
Offre acheteur: 591 EUR au tour 3
Vendeur accepte a: 591 EUR
Accord: 591 EUR

>>> Meilleur accord retenu: 591 EUR chez CompagnieGamma (S-G [compagnie=CompagnieGamma, Lyon -> Rome, date=2026-12-15])

=== Scenario 2: appel d'offres - une compagnie sur liste noire ===
--- Bob consulte 2 fournisseur(s) ---
Debut session pour service: S-Bad [Paris -> Berlin, date=2026-12-18]
Besoin acheteur: Paris -> Berlin, date=2026-12-18
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Paris;arrivee=Berlin;dateVol=2026-12-18;compagniesRefusees=CompagnieBad]
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Paris;arrivee=Berlin;dateVol=2026-12-18;compagniesRefusees=CompagnieBad]
Vendeur refuse
Vendeur propose: 560 EUR
Offres recues: 
- CompagnieBonne (prix min=400 EUR) propose 560 EUR
Vendeur choisi: CompagnieBonne (prix min=400 EUR) avec une offre initiale de 560 EUR
Offre acheteur: 525 EUR au tour 1
Vendeur accepte a: 525 EUR
Accord: 525 EUR

>>> Meilleur accord retenu: 525 EUR chez CompagnieBonne (S-Good [compagnie=CompagnieBonne, Paris -> Berlin, date=2026-12-18])

=== Scenario 3: appel d'offres - budget trop bas pour tous ===
--- Chloe consulte 2 fournisseur(s) ---
Debut session pour service: S-P [Nice -> Madrid, date=2026-12-20]
Besoin acheteur: Nice -> Madrid, date=2026-12-20
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Nice;arrivee=Madrid;dateVol=2026-12-20]
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Nice;arrivee=Madrid;dateVol=2026-12-20]
Vendeur propose: 820 EUR
Vendeur propose: 750 EUR
Offres recues: 
- CompagniePremium (prix min=600 EUR) propose 820 EUR
- CompagnieLow (prix min=550 EUR) propose 750 EUR
Vendeur choisi: CompagnieLow (prix min=550 EUR) avec une offre initiale de 750 EUR
Offre acheteur: 338 EUR au tour 1
Vendeur contre-propose: 700 EUR
Offre acheteur: 366 EUR au tour 2
Vendeur contre-propose: 663 EUR
Offre acheteur: 396 EUR au tour 3
Vendeur contre-propose: 635 EUR
Offre acheteur: 428 EUR au tour 4
Vendeur contre-propose: 614 EUR
Offre acheteur: 450 EUR au tour 5
Vendeur contre-propose: 598 EUR
Negociation terminee sans accord.

>>> Aucun accord avec CompagnieLow, on essaie le fournisseur suivant.
Debut session pour service: S-P [Nice -> Madrid, date=2026-12-20]
Besoin acheteur: Nice -> Madrid, date=2026-12-20
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Nice;arrivee=Madrid;dateVol=2026-12-20]
Vendeur propose: 820 EUR
Offres recues: 
- CompagniePremium (prix min=600 EUR) propose 820 EUR
Vendeur choisi: CompagniePremium (prix min=600 EUR) avec une offre initiale de 820 EUR
Offre acheteur: 338 EUR au tour 1
Vendeur contre-propose: 765 EUR
Offre acheteur: 366 EUR au tour 2
Vendeur contre-propose: 724 EUR
Offre acheteur: 396 EUR au tour 3
Vendeur contre-propose: 693 EUR
Offre acheteur: 428 EUR au tour 4
Vendeur contre-propose: 670 EUR
Offre acheteur: 450 EUR au tour 5
Vendeur contre-propose: 653 EUR
Negociation terminee sans accord.

>>> Aucun accord avec CompagniePremium, on essaie le fournisseur suivant.

>>> Aucun accord trouve parmi les 2 fournisseurs consultes.

=== Scenario 4: service incompatible ===
Debut session pour service: REQ-Incompat [Paris -> Madrid, date=2026-12-20]
Besoin acheteur: Paris -> Madrid, date=2026-12-20
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-11-30;depart=Paris;arrivee=Madrid;dateVol=2026-12-20]
Vendeur refuse
Aucun fournisseur n'a propose d'offre exploitable (refus explicite recu).

=== Scenario 5: date limite d'achat depassee ===
Debut session pour service: S-Date [Paris -> Berlin, date=2026-12-30]
Besoin acheteur: Paris -> Berlin, date=2026-12-30
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Negociation annulee: date limite d'achat depassee (2025-01-01).

=== Test: date limite de vente pour fournisseur ===
-- Session avec fournisseur qui a dépassé sa date limite de vente --
Debut session pour service: S-Passe [Lyon -> Rome, date=2026-12-15]
Besoin acheteur: Lyon -> Rome, date=2026-12-15
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-12-31;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Vendeur refuse
Aucun fournisseur n'a propose d'offre exploitable (refus explicite recu).

-- Session avec fournisseur dont la date limite de vente est valide --
Debut session pour service: S-Ok [Lyon -> Rome, date=2026-12-15]
Besoin acheteur: Lyon -> Rome, date=2026-12-15
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-12-31;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Vendeur propose: 500 EUR
Offres recues: 
- VendeurOk (prix min=300 EUR) propose 500 EUR
Vendeur choisi: VendeurOk (prix min=300 EUR) avec une offre initiale de 500 EUR
Offre acheteur: 750 EUR au tour 1
Vendeur accepte a: 750 EUR
Accord: 750 EUR

=== Test: un fournisseur qui a dépassé sa date limite parmi plusieurs ===
--- ClientMulti consulte 3 fournisseur(s) ---
Debut session pour service: S-Exp [Lyon -> Rome, date=2026-12-15]
Besoin acheteur: Lyon -> Rome, date=2026-12-15
Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.
Pourcentage fixe premiere offre acheteur: 75%
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-12-31;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-12-31;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Acheteur envoie DEMANDE_INFO: [dateLimite=2026-12-31;depart=Lyon;arrivee=Rome;dateVol=2026-12-15]
Vendeur refuse
Vendeur propose: 520 EUR
Vendeur propose: 550 EUR
Offres recues: 
- FournOk1 (prix min=320 EUR) propose 520 EUR
- FournOk2 (prix min=350 EUR) propose 550 EUR
Vendeur choisi: FournOk1 (prix min=320 EUR) avec une offre initiale de 520 EUR
Offre acheteur: 600 EUR au tour 1
Vendeur accepte a: 600 EUR
Accord: 600 EUR

>>> Meilleur accord retenu: 600 EUR chez FournOk1 (S-Ok1 [compagnie=OkCo1, Lyon -> Rome, date=2026-12-15, dateLimiteVente=2026-12-01])

=== Exemple coalition (partie a): couplage / fusion ===
But: former des paires puis fusionner si la coalition obtient une reduction.
--- Cas 1: groupe homogène ---
Fusion: [A4] | leader=A4 + [A5] | leader=A5 => [A4, A5] | leader=A5 | reduction=16.0%
Fusion: [A3] | leader=A3 + [A4, A5] | leader=A5 => [A3, A4, A5] | leader=A5 | reduction=20.0%
Fusion: [A1] | leader=A1 + [A3, A4, A5] | leader=A5 => [A1, A3, A4, A5] | leader=A5 | reduction=24.0%
Fusion: [A2] | leader=A2 + [A1, A3, A4, A5] | leader=A5 => [A1, A2, A3, A4, A5] | leader=A5 | reduction=28.0%
Coalition [A1, A2, A3, A4, A5] | leader=A5 -> total=1570.00 | reduction=28.0% | apres remise=1130.40
--- Cas 2: groupe mixte ---
Fusion: [B2] | leader=B2 + [B3] | leader=B3 => [B2, B3] | leader=B2 | reduction=13.0%
Fusion: [B4] | leader=B4 + [B2, B3] | leader=B2 => [B2, B3, B4] | leader=B4 | reduction=12.0%
Fusion: [B1] | leader=B1 + [B2, B3, B4] | leader=B4 => [B1, B2, B3, B4] | leader=B4 | reduction=16.0%
Coalition [B1, B2, B3, B4] | leader=B4 -> total=980.00 | reduction=16.0% | apres remise=823.20
--- Cas 3: petite coalition ---
Fusion: [C1] | leader=C1 + [C2] | leader=C2 => [C1, C2] | leader=C2 | reduction=16.0%
Fusion: [C3] | leader=C3 + [C1, C2] | leader=C2 => [C1, C2, C3] | leader=C3 | reduction=17.0%
Coalition [C1, C2, C3] | leader=C3 -> total=400.00 | reduction=17.0% | apres remise=332.00

=== Exemple coalition simple: 3 agents ===
But: comparer IDP et IP sur une petite structure facile a lire.
=== IDP ===
Partition optimale IDP : [[A3, A1], [A2]]
Valeur : 100

=== IP ===
Partition optimale IP : [[A2, A1], [A3]]
Valeur : 100
Lecture: le programme teste les coalitions possibles et garde la meilleure partition.

=== Exemple coalition: 4 agents ===
But: montrer qu'une coalition peut etre une paire, puis une fusion plus grande si la valeur est meilleure.
=== IDP ===
Partition optimale IDP : [[A3, A1], [A2], [A4]]
Valeur : 150

=== IP ===
Partition optimale IP : [[A2, A1], [A3], [A4]]
Valeur : 150
Lecture: si une fusion de sous-structures augmente la valeur, elle est conservee.

=== Exemple coalition: 5 agents ===
But: voir un cas un peu plus riche, avec davantage de partitions possibles.
=== IDP ===
Partition optimale IDP : [[A1, A2], [A3, A5], [A4]]
Valeur : 206

=== IP ===
Partition optimale IP : [[A1, A2], [A3, A5], [A4]]
Valeur : 206
Lecture: plus il y a d'agents, plus il y a de partitions a tester.
((venv) ) samadi@samadi:~/Nextcloud/technique_dia/projet/techniqueia$ 