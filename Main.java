
import java.util.Set;

public class Main {

    private static final double POURCENTAGE_PREMIERE_OFFRE = 0.75;

    public static void main(String[] args) {

        System.out.println("=== Exemple 1: accord probable ===");

        lancerExemple(
                "VOL-TP1",
                "CompagnieX",
                "Lyon",
                "Rome",
                "2026-12-15",
                500,
                650,
                600,
                POURCENTAGE_PREMIERE_OFFRE,
                0.10,
                5
        );

        System.out.println();

        System.out.println("=== Exemple 2: budget acheteur trop bas ===");

        lancerExemple(
                "VOL-TP2",
                "CompagnieX",
                "Paris",
                "Berlin",
                "2026-12-18",
                520,
                680,
                500,
                POURCENTAGE_PREMIERE_OFFRE,
                0.05,
                5
        );

        System.out.println();

        System.out.println("=== Exemple 3: accord avec plus de tours ===");

        lancerExemple(
                "VOL-TP3",
                "CompagnieY",
                "Nice",
                "Madrid",
                "2026-12-20",
                720,
                820,
                780,
                POURCENTAGE_PREMIERE_OFFRE,
                0.10,
                8
        );

        System.out.println();

        System.out.println("=== Exemple 4: acheteur tres large ===");

        lancerExemple(
                "VOL-TP4",
                "CompagnieZ",
                "Marseille",
                "Lisbonne",
                "2026-12-22",
                560,
                740,
                900,
                POURCENTAGE_PREMIERE_OFFRE,
                0.12,
                6
        );

        System.out.println();

        System.out.println("=== Exemple 5: vendeur trop exigeant ===");

        lancerExemple(
                "VOL-TP5",
                "CompagnieW",
                "Lille",
                "Athènes",
                "2026-12-24",
                860,
                980,
                820,
                POURCENTAGE_PREMIERE_OFFRE,
                0.08,
                7
        );

        System.out.println();

        System.out.println("=== Exemple 6: accord rapide avec marge faible ===");

        lancerExemple(
                "VOL-TP6",
                "CompagnieQ",
                "Toulouse",
                "Prague",
                "2026-12-26",
                430,
                520,
                610,
                0.80,
                0.06,
                4
        );

        System.out.println();

        AlgorithmeCouplage.demonstrer();

        System.out.println();

        lancerExempleCoalitionSimple();

        System.out.println();

        lancerExempleCoalitionQuatreAgents();

        System.out.println();

        lancerExempleCoalitionCinqAgents();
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

        Service service = new Service(
                serviceId,
                compagnie,
                depart,
                arrivee,
                date
        );

        AgentFournisseur fournisseur = new AgentFournisseur(
                "Fournisseur-" + serviceId,
                service,
                prixMinimalFournisseur,
                prixAfficheFournisseur
        );

        Preference preference = new Preference(compagnie);

        Contrainte contrainte = new Contrainte(
                budgetAcheteur,
                "2026-11-30",
                maxSoumissions
        );

        StrategieNegociation strategie = new StrategieNegociation(
                pourcentagePremiereOffre,
                hausseMaxParTour
        );

        AgentAcheteur acheteur = new AgentAcheteur(
                "Acheteur-" + serviceId,
                preference,
                contrainte,
                strategie
        );

        SessionNegociation session
                = new SessionNegociation(acheteur, fournisseur);

        session.lancer();
    }

