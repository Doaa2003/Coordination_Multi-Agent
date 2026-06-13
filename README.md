# TP1 - Coordination Multi-Agent

Simulation Java d'un système multi-agent appliqué à la négociation de
services de voyage et à la formation de coalitions entre acheteurs.

## Objectifs

Le projet traite deux parties :

- la négociation entre un acheteur et un ou plusieurs fournisseurs ;
- la formation de coalitions d'acheteurs avec le couplage glouton, IDP et IP.

## Compilation et exécution

Prérequis : Java 17 ou une version supérieure.

```bash
javac -d out src/*.java
java -cp out Main
```

## Architecture

- `Agent` définit le cycle : raisonner, décider, appliquer et communiquer.
- `AgentAcheteur` contient les préférences, contraintes et stratégies de
  l'acheteur.
- `AgentFournisseur` propose un service et gère les offres et contre-offres.
- `Service` décrit le trajet, la compagnie, la date du vol et une éventuelle
  date limite de vente.
- `Message` représente les échanges entre agents.
- `SessionNegociation` orchestre une négociation.
- `AppelOffres` consulte plusieurs fournisseurs.
- `AlgorithmeCouplage` forme progressivement des coalitions d'acheteurs.
- `AgentCoordinateurCoalition` exécute les algorithmes IDP et IP.
- `Main` contient les différents scénarios exécutables.

## Négociation

### Contraintes de l'acheteur

L'acheteur possède :

- un budget maximal ;
- une date limite d'achat ;
- un nombre maximal de soumissions ;
- des compagnies préférées ou refusées ;
- un pourcentage pour sa première offre ;
- une hausse maximale entre deux offres.

La première offre est calculée ainsi :

```text
offreInitiale = min(pourcentage * budgetMax, prixAffiche)
```

Cette règle empêche l'acheteur de proposer spontanément un montant supérieur
au prix annoncé par le fournisseur.

### Contraintes du fournisseur

Le fournisseur possède :

- un prix affiché ;
- un prix minimal ;
- un service ;
- une éventuelle date limite de vente.

Si la date limite de vente est dépassée, le fournisseur refuse la demande sans
proposer de prix. Lorsqu'aucune date n'est renseignée, cette contrainte n'est
pas appliquée.

Une offre supérieure ou égale au prix minimal est acceptée. Sinon, le
fournisseur produit une contre-offre qui diminue progressivement sans passer
sous ce minimum.

### Déroulement

1. La date limite d'achat est vérifiée.
2. L'acheteur envoie `DEMANDE_INFO` aux fournisseurs.
3. Chaque fournisseur vérifie sa date de vente, le service demandé et la liste
   des compagnies refusées.
4. Les fournisseurs compatibles répondent avec leur prix affiché.
5. L'acheteur privilégie une compagnie préférée puis, à préférence égale,
   sélectionne l'offre la moins chère.
6. La négociation continue avec ce fournisseur.
7. Les agents échangent `OFFRE`, `CONTRE_OFFRE`, `ACCEPTER` ou `REFUSER`.
8. La session se termine par un accord ou par l'atteinte d'une contrainte.

Les scénarios sont réellement exécutés : les agents sont instanciés, reçoivent
des messages et prennent leurs décisions pendant leur cycle.

## Scénarios testés

| Scénario | Résultat attendu |
|---|---|
| Trois fournisseurs | Sélection de la meilleure offre puis accord |
| Compagnie refusée | Fournisseur placé sur liste noire écarté |
| Budget insuffisant | Fin sans accord |
| Service incompatible | Refus du fournisseur |
| Date limite d'achat dépassée | Session annulée |
| Date limite de vente dépassée | Fournisseur expiré écarté |
| Un fournisseur expiré parmi plusieurs | Les fournisseurs valides restent consultés |

## Formation de coalitions

Les trois méthodes sont appliquées à des acheteurs, ce qui permet de comparer
les résultats dans un même contexte.

### Couplage glouton

Chaque acheteur commence dans une coalition individuelle. À chaque étape, les
deux coalitions apportant le meilleur gain marginal sont fusionnées :

```text
gain(C1, C2) = valeur(C1 union C2) - valeur(C1) - valeur(C2)
```

L'algorithme s'arrête lorsqu'aucune fusion n'apporte de gain positif. Cette
méthode est simple et progressive, mais elle ne garantit pas l'optimum global.

### IDP

IDP utilise la programmation dynamique et la mémoïsation. Les ensembles
d'agents sont représentés par des masques binaires afin d'éviter de recalculer
plusieurs fois les mêmes sous-problèmes.

### IP

IP explore les partitions en profondeur. Une borne supérieure fondée sur les
meilleures valeurs disponibles par taille de coalition permet d'élaguer les
branches qui ne peuvent plus améliorer la meilleure solution connue.

### Valeurs et résultats

Les valeurs `v(S)` sont définies dans les scénarios, conformément à l'énoncé
qui suppose la fonction de valeur connue. IDP et IP cherchent la partition qui
maximise la somme des valeurs des coalitions.

| Nombre d'acheteurs | Valeur IDP | Valeur IP |
|---:|---:|---:|
| 3 | 100 | 100 |
| 4 | 150 | 150 |
| 5 | 206 | 206 |

IDP et IP obtiennent la même valeur optimale. Lorsque plusieurs partitions
atteignent cette valeur, ils peuvent retourner des partitions différentes,
mais toutes sont optimales.

## Analyse

Le nombre de coalitions et de partitions possibles augmente rapidement avec
le nombre d'agents. IDP limite les recalculs grâce à la mémoïsation, tandis
qu'IP réduit l'espace parcouru grâce à l'élagage. Le couplage glouton est plus
direct, mais peut manquer la meilleure solution globale.

Les résultats montrent également qu'une coalition unique n'est pas toujours
la meilleure structure : plusieurs petites coalitions et des acheteurs isolés
peuvent produire une valeur totale supérieure.
