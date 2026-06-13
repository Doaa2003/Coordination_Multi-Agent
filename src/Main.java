
import java.util.List;
import java.util.Set;

public class Main {

    public static void main(String[] args) {

        //  PARTIE 1 : NÉGOCIATION BILATÉRALE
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
                                new Service("S-B", "CompagnieBeta", "Lyon", "Rome", "2026-12-15"), 520, 680),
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
                                new Service("S-Bad", "CompagnieBad", "Paris", "Berlin", "2026-12-18"), 300, 450),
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
                                new Service("S-L", "CompagnieLow", "Nice", "Madrid", "2026-12-20"), 550, 750)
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

        // --- Scénario 6: 75% du budget dépasse le prix affiché du vendeur ---
        // Ici, 75% de 1000 = 750, alors que le vendeur affiche 500.
        System.out.println("=== Scenario 6: offre initiale superieure au prix affiche du vendeur ===");
        int budgetAcheteurSeuil = 1000;
        int offreInitialeAttendue = (int) Math.round(budgetAcheteurSeuil * 0.75);
        System.out.println("Budget acheteur: " + budgetAcheteurSeuil + " EUR");
        System.out.println("75% du budget: " + offreInitialeAttendue + " EUR");
        AgentAcheteur acheteurSeuil = new AgentAcheteur(
                "Fanny",
                new Preference(List.of(), List.of()),
                new Contrainte(budgetAcheteurSeuil, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );
        new SessionNegociation(acheteurSeuil,
                new AgentFournisseur("CompagnieSeuil",
                        new Service("S-Seuil", "CompagnieSeuil", "Lyon", "Rome", "2026-12-15"), 500, 650)
        ).lancer();

        System.out.println();

        //  PARTIE 2 : COALITIONS (Q2)
        // --- Test: date limite de vente fournisseur ---
        lancerTestDateLimiteVente();

        // --- Test: un fournisseur qui a dépassé sa date limite parmi plusieurs ---
        lancerTestFournisseurExpireDansListe();

        AlgorithmeCouplage.demonstrer();

        System.out.println();

                lancerExempleCoalitionAutomatique();

        System.out.println();

                lancerExemplesCoalitionManuelles();
    }

        private static void lancerExempleCoalitionAutomatique() {
                System.out.println("=== Exemple coalition automatique: 3 agents ===");
                System.out.println("But: generer automatiquement les valeurs de coalition pour tester IDP et IP.");

        AgentCoordinateurCoalition coordinateur
                = new AgentCoordinateurCoalition("Coordinateur");

        AgentAcheteur a1 = new AgentAcheteur(
                "A1",
                new Preference(List.of(), List.of()),
                new Contrainte(600, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a2 = new AgentAcheteur(
                "A2",
                new Preference(List.of(), List.of()),
                new Contrainte(650, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a3 = new AgentAcheteur(
                "A3",
                new Preference(List.of(), List.of()),
                new Contrainte(700, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        coordinateur.ajouterAgent(a1);
        coordinateur.ajouterAgent(a2);
        coordinateur.ajouterAgent(a3);

        coordinateur.genererValeursAleatoires(10, 100, 42L);

        coordinateur.formerCoalitions(AlgorithmeCoalition.IDP);

        System.out.println();

        coordinateur.formerCoalitions(AlgorithmeCoalition.IP);

                System.out.println("Lecture: les valeurs sont generees automatiquement, puis IDP et IP cherchent la meilleure partition.");
        }

        private static void lancerExemplesCoalitionManuelles() {
                System.out.println("=== Exemples coalition manuels ===");
                System.out.println("But: utiliser des valeurs definies a la main pour montrer des coalitions non triviales.");

                lancerExempleCoalitionQuatreAgents();

                System.out.println();

                lancerExempleCoalitionCinqAgents();
    }

    private static void lancerExempleCoalitionQuatreAgents() {
                System.out.println("=== Exemple coalition manuel: 4 agents ===");
                System.out.println("But: montrer qu'une coalition peut etre une paire, puis une fusion plus grande si la valeur est meilleure.");

        AgentCoordinateurCoalition coordinateur4
                = new AgentCoordinateurCoalition("Coordinateur-4");

        AgentAcheteur a1 = new AgentAcheteur(
                "A1",
                new Preference(List.of(), List.of()),
                new Contrainte(600, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a2 = new AgentAcheteur(
                "A2",
                new Preference(List.of(), List.of()),
                new Contrainte(650, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a3 = new AgentAcheteur(
                "A3",
                new Preference(List.of(), List.of()),
                new Contrainte(700, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a4 = new AgentAcheteur(
                "A4",
                new Preference(List.of(), List.of()),
                new Contrainte(720, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        coordinateur4.ajouterAgent(a1);
        coordinateur4.ajouterAgent(a2);
        coordinateur4.ajouterAgent(a3);
        coordinateur4.ajouterAgent(a4);

        coordinateur4.ajouterValeurCoalition(Set.of(a1), 20);
        coordinateur4.ajouterValeurCoalition(Set.of(a2), 40);
        coordinateur4.ajouterValeurCoalition(Set.of(a3), 30);
        coordinateur4.ajouterValeurCoalition(Set.of(a4), 50);

        coordinateur4.ajouterValeurCoalition(Set.of(a1, a2), 70);
        coordinateur4.ajouterValeurCoalition(Set.of(a1, a3), 60);
        coordinateur4.ajouterValeurCoalition(Set.of(a1, a4), 75);
        coordinateur4.ajouterValeurCoalition(Set.of(a2, a3), 65);
        coordinateur4.ajouterValeurCoalition(Set.of(a2, a4), 80);
        coordinateur4.ajouterValeurCoalition(Set.of(a3, a4), 78);

        coordinateur4.ajouterValeurCoalition(Set.of(a1, a2, a3), 95);
        coordinateur4.ajouterValeurCoalition(Set.of(a1, a2, a4), 102);
        coordinateur4.ajouterValeurCoalition(Set.of(a1, a3, a4), 98);
        coordinateur4.ajouterValeurCoalition(Set.of(a2, a3, a4), 105);

        coordinateur4.ajouterValeurCoalition(Set.of(a1, a2, a3, a4), 130);

        coordinateur4.formerCoalitions(AlgorithmeCoalition.IDP);

        System.out.println();

        coordinateur4.formerCoalitions(AlgorithmeCoalition.IP);

                System.out.println("Lecture: les valeurs sont fixees manuellement pour illustrer une coalition non triviale.");
    }

    private static void lancerExempleCoalitionCinqAgents() {
                System.out.println("=== Exemple coalition manuel: 5 agents ===");
                System.out.println("But: voir un cas un peu plus riche, avec davantage de partitions possibles.");

        AgentCoordinateurCoalition coordinateur5
                = new AgentCoordinateurCoalition("Coordinateur-5");

        AgentAcheteur a1 = new AgentAcheteur(
                "A1",
                new Preference(List.of(), List.of()),
                new Contrainte(600, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a2 = new AgentAcheteur(
                "A2",
                new Preference(List.of(), List.of()),
                new Contrainte(650, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a3 = new AgentAcheteur(
                "A3",
                new Preference(List.of(), List.of()),
                new Contrainte(700, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a4 = new AgentAcheteur(
                "A4",
                new Preference(List.of(), List.of()),
                new Contrainte(720, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentAcheteur a5 = new AgentAcheteur(
                "A5",
                new Preference(List.of(), List.of()),
                new Contrainte(760, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        coordinateur5.ajouterAgent(a1);
        coordinateur5.ajouterAgent(a2);
        coordinateur5.ajouterAgent(a3);
        coordinateur5.ajouterAgent(a4);
        coordinateur5.ajouterAgent(a5);

        coordinateur5.ajouterValeurCoalition(Set.of(a1), 20);
        coordinateur5.ajouterValeurCoalition(Set.of(a2), 40);
        coordinateur5.ajouterValeurCoalition(Set.of(a3), 30);
        coordinateur5.ajouterValeurCoalition(Set.of(a4), 50);
        coordinateur5.ajouterValeurCoalition(Set.of(a5), 55);

        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2), 70);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a3), 60);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a4), 75);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a5), 82);
        coordinateur5.ajouterValeurCoalition(Set.of(a2, a3), 65);
        coordinateur5.ajouterValeurCoalition(Set.of(a2, a4), 80);
        coordinateur5.ajouterValeurCoalition(Set.of(a2, a5), 88);
        coordinateur5.ajouterValeurCoalition(Set.of(a3, a4), 78);
        coordinateur5.ajouterValeurCoalition(Set.of(a3, a5), 86);
        coordinateur5.ajouterValeurCoalition(Set.of(a4, a5), 90);

        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2, a3), 95);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2, a4), 102);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2, a5), 110);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a3, a4), 98);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a3, a5), 107);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a4, a5), 112);
        coordinateur5.ajouterValeurCoalition(Set.of(a2, a3, a4), 105);
        coordinateur5.ajouterValeurCoalition(Set.of(a2, a3, a5), 108);
        coordinateur5.ajouterValeurCoalition(Set.of(a2, a4, a5), 115);
        coordinateur5.ajouterValeurCoalition(Set.of(a3, a4, a5), 114);

        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2, a3, a4), 130);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2, a3, a5), 136);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2, a4, a5), 142);
        coordinateur5.ajouterValeurCoalition(Set.of(a1, a3, a4, a5), 140);
        coordinateur5.ajouterValeurCoalition(Set.of(a2, a3, a4, a5), 145);

        coordinateur5.ajouterValeurCoalition(Set.of(a1, a2, a3, a4, a5), 180);

        coordinateur5.formerCoalitions(AlgorithmeCoalition.IDP);

        System.out.println();

        coordinateur5.formerCoalitions(AlgorithmeCoalition.IP);

                System.out.println("Lecture: les valeurs sont fixees manuellement pour produire des groupes plus interessants.");
    }

    private static void lancerTestDateLimiteVente() {
        System.out.println("=== Test: date limite de vente pour fournisseur ===");

        AgentAcheteur acheteurTest = new AgentAcheteur(
                "TestAcheteur",
                new Preference(List.of(), List.of()),
                new Contrainte(1000, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        // Fournisseur avec dateLimiteVente passée
        AgentFournisseur vendeurPasse = new AgentFournisseur(
                "VendeurPasse",
                new Service("S-Passe", "VendeurPasse", "Lyon", "Rome", "2026-12-15", "2025-01-01"),
                300,
                500
        );

        // Fournisseur avec dateLimiteVente future
        AgentFournisseur vendeurOk = new AgentFournisseur(
                "VendeurOk",
                new Service("S-Ok", "VendeurOk", "Lyon", "Rome", "2026-12-15", "2026-12-01"),
                300,
                500
        );

        System.out.println("-- Session avec fournisseur qui a dépassé sa date limite de vente --");
        new SessionNegociation(acheteurTest, vendeurPasse).lancer();

        System.out.println();
        System.out.println("-- Session avec fournisseur dont la date limite de vente est valide --");
        new SessionNegociation(acheteurTest, vendeurOk).lancer();
        System.out.println();
    }

    private static void lancerTestFournisseurExpireDansListe() {
        System.out.println("=== Test: un fournisseur qui a dépassé sa date limite parmi plusieurs ===");

        AgentAcheteur acheteur = new AgentAcheteur(
                "AcheteurMulti",
                new Preference(List.of(), List.of()),
                new Contrainte(1000, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10)
        );

        AgentFournisseur fExpired = new AgentFournisseur(
                "FournExpired",
                new Service("S-Exp", "ExpiredCo", "Lyon", "Rome", "2026-12-15", "2025-01-01"),
                300,
                500
        );

        AgentFournisseur fValid1 = new AgentFournisseur(
                "FournOk1",
                new Service("S-Ok1", "OkCo1", "Lyon", "Rome", "2026-12-15", "2026-12-01"),
                320,
                520
        );

        AgentFournisseur fValid2 = new AgentFournisseur(
                "FournOk2",
                new Service("S-Ok2", "OkCo2", "Lyon", "Rome", "2026-12-15"),
                350,
                550
        );

        new AppelOffres(
                "ClientMulti",
                new Preference(List.of(), List.of()),
                new Contrainte(800, "2026-12-31", 5),
                new StrategieNegociation(0.75, 0.10),
                List.of(fExpired, fValid1, fValid2)
        ).lancer();

        System.out.println();
    }
}