    private static void lancerExempleCoalitionSimple() {
        System.out.println("=== Exemple coalition simple: 3 agents ===");
        System.out.println("But: comparer IDP et IP sur une petite structure facile a lire.");

        AgentCoordinateurCoalition coordinateur
                = new AgentCoordinateurCoalition("Coordinateur");

        AgentFournisseur f1 = new AgentFournisseur(
                "F1",
                new Service(
                        "S1",
                        "CompagnieA",
                        "Lyon",
                        "Paris",
                        "2026-12-10"
                ),
                400,
                600
        );

        AgentFournisseur f2 = new AgentFournisseur(
                "F2",
                new Service(
                        "S2",
                        "CompagnieB",
                        "Lyon",
                        "Rome",
                        "2026-12-11"
                ),
                450,
                650
        );

        AgentFournisseur f3 = new AgentFournisseur(
                "F3",
                new Service(
                        "S3",
                        "CompagnieC",
                        "Lyon",
                        "Madrid",
                        "2026-12-12"
                ),
                500,
                700
        );

        coordinateur.ajouterAgent(f1);
        coordinateur.ajouterAgent(f2);
        coordinateur.ajouterAgent(f3);

        coordinateur.ajouterValeurCoalition(Set.of(f1), 20);
        coordinateur.ajouterValeurCoalition(Set.of(f2), 40);
        coordinateur.ajouterValeurCoalition(Set.of(f3), 30);

        coordinateur.ajouterValeurCoalition(Set.of(f1, f2), 70);
        coordinateur.ajouterValeurCoalition(Set.of(f1, f3), 60);
        coordinateur.ajouterValeurCoalition(Set.of(f2, f3), 65);

        coordinateur.ajouterValeurCoalition(Set.of(f1, f2, f3), 95);

        coordinateur.formerCoalitions(AlgorithmeCoalition.IDP);

        System.out.println();

        coordinateur.formerCoalitions(AlgorithmeCoalition.IP);

        System.out.println("Lecture: le programme teste les coalitions possibles et garde la meilleure partition.");
    }

    private static void lancerExempleCoalitionQuatreAgents() {
        System.out.println("=== Exemple coalition: 4 agents ===");
        System.out.println("But: montrer qu'une coalition peut etre une paire, puis une fusion plus grande si la valeur est meilleure.");

        AgentFournisseur f1 = new AgentFournisseur(
                "F1",
                new Service(
                        "S1",
                        "CompagnieA",
                        "Lyon",
                        "Paris",
                        "2026-12-10"
                ),
                400,
                600
        );

        AgentFournisseur f2 = new AgentFournisseur(
                "F2",
                new Service(
                        "S2",
                        "CompagnieB",
                        "Lyon",
                        "Rome",
                        "2026-12-11"
                ),
                450,
                650
        );

        AgentFournisseur f3 = new AgentFournisseur(
                "F3",
                new Service(
                        "S3",
                        "CompagnieC",
                        "Lyon",
                        "Madrid",
                        "2026-12-12"
                ),
                500,
                700
        );

        AgentCoordinateurCoalition coordinateur4
                = new AgentCoordinateurCoalition("Coordinateur-4");

        AgentFournisseur f4 = new AgentFournisseur(
                "F4",
                new Service(
                        "S4",
                        "CompagnieD",
                        "Lyon",
                        "Lisbonne",
                        "2026-12-13"
                ),
                520,
                720
        );

        coordinateur4.ajouterAgent(f1);
        coordinateur4.ajouterAgent(f2);
        coordinateur4.ajouterAgent(f3);
        coordinateur4.ajouterAgent(f4);

        coordinateur4.ajouterValeurCoalition(Set.of(f1), 20);
        coordinateur4.ajouterValeurCoalition(Set.of(f2), 40);
        coordinateur4.ajouterValeurCoalition(Set.of(f3), 30);
        coordinateur4.ajouterValeurCoalition(Set.of(f4), 50);

        coordinateur4.ajouterValeurCoalition(Set.of(f1, f2), 70);
        coordinateur4.ajouterValeurCoalition(Set.of(f1, f3), 60);
        coordinateur4.ajouterValeurCoalition(Set.of(f1, f4), 75);
        coordinateur4.ajouterValeurCoalition(Set.of(f2, f3), 65);
        coordinateur4.ajouterValeurCoalition(Set.of(f2, f4), 80);
        coordinateur4.ajouterValeurCoalition(Set.of(f3, f4), 78);

        coordinateur4.ajouterValeurCoalition(Set.of(f1, f2, f3), 95);
        coordinateur4.ajouterValeurCoalition(Set.of(f1, f2, f4), 102);
        coordinateur4.ajouterValeurCoalition(Set.of(f1, f3, f4), 98);
        coordinateur4.ajouterValeurCoalition(Set.of(f2, f3, f4), 105);

        coordinateur4.ajouterValeurCoalition(Set.of(f1, f2, f3, f4), 130);

        coordinateur4.formerCoalitions(AlgorithmeCoalition.IDP);

        System.out.println();

        coordinateur4.formerCoalitions(AlgorithmeCoalition.IP);

        System.out.println("Lecture: si une fusion de sous-structures augmente la valeur, elle est conservee.");
    }

