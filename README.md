# TechniqueIA



## Getting started

To make it easy for you to get started with GitLab, here's a list of recommended next steps.

Already a pro? Just edit this README.md and make it your own. Want to make it easy? [Use the template at the bottom](#editing-this-readme)!

## Add your files

* [Create](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#create-a-file) or [upload](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#upload-a-file) files
* [Add files using the command line](https://docs.gitlab.com/topics/git/add_files/#add-files-to-a-git-repository) or push an existing Git repository with the following command:

```
cd existing_repo
git remote add origin https://forge.univ-lyon1.fr/p2108197/techniqueia.git
git branch -M main
git push -uf origin main
```

## Integrate with your tools

* [Set up project integrations](https://forge.univ-lyon1.fr/p2108197/techniqueia/-/settings/integrations)

## Collaborate with your team

* [Invite team members and collaborators](https://docs.gitlab.com/ee/user/project/members/)
* [Create a new merge request](https://docs.gitlab.com/ee/user/project/merge_requests/creating_merge_requests.html)
* [Automatically close issues from merge requests](https://docs.gitlab.com/ee/user/project/issues/managing_issues.html#closing-issues-automatically)
* [Enable merge request approvals](https://docs.gitlab.com/ee/user/project/merge_requests/approvals/)
* [Set auto-merge](https://docs.gitlab.com/user/project/merge_requests/auto_merge/)

## Test and Deploy

Use the built-in continuous integration in GitLab.

### Tests locaux

Pour verifier rapidement le comportement du projet sans outil supplementaire, compilez puis executez le runner de tests:

```bash
javac *.java
java TestTechniqueIA
```

* [Get started with GitLab CI/CD](https://docs.gitlab.com/ee/ci/quick_start/)
* [Analyze your code for known vulnerabilities with Static Application Security Testing (SAST)](https://docs.gitlab.com/ee/user/application_security/sast/)
* [Deploy to Kubernetes, Amazon EC2, or Amazon ECS using Auto Deploy](https://docs.gitlab.com/ee/topics/autodevops/requirements.html)
* [Use pull-based deployments for improved Kubernetes management](https://docs.gitlab.com/ee/user/clusters/agent/)
* [Set up protected environments](https://docs.gitlab.com/ee/ci/environments/protected_environments.html)

# TechniqueIA

Projet Java de simulation multi-agents pour la negociation et la formation de coalitions.

## Contenu

Le projet contient deux parties principales :

- une negociation entre un acheteur et un fournisseur
- une formation de coalitions avec deux strategies, `IDP` et `IP`

Les classes principales sont :

- [Main.java](Main.java)
- [SessionNegociation.java](SessionNegociation.java)
- [AgentCoordinateurCoalition.java](AgentCoordinateurCoalition.java)
- [AlgorithmeCoalition.java](AlgorithmeCoalition.java)

## Lancer le projet

Le projet ne depend d'aucune bibliotheque externe. Il suffit de compiler puis d'executer :

```bash
javac *.java
java Main
```

## Ce que fait la partie coalitions

La classe [AgentCoordinateurCoalition.java](AgentCoordinateurCoalition.java) cherche la meilleure partition possible a partir des valeurs que tu fournis avec `ajouterValeurCoalition(...)`.

### (a) Algorithme de couplage

L'algorithme de type couplage fonctionne en mode competitif, sans partage d'information global. L'idee est de partir d'agents isoles, de former d'abord des paires de taille 2, puis de fusionner progressivement les sous-structures tant que la fusion apporte un gain interessant.

Dans cette logique :

- chaque acheteur calcule d'abord son interet individuel
- deux acheteurs forment une paire si leur regroupement est meilleur que leur etat separe
- chaque coalition choisit un leader
- ensuite, ce sont les leaders qui negocient entre eux pour fusionner les groupes

La valeur d'une coalition ne doit pas etre calculee uniquement comme la somme des budgets. Sinon, `250 + 250` et `1 + 499` donneraient la meme valeur alors que l'equilibre des budgets est tres different. Il faut donc tenir compte :

- du service
- de la compagnie
- d'un coefficient aleatoire pour simuler une valeur non deterministe
- d'un coefficient d'equilibre pour penaliser les coalitions trop desequilibrees

Une formule simple peut etre :

```text
valeur = budgetTotal × coeffService × coeffCompagnie × coeffAleatoire × coeffEquilibre
```

avec par exemple :

- `coeffAleatoire` dans `[0.8, 1.2]`
- `coeffEquilibre = budgetMin / budgetMoyen`

Exemple d'implementation simple en Java :

```java
import java.util.*;

class Acheteur {
	String nom;
	String service;
	String compagnie;
	double budget;

	Acheteur(String nom, String service, String compagnie, double budget) {
		this.nom = nom;
		this.service = service;
		this.compagnie = compagnie;
		this.budget = budget;
	}
}

class Coalition {
	List<Acheteur> membres;
	Acheteur leader;

	Coalition(Acheteur acheteur) {
		this.membres = new ArrayList<>();
		this.membres.add(acheteur);
		this.leader = acheteur;
	}

	Coalition(List<Acheteur> membres) {
		this.membres = new ArrayList<>(membres);
		this.leader = choisirLeader();
	}

	private Acheteur choisirLeader() {
		Acheteur meilleur = membres.get(0);
		for (Acheteur acheteur : membres) {
			if (acheteur.budget > meilleur.budget) {
				meilleur = acheteur;
			}
		}
		return meilleur;
	}

	Coalition fusionner(Coalition autre) {
		List<Acheteur> nouveauxMembres = new ArrayList<>(membres);
		nouveauxMembres.addAll(autre.membres);
		return new Coalition(nouveauxMembres);
	}
}

class EvaluateurCoalition {
	static double calculerValeur(Coalition coalition) {
		double budgetTotal = 0;
		double budgetMin = Double.MAX_VALUE;

		for (Acheteur acheteur : coalition.membres) {
			budgetTotal += acheteur.budget;
			budgetMin = Math.min(budgetMin, acheteur.budget);
		}

		double budgetMoyen = budgetTotal / coalition.membres.size();
		double coeffEquilibre = budgetMin / budgetMoyen;
		double coeffAleatoire = 0.8 + Math.random() * 0.4;

		return budgetTotal * coeffEquilibre * coeffAleatoire;
	}
}

class AlgorithmeCouplage {
	static List<Coalition> formerCoalitions(List<Acheteur> acheteurs, int tailleMax) {
		List<Coalition> coalitions = new ArrayList<>();

		for (Acheteur acheteur : acheteurs) {
			coalitions.add(new Coalition(acheteur));
		}

		boolean fusionPossible = true;
		while (fusionPossible) {
			fusionPossible = false;
			Coalition meilleureC1 = null;
			Coalition meilleureC2 = null;
			double meilleurGain = 0;

			for (int i = 0; i < coalitions.size(); i++) {
				for (int j = i + 1; j < coalitions.size(); j++) {
					Coalition c1 = coalitions.get(i);
					Coalition c2 = coalitions.get(j);

					if (c1.membres.size() + c2.membres.size() > tailleMax) {
						continue;
					}

					double valeurAvant = EvaluateurCoalition.calculerValeur(c1)
							+ EvaluateurCoalition.calculerValeur(c2);
					Coalition fusion = c1.fusionner(c2);
					double valeurApres = EvaluateurCoalition.calculerValeur(fusion);
					double gain = valeurApres - valeurAvant;

					if (gain > meilleurGain) {
						meilleurGain = gain;
						meilleureC1 = c1;
						meilleureC2 = c2;
					}
				}
			}

			if (meilleureC1 != null && meilleureC2 != null) {
				coalitions.remove(meilleureC1);
				coalitions.remove(meilleureC2);
				coalitions.add(meilleureC1.fusionner(meilleureC2));
				fusionPossible = true;
			}
		}

		return coalitions;
	}
}
```

Cette approche illustre bien un comportement competitif et local: on forme des groupes de 2, puis les leaders discutent pour fusionner les coalitions si la fusion ameliore la structure globale, sans chercher a repartir finement les gains.

### IDP

`IDP` veut dire *Improved Dynamic Programming*.

L'idee est de couper le probleme en sous-problemes plus petits, puis de reutiliser les resultats deja calcules. Au lieu de refaire plusieurs fois les memes calculs, on memorise la meilleure solution pour chaque sous-ensemble d'agents.

En pratique, dans ce projet, `IDP` :

- parcourt les sous-ensembles d'agents
- teste les coalitions possibles pour le sous-ensemble courant
- garde la meilleure partition trouvee
- reutilise les resultats precedents grace a la memoization

L'avantage est de reduire beaucoup le nombre de recalculs par rapport a une recherche brute.

### IP

`IP` veut dire *Integer Partition*.

L'idee est de raisonner par formes de partitions, donc par tailles de coalitions. On ne regarde pas seulement une coalition isolee, mais des regroupements possibles d'agents, puis on elimine les groupes qui ne peuvent pas battre la meilleure solution deja trouvee.

En pratique, dans ce projet, `IP` :

- calcule une borne superieure a partir des meilleures valeurs connues par taille de coalition
- explore d'abord les partitions les plus prometteuses
- ignore les branches dont la borne maximale reste inferieure a la meilleure solution actuelle

L'avantage est de couper plus vite les cas inutiles quand on sait qu'ils ne peuvent pas faire mieux.

### Difference simple entre les deux

- `IDP` memorise les sous-problemes deja resolus
- `IP` elimine les sous-espaces qui ne peuvent pas battre la meilleure solution courante

Dans certaines versions du cours, on combine les deux idees dans `ODP-IP` : `IDP` pour reutiliser les calculs, et `IP` pour trier et elaguer les sous-espaces.

Dans [Main.java](Main.java), tu as des exemples preconfigures avec 3, 4 et 5 agents pour comparer les deux approches.

## Ajouter ou modifier des valeurs

Pour definir un scenario, il faut :

1. creer les agents
2. les ajouter au coordinateur avec `ajouterAgent(...)`
3. renseigner la valeur de chaque coalition avec `ajouterValeurCoalition(...)`
4. lancer `formerCoalitions(AlgorithmeCoalition.IDP)` ou `formerCoalitions(AlgorithmeCoalition.IP)`

Exemple :

```java
coordinateur.ajouterValeurCoalition(Set.of(f1, f2), 70);
coordinateur.ajouterValeurCoalition(Set.of(f3), 30);
coordinateur.formerCoalitions(AlgorithmeCoalition.IDP);
```

## Remarques

- Le projet est fait pour un petit nombre d'agents, comme dans les exemples du cours.
- Plus le nombre d'agents augmente, plus l'espace de recherche devient grand.

## Détails techniques et stratégies

**But :** décrire précisément les stratégies implémentées et la logique des composants principaux.

- **Négociation (acheteur / fournisseur) :** la négociation est implémentée principalement par : [StrategieNegociation.java](StrategieNegociation.java), [AgentAcheteur.java](AgentAcheteur.java), [AgentFournisseur.java](AgentFournisseur.java) et [SessionNegociation.java](SessionNegociation.java).

	- **StrategieNegociation :** (paramètres) `pourcentagePremiereOffre` et `hausseMaxParTour`. La stratégie définit :
		- `calculerPremiereOffre(Contrainte)` : première offre = arrondi(budgetMax * pourcentagePremiereOffre) (borne entre 1 et budgetMax).
		- `calculerOffreSuivante(offreCourante, contreOffre, Contrainte)` : augmente l'offre de l'acheteur progressivement, limitée par `hausseMaxParTour` (on calcule une hausse maximale relative à l'offre courante puis on choisit le minimum entre la contre-offre et cette borne, sans dépasser `budgetMax`).

	- **Comportement de l'acheteur (AgentAcheteur) :**
		- Crée la première offre via `creerPremiereOffre()` en utilisant `StrategieNegociation`.
		- Réagit aux messages reçus : accepte ou refuse si contraintes atteintes, sinon calcule une nouvelle offre via la stratégie.
		- Respecte la limite `maxSoumissions` issue de `Contrainte`.
		- Cycle d'exécution : `raisonner()` (lire message), `decider()` (calculer action), `appliquer()` (préparer offre), `communiquer()` (envoyer message).

	- **Comportement du fournisseur (AgentFournisseur) :**
		- Propose initialement `prixAffiche` en réponse à une demande d'info.
		- `evaluerOffre(montant)` : accepte si montant >= `prixMinimal`, sinon renvoie `CONTRE_OFFRE`.
		- `calculerContreOffre(offreAcheteur)` : génère une contre-offre diminuant progressivement la réclame initiale, en gardant une marge et en assurant un plancher lié à `prixMinimal` et à `offreAcheteur + 20`.
		- Suit le même cycle d'agent (raisonner/decider/appliquer/communiquer).

	- **SessionNegociation :** orchestre la boucle de négociation entre un `AgentAcheteur` et un `AgentFournisseur` : impression des tours, gestion d'un nombre maximal de cycles (ex. 20), affichage du résultat (accord ou échec). Voir [SessionNegociation.java](SessionNegociation.java).

- **Messages :** type énuméré dans [Message.java](Message.java) : `DEMANDE_INFO`, `OFFRE`, `CONTRE_OFFRE`, `ACCEPTER`, `REFUSER`. Les agents s'envoient des messages par `envoyer(destinataire, type, contenu)`.

- **Contraintes et préférences :**
	- [Contrainte.java](Contrainte.java) : `budgetMax`, `dateLimiteAchat`, `maxSoumissions` (contrôle du nombre d'offres d'un acheteur).
	- [Preference.java](Preference.java) : compagnies préférées / refusées (utilisées potentiellement pour heuristiques de sélection, même si le code courant n'utilise pas intensivement ces préférences dans la négociation basique).

- **Coalitions et algorithmes :** la deuxième partie traite de la formation de coalitions. Les composants clés sont : [AgentCoordinateurCoalition.java](AgentCoordinateurCoalition.java), [AlgorithmeCouplage.java](AlgorithmeCouplage.java) et l'enum [AlgorithmeCoalition.java](AlgorithmeCoalition.java).

	- **Algorithme de couplage / fusion (AlgorithmeCouplage) :**
		- Approche gloutonne : on commence par des coalitions unitaires, on calcule pour chaque paire le gain obtenu en fusionnant, on effectue la meilleure fusion si elle a un gain positif, et on répète jusqu'à stabilisation.
		- Une coalition calcule un taux de réduction (`getTauxReduction`) en fonction de sa taille, homogénéité de service et compagnie (bonus) et plafonne la réduction maximale (ex. 35%).
		- `EvaluateurCoalition.calculerValeur` combine : montant de la réduction, coefficient d'équilibre (`budgetMin / budgetMoyen`), coefficient de taille, coeffService, coeffCompagnie et un `coeffAleatoire` pseudo-aléatoire dérivé d'une signature pour ajouter de la diversité.

	- **AgentCoordinateurCoalition : IDP vs IP**
		- `IDP` (Improved Dynamic Programming) : méthode par programmation dynamique avec mémoization sur les sous-ensembles (représentés par masques entiers). Explore les sous-ensembles possibles et memoïse les meilleures partitions pour éviter les recomputations. Implémentation : `resoudreIDP(...)`.
		- `IP` (Integer Partition / branch-and-bound par partition taille) : calcule d'abord des bornes par nombre d'agents (`calculerBornesParNombreDAgents()`), trie les coalitions candidates par promesse puis explore en profondeur en élaguant les branches impossibles via une borne supérieure. Implémentation : `resoudreIP(...)` + `rechercherIP(...)`.
		- Les deux algorithmes cherchent la partition optimale (maximiser la somme des valeurs des coalitions). `AgentCoordinateurCoalition` fournit `ajouterValeurCoalition(...)` pour définir la valeur de chaque coalition testable.

- **Complexité et limites :**
	- L'espace des partitions croît très rapidement (nombre de partitions Bell). Les approches IDP et IP visent à rendre la recherche possible pour de petits n (3–6 agents dans les exemples). Pour plus d'agents, la recherche devient coûteuse en temps et mémoire.
	- L'algorithme de couplage glouton est heuristique et peut donner une solution sous-optimale mais évolutive et interprétable.

- **Paramètres importants (à modifier dans Main.java) :**
	- `pourcentagePremiereOffre` (dans `StrategieNegociation`) : influence l'agressivité de la première offre de l'acheteur (valeurs typiques : 0.5–0.9).
	- `hausseMaxParTour` : contrainte de progression par tour pour l'acheteur (ex. 0.05 = +5% max par tour).
	- `prixMinimal`, `prixAffiche` du fournisseur : définissent la position initiale et le plancher vendeur.
	- `maxSoumissions` dans `Contrainte` : nombre maximal d'offres qu'un acheteur peut proposer.

- **Conseils pratiques / tuning :**
	- Pour favoriser des accords rapides : augmenter `pourcentagePremiereOffre` et réduire `prixAffiche` du fournisseur, ou augmenter `hausseMaxParTour`.
	- Pour tester l'élagage IP : fournir des valeurs de coalition variant fortement selon la taille — les bornes seront plus discriminantes.
	- Pour rechercher des comportements stables avec l'algorithme de couplage : répéter les scénarios avec différentes graines (la composante pseudo-aléatoire dépend de `signature().hashCode()`).

## Fichiers clés (repères rapides)

- **Négociation :** [Main.java](Main.java), [SessionNegociation.java](SessionNegociation.java), [StrategieNegociation.java](StrategieNegociation.java), [AgentAcheteur.java](AgentAcheteur.java), [AgentFournisseur.java](AgentFournisseur.java), [Message.java](Message.java), [Contrainte.java](Contrainte.java), [Preference.java](Preference.java), [Offre.java](Offre.java), [Service.java](Service.java).
- **Coalitions / couplage :** [AgentCoordinateurCoalition.java](AgentCoordinateurCoalition.java), [AlgorithmeCoalition.java](AlgorithmeCoalition.java), [AlgorithmeCouplage.java](AlgorithmeCouplage.java).

Si tu veux, je peux :

- Générer une version du README plus technique (exemple de formules, diagrammes, complexité mathématique).
- Ajouter des tests unitaires et des scripts d'exécution pour automatiser les scénarios de `Main.java`.
- Expliquer ligne par ligne une classe précise (par exemple `AgentFournisseur` ou `AgentCoordinateurCoalition`).

Dis-moi ce que tu souhaites en priorité et j'applique la suite.
