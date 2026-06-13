
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class AgentAcheteur extends Agent {

    private Preference preference;
    private Contrainte contrainte;
    private StrategieNegociation strategie;
    private Offre derniereOffre;
    private int nbOffres;
    private boolean termine;
    private Message dernierMessage;
    private Agent destinataireDecision;
    private Message.Type typeMessageSortant;
    private String contenuMessageSortant;
    private boolean marquerTermine;
    private boolean creerNouvelleOffre;
    private int montantOffreCandidate;
    private boolean phaseRechercheVendeur;
    private Map<Agent, Integer> offresRecues;
    private AgentFournisseur vendeurChoisi;
    private Integer montantOffreChoisie;

    public AgentAcheteur(String nom, Preference preference, Contrainte contrainte, StrategieNegociation strategie) {
        super(nom);
        this.preference = preference;
        this.contrainte = contrainte;
        this.strategie = strategie;
        this.nbOffres = 0;
        this.termine = false;
        this.dernierMessage = null;
        this.destinataireDecision = null;
        this.typeMessageSortant = null;
        this.contenuMessageSortant = null;
        this.marquerTermine = false;
        this.creerNouvelleOffre = false;
        this.montantOffreCandidate = 0;
        this.phaseRechercheVendeur = false;
        this.offresRecues = new LinkedHashMap<>();
        this.vendeurChoisi = null;
        this.montantOffreChoisie = null;
    }

    /**
     * Prépare la première offre destinée à un fournisseur. Ne l'envoie pas
     * directement : elle sera envoyée lorsque `cycle()` appellera `communiquer()`.
     */
    public void preparerPremiereOffre(Agent destinataire) {
        int montant = strategie.calculerPremiereOffre(contrainte);
        Integer prixAnnonce = offresRecues.get(destinataire);
        if (prixAnnonce != null) {
            montant = Math.min(montant, prixAnnonce);
        }
        this.derniereOffre = new Offre(this, montant, 1);
        this.nbOffres = 1;
        this.destinataireDecision = destinataire;
        this.typeMessageSortant = Message.Type.OFFRE;
        this.creerNouvelleOffre = false; // deja cree
        this.contenuMessageSortant = String.valueOf(montant);
    }

    /**
     * Vérifie si la date limite d'achat n'est pas dépassée.
     */
    public boolean isDateValide() {
        String dateLimite = contrainte.getDateLimiteAchat();
        if (dateLimite == null || dateLimite.isBlank()) {
            return true;
        }
        try {
            LocalDate limite = LocalDate.parse(dateLimite);
            return !LocalDate.now().isAfter(limite);
        } catch (DateTimeParseException e) {
            return true;
        }
    }

    public Offre creerPremiereOffre() {
        int montant = strategie.calculerPremiereOffre(contrainte);
        this.derniereOffre = new Offre(this, montant, 1);
        this.nbOffres = 1;
        return derniereOffre;
    }

    public void demarrerRechercheVendeur() {
        phaseRechercheVendeur = true;
        offresRecues.clear();
        vendeurChoisi = null;
        montantOffreChoisie = null;
    }

    public Map<Agent, Integer> getOffresRecues() {
        return Collections.unmodifiableMap(offresRecues);
    }

    public AgentFournisseur getVendeurChoisi() {
        return vendeurChoisi;
    }

    public Integer getMontantOffreChoisie() {
        return montantOffreChoisie;
    }

    public AgentFournisseur choisirVendeur() {
        AgentFournisseur meilleurFournisseur = null;
        Integer meilleurMontant = null;

        for (Map.Entry<Agent, Integer> entree : offresRecues.entrySet()) {
            if (!(entree.getKey() instanceof AgentFournisseur)) {
                continue;
            }

            AgentFournisseur fournisseur = (AgentFournisseur) entree.getKey();
            // Exclure les compagnies explicitement refusees
            if (preference != null && preference.estCompagnieRefusee(fournisseur.getService().getCompagnie())) {
                continue;
            }
            int montant = entree.getValue();

            if (meilleurFournisseur == null) {
                meilleurFournisseur = fournisseur;
                meilleurMontant = montant;
                continue;
            }

            boolean fournisseurPrefere = preference.estCompagniePreferee(fournisseur.getService().getCompagnie());
            boolean meilleurPrefere = preference.estCompagniePreferee(meilleurFournisseur.getService().getCompagnie());

            if (fournisseurPrefere && !meilleurPrefere) {
                meilleurFournisseur = fournisseur;
                meilleurMontant = montant;
                continue;
            }

            if (fournisseurPrefere == meilleurPrefere && montant < meilleurMontant) {
                meilleurFournisseur = fournisseur;
                meilleurMontant = montant;
            }
        }

        vendeurChoisi = meilleurFournisseur;
        montantOffreChoisie = meilleurMontant;
        phaseRechercheVendeur = false;
        return vendeurChoisi;
    }

    public boolean accepterPrix(int prix) {
        return prix <= contrainte.getBudgetMax();
    }

    public boolean isTermine() {
        return termine;
    }

    public Contrainte getContrainte() {
        return contrainte;
    }

    public Preference getPreference() {
        return preference;
    }

    public StrategieNegociation getStrategie() {
        return strategie;
    }

    public Offre getDerniereOffre() {
        return derniereOffre;
    }

    @Override
    protected void raisonner() {
        if (!aDesMessages()) {
            return;
        }

        dernierMessage = lireMessage();

        if (dernierMessage.getType() == Message.Type.OFFRE && phaseRechercheVendeur) {
            int montant = extraireMontant(dernierMessage.getContenu());
            if (montant >= 0) {
                offresRecues.put(dernierMessage.getExpediteur(), montant);
            }
            dernierMessage = null;
            return;
        }

        if (phaseRechercheVendeur && (dernierMessage.getType() == Message.Type.REFUSER || dernierMessage.getType() == Message.Type.ACCEPTER)) {
            dernierMessage = null;
            return;
        }

        if (dernierMessage.getType() == Message.Type.ACCEPTER || dernierMessage.getType() == Message.Type.REFUSER) {
            marquerTermine = true;
        }
    }

    @Override
    protected void decider() {
        if (termine || dernierMessage == null) {
            return;
        }

        if (phaseRechercheVendeur && dernierMessage.getType() == Message.Type.OFFRE) {
            return;
        }

        if (dernierMessage.getType() == Message.Type.CONTRE_OFFRE) {
            int contreOffre = extraireMontant(dernierMessage.getContenu());
            destinataireDecision = dernierMessage.getExpediteur();

            if (contreOffre == -1) {
                typeMessageSortant = Message.Type.REFUSER;
                contenuMessageSortant = "Montant invalide";
                marquerTermine = true;
                return;
            }

            if (nbOffres >= contrainte.getMaxSoumissions()) {
                typeMessageSortant = Message.Type.REFUSER;
                contenuMessageSortant = "Refus: contraintes atteintes";
                marquerTermine = true;
            } else {
                int offreCourante = derniereOffre != null ? derniereOffre.getMontant() : strategie.calculerPremiereOffre(contrainte);
                int nouveauMontant = strategie.calculerOffreSuivante(offreCourante, contreOffre, contrainte);

                // accepter si le fournisseur propose un montant acceptable
                // (n'accepte que si la contre-offre est dans la limite
                // que l'acheteur est prêt à monter ce tour)
                if (accepterPrix(contreOffre) && contreOffre <= nouveauMontant) {
                    typeMessageSortant = Message.Type.ACCEPTER;
                    contenuMessageSortant = String.valueOf(contreOffre);
                    marquerTermine = true;
                    return;
                }

                if (nouveauMontant <= offreCourante) {
                    typeMessageSortant = Message.Type.REFUSER;
                    contenuMessageSortant = "Refus: contraintes atteintes";
                    marquerTermine = true;
                } else {
                    typeMessageSortant = Message.Type.OFFRE;
                    creerNouvelleOffre = true;
                    montantOffreCandidate = nouveauMontant;
                }
            }
            return;
        }

        // Note: la branche DEMANDE_INFO a ete retiree car un acheteur n'est jamais
        // destinataire d'un DEMANDE_INFO (il envoie ce message aux fournisseurs).
        // Ce code etait du code mort et a ete supprimé pour clarifier la logique.
    }

    @Override
    protected void appliquer() {
        if (marquerTermine) {
            termine = true;
        }

        if (creerNouvelleOffre) {
            if (derniereOffre == null) {
                nbOffres = 1;
            } else {
                nbOffres++;
            }
            derniereOffre = new Offre(this, montantOffreCandidate, nbOffres);
        }

        if (typeMessageSortant == Message.Type.OFFRE && derniereOffre != null) {
            contenuMessageSortant = String.valueOf(derniereOffre.getMontant());
        }
    }

    @Override
    protected void communiquer() {
        if (destinataireDecision != null && typeMessageSortant != null) {
            envoyer(destinataireDecision, typeMessageSortant, contenuMessageSortant);
        }

        dernierMessage = null;
        destinataireDecision = null;
        typeMessageSortant = null;
        contenuMessageSortant = null;
        marquerTermine = false;
        creerNouvelleOffre = false;
        montantOffreCandidate = 0;
    }

    private int extraireMontant(String contenu) {
        try {
            return Integer.parseInt(contenu.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
