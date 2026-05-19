public class Main {

    private static final double POURCENTAGE_PREMIERE_OFFRE = 0.75;

    public static void main(String[] args) {
        System.out.println("=== Exemple 1: accord probable ===");
        lancerExemple("VOL-TP1", "CompagnieX", "Lyon", "Rome", "2026-12-15", 500, 650, 600, POURCENTAGE_PREMIERE_OFFRE, 0.10, 5);

        System.out.println();
        System.out.println("=== Exemple 2: budget acheteur trop bas ===");
        lancerExemple("VOL-TP2", "CompagnieX", "Paris", "Berlin", "2026-12-18", 520, 680, 500, POURCENTAGE_PREMIERE_OFFRE, 0.05, 5);

        System.out.println();
        System.out.println("=== Exemple 3: accord avec plus de tours ===");
        lancerExemple("VOL-TP3", "CompagnieY", "Nice", "Madrid", "2026-12-20", 720, 820, 780, POURCENTAGE_PREMIERE_OFFRE, 0.10, 8);
    }

    private static void lancerExemple(
        String serviceId,
        String compagnie,
        String depart,
        String arrivee,
        String date,
        int prixMinimalFournisseur,
        int prixAfficheFournisseur,
        int budgetAcheteur,
        double pourcentagePremiereOffre,
        double hausseMaxParTour,
        int maxSoumissions
    ) {
        Service service = new Service(serviceId, compagnie, depart, arrivee, date);

        AgentFournisseur fournisseur = new AgentFournisseur(
            "Fournisseur-" + serviceId,
            service,
            prixMinimalFournisseur,
            prixAfficheFournisseur
        );

        Preference preference = new Preference(compagnie);
        Contrainte contrainte = new Contrainte(budgetAcheteur, "2026-11-30", maxSoumissions);
        StrategieNegociation strategie = new StrategieNegociation(pourcentagePremiereOffre, hausseMaxParTour);

        AgentAcheteur acheteur = new AgentAcheteur(
            "Acheteur-" + serviceId,
            preference,
            contrainte,
            strategie
        );

        SessionNegociation session = new SessionNegociation(acheteur, fournisseur);
        session.lancer();
    }
}
