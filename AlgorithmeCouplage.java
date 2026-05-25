import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class AlgorithmeCouplage {

	public static void demonstrer() {
		System.out.println("=== Exemple coalition (partie a): couplage / fusion ===");
		System.out.println("But: former des paires puis fusionner si la coalition obtient une reduction.");

		demonstrerCas(
				"Cas 1: groupe homogène",
				creerAcheteurs(
						new Acheteur("A1", "Vol", "CompagnieA", 250),
						new Acheteur("A2", "Vol", "CompagnieA", 280),
						new Acheteur("A3", "Vol", "CompagnieA", 310),
						new Acheteur("A4", "Vol", "CompagnieA", 340),
						new Acheteur("A5", "Vol", "CompagnieA", 390)
				)
		);

		demonstrerCas(
				"Cas 2: groupe mixte",
				creerAcheteurs(
						new Acheteur("B1", "Hotel", "CompagnieB", 180),
						new Acheteur("B2", "Vol", "CompagnieB", 260),
						new Acheteur("B3", "Vol", "CompagnieC", 240),
						new Acheteur("B4", "Train", "CompagnieC", 300)
				)
		);

		demonstrerCas(
				"Cas 3: petite coalition",
				creerAcheteurs(
						new Acheteur("C1", "Vol", "CompagnieD", 120),
						new Acheteur("C2", "Vol", "CompagnieD", 130),
						new Acheteur("C3", "Vol", "CompagnieE", 150)
				)
		);
	}

	private static void demonstrerCas(String titre, List<Acheteur> acheteurs) {
		System.out.println("--- " + titre + " ---");
		List<Coalition> coalitions = formerCoalitions(acheteurs);
		for (Coalition coalition : coalitions) {
			System.out.println(coalition);
		}
	}

	private static List<Acheteur> creerAcheteurs(Acheteur... acheteurs) {
		List<Acheteur> resultat = new ArrayList<>();
		for (Acheteur acheteur : acheteurs) {
			resultat.add(acheteur);
		}
		return resultat;
	}

	public static List<Coalition> formerCoalitions(List<Acheteur> acheteurs) {
		List<Coalition> coalitions = new ArrayList<>();
		for (Acheteur acheteur : acheteurs) {
			coalitions.add(new Coalition(acheteur));
		}

		boolean fusionEffectuee;
		do {
			fusionEffectuee = false;
			MeilleureFusion meilleureFusion = trouverMeilleureFusion(coalitions);

			if (meilleureFusion != null && meilleureFusion.gain > 0) {
				coalitions.remove(meilleureFusion.coalition1);
				coalitions.remove(meilleureFusion.coalition2);
				coalitions.add(meilleureFusion.fusion);
				fusionEffectuee = true;
				System.out.println(
						"Fusion: " + meilleureFusion.coalition1.resume() +
						" + " + meilleureFusion.coalition2.resume() +
						" => " + meilleureFusion.fusion.resume() +
						" | reduction=" + String.format(java.util.Locale.ROOT, "%.1f%%", meilleureFusion.fusion.getTauxReduction() * 100)
				);
			}
		} while (fusionEffectuee);

		return coalitions;
	}

	private static MeilleureFusion trouverMeilleureFusion(List<Coalition> coalitions) {
		MeilleureFusion meilleure = null;

		for (int i = 0; i < coalitions.size(); i++) {
			for (int j = i + 1; j < coalitions.size(); j++) {
				Coalition coalition1 = coalitions.get(i);
				Coalition coalition2 = coalitions.get(j);
				Coalition fusion = coalition1.fusionner(coalition2);

				double valeurAvant = EvaluateurCoalition.calculerValeur(coalition1)
						+ EvaluateurCoalition.calculerValeur(coalition2);
				double valeurApres = EvaluateurCoalition.calculerValeur(fusion);
				double gain = valeurApres - valeurAvant;

				if (meilleure == null || gain > meilleure.gain) {
					meilleure = new MeilleureFusion(coalition1, coalition2, fusion, gain);
				}
			}
		}

		return meilleure;
	}

	private static final class MeilleureFusion {
		private final Coalition coalition1;
		private final Coalition coalition2;
		private final Coalition fusion;
		private final double gain;

		private MeilleureFusion(Coalition coalition1, Coalition coalition2, Coalition fusion, double gain) {
			this.coalition1 = coalition1;
			this.coalition2 = coalition2;
			this.fusion = fusion;
			this.gain = gain;
		}
	}

	public static final class Acheteur {
		private final String nom;
		private final String service;
		private final String compagnie;
		private final double budget;

		public Acheteur(String nom, String service, String compagnie, double budget) {
			this.nom = nom;
			this.service = service;
			this.compagnie = compagnie;
			this.budget = budget;
		}

		public String getNom() {
			return nom;
		}

		public String getService() {
			return service;
		}

		public String getCompagnie() {
			return compagnie;
		}

		public double getBudget() {
			return budget;
		}

		@Override
		public boolean equals(Object objet) {
			if (this == objet) {
				return true;
			}
			if (!(objet instanceof Acheteur autre)) {
				return false;
			}
			return Objects.equals(nom, autre.nom);
		}

		@Override
		public int hashCode() {
			return Objects.hash(nom);
		}

		@Override
		public String toString() {
			return nom + "(" + budget + ")";
		}
	}

	public static final class Coalition {
		private final List<Acheteur> membres;
		private final Acheteur leader;

		public Coalition(Acheteur acheteur) {
			this.membres = new ArrayList<>();
			this.membres.add(acheteur);
			this.leader = acheteur;
		}

		public Coalition(List<Acheteur> membres) {
			this.membres = new ArrayList<>(membres);
			this.membres.sort(Comparator.comparing(Acheteur::getNom));
			this.leader = choisirLeader();
		}

		public Coalition fusionner(Coalition autre) {
			List<Acheteur> nouveauxMembres = new ArrayList<>(membres);
			nouveauxMembres.addAll(autre.membres);
			return new Coalition(nouveauxMembres);
		}

		public int taille() {
			return membres.size();
		}

		public List<Acheteur> getMembres() {
			return new ArrayList<>(membres);
		}

		public Acheteur getLeader() {
			return leader;
		}

		public double budgetTotal() {
			double total = 0;
			for (Acheteur acheteur : membres) {
				total += acheteur.getBudget();
			}
			return total;
		}

		public double getTauxReduction() {
			double base = 0.04 * membres.size();
			double bonusHomogeneite = 0;
			if (memeService()) {
				bonusHomogeneite += 0.05;
			}
			if (memeCompagnie()) {
				bonusHomogeneite += 0.03;
			}
			return Math.min(0.35, base + bonusHomogeneite);
		}

		public double getMontantReduction() {
			return budgetTotal() * getTauxReduction();
		}

		public double getPrixApresReduction() {
			return budgetTotal() - getMontantReduction();
		}

		private boolean memeService() {
			String reference = membres.get(0).getService();
			for (Acheteur acheteur : membres) {
				if (!Objects.equals(reference, acheteur.getService())) {
					return false;
				}
			}
			return true;
		}

		private boolean memeCompagnie() {
			String reference = membres.get(0).getCompagnie();
			for (Acheteur acheteur : membres) {
				if (!Objects.equals(reference, acheteur.getCompagnie())) {
					return false;
				}
			}
			return true;
		}

		public String resume() {
			List<String> noms = new ArrayList<>();
			for (Acheteur acheteur : membres) {
				noms.add(acheteur.getNom());
			}
			return noms.toString() + " | leader=" + leader.getNom();
		}

		public String signature() {
			List<String> noms = new ArrayList<>();
			for (Acheteur acheteur : membres) {
				noms.add(acheteur.getNom());
			}
			noms.sort(String::compareTo);
			return String.join("|", noms);
		}

		private Acheteur choisirLeader() {
			Acheteur meilleur = membres.get(0);
			for (Acheteur acheteur : membres) {
				if (acheteur.getBudget() > meilleur.getBudget()) {
					meilleur = acheteur;
				}
			}
			return meilleur;
		}

		@Override
		public String toString() {
			return "Coalition " + resume()
					+ " -> total=" + String.format(java.util.Locale.ROOT, "%.2f", budgetTotal())
					+ " | reduction=" + String.format(java.util.Locale.ROOT, "%.1f%%", getTauxReduction() * 100)
					+ " | apres remise=" + String.format(java.util.Locale.ROOT, "%.2f", getPrixApresReduction());
		}
	}

	public static final class EvaluateurCoalition {
		private EvaluateurCoalition() {
		}

		public static double calculerValeur(Coalition coalition) {
			double montantReduction = coalition.getMontantReduction();
			double budgetMin = Double.MAX_VALUE;
			String serviceReference = coalition.membres.get(0).getService();
			String compagnieReference = coalition.membres.get(0).getCompagnie();

			boolean memeService = true;
			boolean memeCompagnie = true;

			for (Acheteur acheteur : coalition.membres) {
				budgetMin = Math.min(budgetMin, acheteur.getBudget());
				if (!Objects.equals(serviceReference, acheteur.getService())) {
					memeService = false;
				}
				if (!Objects.equals(compagnieReference, acheteur.getCompagnie())) {
					memeCompagnie = false;
				}
			}

			double budgetMoyen = coalition.budgetTotal() / coalition.taille();
			double coeffEquilibre = budgetMin / budgetMoyen;
			double coeffTaille = 1.0 + (0.75 * (coalition.taille() - 1));
			double coeffService = memeService ? 1.15 : 0.95;
			double coeffCompagnie = memeCompagnie ? 1.10 : 0.96;
			double coeffAleatoire = coeffAleatoire(coalition.signature());

			return montantReduction * coeffEquilibre * coeffTaille * coeffService * coeffCompagnie * coeffAleatoire;
		}

		private static double coeffAleatoire(String signature) {
			Random random = new Random(signature.hashCode());
			return 0.8 + (random.nextDouble() * 0.4);
		}
	}
}