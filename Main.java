public class Main {

    public static void main(String[] args) {
        Service service = new Service("VOL-TP1", "CompagnieX", "Lyon", "Rome", "2026-12-15");

        AgentFournisseur fournisseur = new AgentFournisseur(
            "Fournisseur-1",
            service,
            500,
            650
        );

        Preference preference = new Preference("CompagnieX");
        Contrainte contrainte = new Contrainte(600, "2026-11-30", 5);
        StrategieNegociation strategie = new StrategieNegociation(450, 0.10);

        AgentAcheteur acheteur = new AgentAcheteur(
            "Acheteur-1",
            preference,
            contrainte,
            strategie
        );

        SessionNegociation session = new SessionNegociation(acheteur, fournisseur);
        session.lancer();
    }
}