    private static void lancerExempleCoalitionCinqAgents() {
        System.out.println("=== Exemple coalition: 5 agents ===");
        System.out.println("But: voir un cas un peu plus riche, avec davantage de partitions possibles.");

        AgentFournisseur f1 = new AgentFournisseur(
                "F1",
                new Service(
                        "S1",
                        "CompagnieA",
                        "Lyon",
                        "Paris",
                        "2026-12-10"
                ),
                400,
                600
        );

        AgentFournisseur f2 = new AgentFournisseur(
                "F2",
                new Service(
                        "S2",
                        "CompagnieB",
                        "Lyon",
                        "Rome",
                        "2026-12-11"
                ),
                450,
                650
        );

        AgentFournisseur f3 = new AgentFournisseur(
                "F3",
                new Service(
                        "S3",
                        "CompagnieC",
                        "Lyon",
                        "Madrid",
                        "2026-12-12"
                ),
                500,
                700
        );

        AgentFournisseur f4 = new AgentFournisseur(
                "F4",
                new Service(
                        "S4",
                        "CompagnieD",
                        "Lyon",
                        "Lisbonne",
                        "2026-12-13"
                ),
                520,
                720
        );

        AgentCoordinateurCoalition coordinateur5
                = new AgentCoordinateurCoalition("Coordinateur-5");

        AgentFournisseur f5 = new AgentFournisseur(
                "F5",
                new Service(
                        "S5",
                        "CompagnieE",
                        "Lyon",
                        "Athènes",
                        "2026-12-14"
                ),
                560,
                760
        );

        coordinateur5.ajouterAgent(f1);
        coordinateur5.ajouterAgent(f2);
        coordinateur5.ajouterAgent(f3);
        coordinateur5.ajouterAgent(f4);
        coordinateur5.ajouterAgent(f5);

        coordinateur5.ajouterValeurCoalition(Set.of(f1), 20);
        coordinateur5.ajouterValeurCoalition(Set.of(f2), 40);
        coordinateur5.ajouterValeurCoalition(Set.of(f3), 30);
        coordinateur5.ajouterValeurCoalition(Set.of(f4), 50);
        coordinateur5.ajouterValeurCoalition(Set.of(f5), 55);

        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2), 70);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f3), 60);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f4), 75);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f5), 82);
        coordinateur5.ajouterValeurCoalition(Set.of(f2, f3), 65);
        coordinateur5.ajouterValeurCoalition(Set.of(f2, f4), 80);
        coordinateur5.ajouterValeurCoalition(Set.of(f2, f5), 88);
        coordinateur5.ajouterValeurCoalition(Set.of(f3, f4), 78);
        coordinateur5.ajouterValeurCoalition(Set.of(f3, f5), 86);
        coordinateur5.ajouterValeurCoalition(Set.of(f4, f5), 90);

        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2, f3), 95);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2, f4), 102);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2, f5), 110);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f3, f4), 98);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f3, f5), 107);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f4, f5), 112);
        coordinateur5.ajouterValeurCoalition(Set.of(f2, f3, f4), 105);
        coordinateur5.ajouterValeurCoalition(Set.of(f2, f3, f5), 108);
        coordinateur5.ajouterValeurCoalition(Set.of(f2, f4, f5), 115);
        coordinateur5.ajouterValeurCoalition(Set.of(f3, f4, f5), 114);

        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2, f3, f4), 130);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2, f3, f5), 136);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2, f4, f5), 142);
        coordinateur5.ajouterValeurCoalition(Set.of(f1, f3, f4, f5), 140);
        coordinateur5.ajouterValeurCoalition(Set.of(f2, f3, f4, f5), 145);

        coordinateur5.ajouterValeurCoalition(Set.of(f1, f2, f3, f4, f5), 180);

        coordinateur5.formerCoalitions(AlgorithmeCoalition.IDP);

        System.out.println();

        coordinateur5.formerCoalitions(AlgorithmeCoalition.IP);

        System.out.println("Lecture: plus il y a d'agents, plus il y a de partitions a tester.");
    }
}
