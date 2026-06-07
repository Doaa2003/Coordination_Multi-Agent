
import java.util.List;
import java.util.Set;

public class Main {

    public static void main(String[] args) {

        // ================================================================
        //  PARTIE 1 : NÉGOCIATION BILATÉRALE
        // ================================================================

        // --- Scénario 1: appel d'offres, 3 fournisseurs pour la même route ---
        // L'acheteur compare 3 compagnies Lyon→Rome et retient le meilleur prix.
        System.out.println("=== Scenario 1: appel d'offres - 3 fournisseurs pour Lyon->Rome ===");
        new AppelOffres(
                "Alice",
                new Preference(List.of(), List.of()),
                new Contrainte(650, "2026-11-30", 6),
                new StrategieNegociation(0.75, 0.10),
                List.of(
                        new AgentFournisseur("CompagnieAlpha",
                                new Service("S-A", "CompagnieAlpha", "Lyon", "Rome", "2026-12-15"), 480, 700),
                        new AgentFournisseur("CompagnieBeta",
                                new Service("S-B", "CompagnieBeta",  "Lyon", "Rome", "2026-12-15"), 520, 680),
                        new AgentFournisseur("CompagnieGamma",
                                new Service("S-G", "CompagnieGamma", "Lyon", "Rome", "2026-12-15"), 560, 660)
                )
        ).lancer();

        System.out.println();

        // --- Scénario 2: une compagnie est sur liste noire ---
        // CompagnieBad refuse dès le DEMANDE_INFO ; CompagnieBonne trouve un accord.
        System.out.println("=== Scenario 2: appel d'offres - une compagnie sur liste noire ===");
        new AppelOffres(
                "Bob",
                new Preference(List.of(), List.of("CompagnieBad")),
                new Contrainte(700, "2026-11-30", 5),
                new StrategieNegociation(0.75, 0.10),
                List.of(
                        new AgentFournisseur("CompagnieBad",
                                new Service("S-Bad",  "CompagnieBad",   "Paris", "Berlin", "2026-12-18"), 300, 450),
                        new AgentFournisseur("CompagnieBonne",
                                new Service("S-Good", "CompagnieBonne", "Paris", "Berlin", "2026-12-18"), 400, 560)
                )
        ).lancer();

        System.out.println();

        // --- Scénario 3: budget insuffisant pour tous les fournisseurs ---
        // Aucun accord n'est possible ; les négociations s'épuisent.
        System.out.println("=== Scenario 3: appel d'offres - budget trop bas pour tous ===");
        new AppelOffres(
                "Chloe",
                new Preference(List.of(), List.of()),
                new Contrainte(450, "2026-11-30", 5),
                new StrategieNegociation(0.75, 0.08),
                List.of(
                        new AgentFournisseur("CompagniePremium",
                                new Service("S-P", "CompagniePremium", "Nice", "Madrid", "2026-12-20"), 600, 820),
                        new AgentFournisseur("CompagnieLow",
                                new Service("S-L", "CompagnieLow",     "Nice", "Madrid", "2026-12-20"), 550, 750)
                )
        ).lancer();

        System.out.println();

        // --- Scénario 4: service incompatible ---
        // L'acheteur veut Paris→Madrid ; le fournisseur propose Lyon→Rome.
        System.out.println("=== Scenario 4: service incompatible ===");
        AgentAcheteur acheteurIncompatible = new AgentAcheteur(
                "David",
                new Preference(List.of(), List.of()),
                new Contrainte(800, "2026-11-30", 5),
                new StrategieNegociation(0.75, 0.10)
        );
        new SessionNegociation(acheteurIncompatible,
                new AgentFournisseur("CompagnieY",
                        new Service("S-Incompat", "CompagnieY", "Lyon", "Rome", "2026-12-15"), 400, 550),
                new Service("REQ-Incompat", acheteurIncompatible.getNom(), "Paris", "Madrid", "2026-12-20")
        ).lancer();

        System.out.println();

        // --- Scénario 5: date limite d'achat dépassée ---
        // La session est annulée avant même l'envoi du DEMANDE_INFO.
        System.out.println("=== Scenario 5: date limite d'achat depassee ===");
        AgentAcheteur acheteurDate = new AgentAcheteur(
                "Emma",
                new Preference(List.of(), List.of()),
                new Contrainte(700, "2025-01-01", 5),
                new StrategieNegociation(0.75, 0.10)
        );
        new SessionNegociation(acheteurDate,
                new AgentFournisseur("CompagnieX",
                        new Service("S-Date", "CompagnieX", "Paris", "Berlin", "2026-12-30"), 400, 550)
        ).lancer();

        System.out.println();

        // ================================================================
        //  PARTIE 2 : COALITIONS (Q2)
        // ================================================================

        AlgorithmeCouplage.demonstrer();

        System.out.println();

        lancerExempleCoalitionSimple();

        System.out.println();

        lancerExempleCoalitionQuatreAgents();

        System.out.println();

        lancerExempleCoalitionCinqAgents();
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
