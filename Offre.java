public class Offre {

    private AgentAcheteur acheteur;
    private int montant;
    private int tour;

    public Offre(AgentAcheteur acheteur, int montant, int tour) {
        this.acheteur = acheteur;
        this.montant = montant;
        this.tour = tour;
    }

    public AgentAcheteur getAcheteur() {
        return acheteur;
    }

    public int getMontant() {
        return montant;
    }

    public int getTour() {
        return tour;
    }
}
