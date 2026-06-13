
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AgentCoordinateurCoalition extends Agent {

    private static final int VALEUR_IMPOSSIBLE = Integer.MIN_VALUE / 4;

    private final List<Agent> agents = new ArrayList<>();
    private final Map<Set<Agent>, Integer> valeurs = new HashMap<>();

    public AgentCoordinateurCoalition(String nom) {
        super(nom);
    }

    public void ajouterAgent(Agent agent) {
        if (agent != null && !agents.contains(agent)) {
            agents.add(agent);
        }
    }

    public void ajouterValeurCoalition(Set<Agent> coalition, int valeur) {
        if (coalition == null || coalition.isEmpty()) {
            throw new IllegalArgumentException("Une coalition doit contenir au moins un agent");
        }

        valeurs.put(new HashSet<>(coalition), valeur);
    }

    /**
     * Génère des valeurs aléatoires pour toutes les coalitions non vides
     * parmi les agents déjà ajoutés. Les valeurs sont uniformes entre
     * `min` et `max` inclus.
     */
    public void genererValeursAleatoires(int min, int max) {
        long seed = System.currentTimeMillis();
        genererValeursAleatoires(min, max, seed);
    }

    /**
     * Même que `genererValeursAleatoires(min,max)` mais avec une seed
     * fournie pour rendre la génération reproductible.
     */
    public void genererValeursAleatoires(int min, int max, long seed) {
        if (min > max) {
            throw new IllegalArgumentException("min doit etre <= max");
        }
        if (agents.isEmpty()) {
            throw new IllegalStateException("Aucun agent ajoute pour generer des coalitions");
        }

        valeurs.clear();
        int n = agents.size();
        int maxMask = (1 << n) - 1;
        java.util.Random rnd = new java.util.Random(seed);

        for (int mask = 1; mask <= maxMask; mask++) {
            Set<Agent> coalition = new HashSet<>();
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    coalition.add(agents.get(i));
                }
            }
            int valeur = min + rnd.nextInt(max - min + 1);
            valeurs.put(coalition, valeur);
        }
    }

    public void formerCoalitions(AlgorithmeCoalition algo) {
        if (algo == AlgorithmeCoalition.IDP) {
            executerIDP();
        } else {
            executerIP();
        }
    }

    private void executerIDP() {
        System.out.println("=== IDP ===");

        verifierDonnees();

        ResultatCoalition resultat = resoudreIDP();
        afficherResultat("IDP", resultat);
    }

    private void executerIP() {
        System.out.println("=== IP ===");

        verifierDonnees();

        ResultatCoalition resultat = resoudreIP();
        afficherResultat("IP", resultat);
    }

    private void verifierDonnees() {
        if (agents.isEmpty()) {
            throw new IllegalStateException("Aucun agent n'a ete ajoute");
        }

        if (valeurs.isEmpty()) {
            throw new IllegalStateException("Aucune valeur de coalition n'a ete definie");
        }
    }

    private ResultatCoalition resoudreIDP() {
        Map<Integer, ResultatCoalition> memo = new HashMap<>();
        return resoudreIDP(maskComplet(), memo);
    }

    private ResultatCoalition resoudreIDP(int restant, Map<Integer, ResultatCoalition> memo) {
        if (restant == 0) {
            return new ResultatCoalition(0, new ArrayList<>());
        }

        ResultatCoalition resultatCache = memo.get(restant);
        if (resultatCache != null) {
            return resultatCache;
        }

        int pivot = plusPetitBit(restant);
        ResultatCoalition meilleur = new ResultatCoalition(VALEUR_IMPOSSIBLE, new ArrayList<>());

        for (int sousEnsemble = restant; sousEnsemble > 0; sousEnsemble = (sousEnsemble - 1) & restant) {
            if ((sousEnsemble & pivot) == 0) {
                continue;
            }

            Integer valeurCoalition = valeurCoalition(sousEnsemble);
            if (valeurCoalition == null) {
                continue;
            }

            ResultatCoalition suite = resoudreIDP(restant ^ sousEnsemble, memo);
            if (suite.valeur == VALEUR_IMPOSSIBLE) {
                continue;
            }

            int valeurTotale = valeurCoalition + suite.valeur;
            if (valeurTotale > meilleur.valeur) {
                List<Set<Agent>> partition = new ArrayList<>();
                partition.add(coalitionDepuisMasque(sousEnsemble));
                partition.addAll(suite.partition);
                meilleur = new ResultatCoalition(valeurTotale, partition);
            }
        }

        memo.put(restant, meilleur);
        return meilleur;
    }

    private ResultatCoalition resoudreIP() {
        int[] borneParNombre = calculerBornesParNombreDAgents();
        EtatRecherche etat = new EtatRecherche();
        rechercherIP(maskComplet(), 0, new ArrayList<>(), etat, borneParNombre);

        if (etat.meilleureSolution == null) {
            return new ResultatCoalition(VALEUR_IMPOSSIBLE, new ArrayList<>());
        }

        return etat.meilleureSolution;
    }

    private void rechercherIP(int restant, int valeurCourante, List<Set<Agent>> partitionCourante,
            EtatRecherche etat, int[] borneParNombre) {
        if (restant == 0) {
            if (valeurCourante > etat.meilleureValeur) {
                etat.meilleureValeur = valeurCourante;
                etat.meilleureSolution = new ResultatCoalition(
                        valeurCourante,
                        new ArrayList<>(partitionCourante)
                );
            }
            return;
        }

        int borneRestante = borneParNombre[Integer.bitCount(restant)];
        if (valeurCourante + borneRestante <= etat.meilleureValeur) {
            return;
        }

        int pivot = plusPetitBit(restant);
        List<Integer> candidats = new ArrayList<>();

        for (int sousEnsemble = restant; sousEnsemble > 0; sousEnsemble = (sousEnsemble - 1) & restant) {
            if ((sousEnsemble & pivot) == 0) {
                continue;
            }

            Integer valeurCoalition = valeurCoalition(sousEnsemble);
            if (valeurCoalition == null) {
                continue;
            }

            candidats.add(sousEnsemble);
        }

        candidats.sort(Comparator.comparingInt((Integer masque)
                -> valeurCoalitionOuDefaut(masque) + borneParNombre[Integer.bitCount(restant ^ masque)]
        ).reversed());

        for (Integer coalitionMasque : candidats) {
            partitionCourante.add(coalitionDepuisMasque(coalitionMasque));
            rechercherIP(
                    restant ^ coalitionMasque,
                    valeurCourante + valeurCoalitionOuDefaut(coalitionMasque),
                    partitionCourante,
                    etat,
                    borneParNombre
            );
            partitionCourante.remove(partitionCourante.size() - 1);
        }
    }

    private int[] calculerBornesParNombreDAgents() {
        int nombreAgents = agents.size();
        int[] borne = new int[nombreAgents + 1];

        for (int i = 1; i <= nombreAgents; i++) {
            borne[i] = VALEUR_IMPOSSIBLE;
        }

        Map<Integer, Integer> meilleurParTaille = new HashMap<>();
        for (Map.Entry<Set<Agent>, Integer> entree : valeurs.entrySet()) {
            int taille = entree.getKey().size();
            Integer precedent = meilleurParTaille.get(taille);
            if (precedent == null || entree.getValue() > precedent) {
                meilleurParTaille.put(taille, entree.getValue());
            }
        }

        borne[0] = 0;
        for (int total = 1; total <= nombreAgents; total++) {
            for (int taille = 1; taille <= total; taille++) {
                Integer meilleurDeLaTaille = meilleurParTaille.get(taille);
                if (meilleurDeLaTaille == null || borne[total - taille] == VALEUR_IMPOSSIBLE) {
                    continue;
                }

                int candidat = borne[total - taille] + meilleurDeLaTaille;
                if (candidat > borne[total]) {
                    borne[total] = candidat;
                }
            }
        }

        return borne;
    }

    private void afficherResultat(String nomAlgo, ResultatCoalition resultat) {
        if (resultat == null || resultat.valeur == VALEUR_IMPOSSIBLE) {
            System.out.println("Aucune partition valide trouvee pour " + nomAlgo + ".");
            return;
        }

        System.out.println("Partition optimale " + nomAlgo + " : " + partitionEnTexte(resultat.partition));
        System.out.println("Valeur : " + resultat.valeur);
    }

    private String partitionEnTexte(List<Set<Agent>> partition) {
        List<String> morceaux = new ArrayList<>();

        for (Set<Agent> coalition : partition) {
            morceaux.add(noms(coalition));
        }

        return morceaux.toString();
    }

    private String noms(Set<Agent> coalition) {

        if (coalition == null) {
            return "aucune";
        }

        List<String> liste = new ArrayList<>();

        for (Agent a : coalition) {
            liste.add(a.getNom());
        }

        return liste.toString();
    }

    private Integer valeurCoalition(int masque) {
        return valeurs.get(coalitionDepuisMasque(masque));
    }

    private int valeurCoalitionOuDefaut(int masque) {
        Integer valeur = valeurCoalition(masque);
        return valeur == null ? VALEUR_IMPOSSIBLE : valeur;
    }

    private Set<Agent> coalitionDepuisMasque(int masque) {
        Set<Agent> coalition = new HashSet<>();

        for (int index = 0; index < agents.size(); index++) {
            if ((masque & (1 << index)) != 0) {
                coalition.add(agents.get(index));
            }
        }

        return coalition;
    }

    private int maskComplet() {
        if (agents.size() >= Integer.SIZE - 1) {
            throw new IllegalStateException("Trop d'agents pour cette representation binaire");
        }

        return (1 << agents.size()) - 1;
    }

    private int plusPetitBit(int masque) {
        return masque & -masque;
    }

    private static final class ResultatCoalition {

        private final int valeur;
        private final List<Set<Agent>> partition;

        private ResultatCoalition(int valeur, List<Set<Agent>> partition) {
            this.valeur = valeur;
            this.partition = partition;
        }
    }

    private static final class EtatRecherche {

        private int meilleureValeur = VALEUR_IMPOSSIBLE;
        private ResultatCoalition meilleureSolution;
    }

    @Override
    protected void raisonner() {
    }

    @Override
    protected void decider() {
    }

    @Override
    protected void appliquer() {
    }

    @Override
    protected void communiquer() {
    }
}
