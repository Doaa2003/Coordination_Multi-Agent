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

- une phase de recherche ou l'acheteur exprime son besoin, les vendeurs font des offres, puis l'acheteur choisit un vendeur avant la negociation
- une formation de coalitions avec deux strategies, `IDP` et `IP`

Les classes principales sont :

- [Main.java](Main.java)
- [SessionNegociation.java](SessionNegociation.java)
- [AgentCoordinateurCoalition.java](AgentCoordinateurCoalition.java)
- [AlgorithmeCoalition.java](AlgorithmeCoalition.java)

## Lancer le projet

			coalitions.add(new Coalition(acheteur));
# TechniqueIA

Petit projet Java de simulation multi-agents pour la négociation et la formation de coalitions.

Résumé rapide des fonctionnalités:
- Flux d'appel d'offres : l'acheteur exprime son besoin (DEMANDE_INFO), les vendeurs répondent (OFFRE), l'acheteur choisit un vendeur, puis une négociation bilatérale a lieu.
- Gestion des préférences : liste noire (`compagniesRefusees`) — les vendeurs listés refusent immédiatement.
- Vérification de compatibilité : les vendeurs refusent si le `Service` (départ/arrivée/date) ne correspond pas.
- Date limite : la session est annulée si la `dateLimiteAchat` est dépassée.
- Affichage amélioré : budget acheteur, prix minimal vendeur et premières offres visibles.

Pré-requis
 - Java 11+ (ou Java 8 si disponible selon l'environnement)

Compiler & Exécuter
```bash
javac *.java
java Main
```

Fichiers importants
- `Main.java` : scénarios d'exécution et démonstrations
- `SessionNegociation.java` : orchestration de la prospection + négociation
- `AgentAcheteur.java`, `AgentFournisseur.java` : comportements agents
- `StrategieNegociation.java`, `Contrainte.java`, `Preference.java`, `Service.java`
- `AgentCoordinateurCoalition.java`, `AlgorithmeCoalition.java`, `AlgorithmeCouplage.java` : partie coalition

Changelog (résumé des nettoyages récents)
- Suppression d'une déclaration inutile dans `Main.java`.
- Ajout d'un orchestrateur `AppelOffres` pour exécuter les sessions par fournisseur et afficher le meilleur accord.
- Corrections du protocole : première offre envoyée par l'acheteur via son cycle, prise en compte des `ACCEPTER` côté acheteur et affichage immédiat des offres.
- Robustesse : prise en compte des compagnies refusées et de la date limite.

Si tu veux, je peux aussi : ajouter des tests unitaires, rendre les logs plus structurés (JSON), ou fournir des scripts `run.sh` et `build.sh`.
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
