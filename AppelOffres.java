import java.util.ArrayList;
import java.util.List;

public class AppelOffres {

    private String nomAcheteur;
    private Preference preference;
    private Contrainte contrainte;
    private StrategieNegociation strategie;
    private List<AgentFournisseur> fournisseurs;

    public AppelOffres(String nomAcheteur, Preference preference, Contrainte contrainte,
                       StrategieNegociation strategie, List<AgentFournisseur> fournisseurs) {
        this.nomAcheteur = nomAcheteur;
        this.preference = preference;
        this.contrainte = contrainte;
        this.strategie = strategie;
        this.fournisseurs = fournisseurs == null ? List.of() : new ArrayList<>(fournisseurs);
    }

    public void lancer() {
        System.out.println("--- " + nomAcheteur + " consulte " + fournisseurs.size() + " fournisseur(s) ---");

        List<ResultatAccord> accords = new ArrayList<>();

        for (AgentFournisseur fournisseur : fournisseurs) {
            AgentAcheteur acheteur = new AgentAcheteur(nomAcheteur, preference, contrainte, strategie);
            SessionNegociation session = new SessionNegociation(acheteur, fournisseur);
            session.lancer();

            if (fournisseur.isAccordConclu()) {
                accords.add(new ResultatAccord(fournisseur.getDernierPrixAccorde(), fournisseur.getService(), fournisseur));
            }
        }

        if (accords.isEmpty()) {
            System.out.println("\n>>> Aucun accord trouve parmi les " + fournisseurs.size() + " fournisseurs consultes.");
            return;
        }

        // choisir le meilleur accord (plus bas prix)
        ResultatAccord meilleur = accords.get(0);
        for (ResultatAccord r : accords) {
            if (r.montant < meilleur.montant) {
                meilleur = r;
            }
        }

        System.out.println();
        System.out.println(">>> Meilleur accord retenu: " + meilleur.montant + " EUR chez " + meilleur.fournisseur.getNom() + " (" + meilleur.service + ")");
    }

    private static class ResultatAccord {
        int montant;
        Service service;
        AgentFournisseur fournisseur;

        ResultatAccord(int montant, Service service, AgentFournisseur fournisseur) {
            this.montant = montant;
            this.service = service;
            this.fournisseur = fournisseur;
        }
    }
}
