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

        List<AgentFournisseur> candidatsRestants = new ArrayList<>(fournisseurs);

        while (!candidatsRestants.isEmpty()) {
            AgentAcheteur acheteur = new AgentAcheteur(nomAcheteur, preference, contrainte, strategie);
            SessionNegociation session = new SessionNegociation(acheteur, candidatsRestants);
            session.lancer();

            AgentFournisseur vendeurChoisi = acheteur.getVendeurChoisi();
            if (vendeurChoisi == null) {
                System.out.println("\n>>> Aucun accord trouve parmi les " + fournisseurs.size() + " fournisseurs consultes.");
                return;
            }

            if (vendeurChoisi.isAccordConclu()) {
                System.out.println();
                System.out.println(">>> Meilleur accord retenu: " + vendeurChoisi.getDernierPrixAccorde() + " EUR chez " + vendeurChoisi.getNom() + " (" + vendeurChoisi.getService() + ")");
                return;
            }

            System.out.println();
            System.out.println(">>> Aucun accord avec " + vendeurChoisi.getNom() + ", on essaie le fournisseur suivant.");
            candidatsRestants.remove(vendeurChoisi);
        }

        System.out.println("\n>>> Aucun accord trouve parmi les " + fournisseurs.size() + " fournisseurs consultes.");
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
