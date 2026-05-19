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
    }

    public Offre creerPremiereOffre() {
        int montant = strategie.calculerPremiereOffre(contrainte);
        this.derniereOffre = new Offre(this, montant, 1);
        this.nbOffres = 1;
        return derniereOffre;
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
        if (aDesMessages()) {
            dernierMessage = lireMessage();
            if (dernierMessage.getType() == Message.Type.ACCEPTER || dernierMessage.getType() == Message.Type.REFUSER) {
                marquerTermine = true;
            }
        }
    }

    @Override
    protected void decider() {
        if (termine || dernierMessage == null) {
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

                if (nouveauMontant <= offreCourante || nouveauMontant > contrainte.getBudgetMax()) {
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

        if (dernierMessage.getType() == Message.Type.DEMANDE_INFO) {
            destinataireDecision = dernierMessage.getExpediteur();
            if (derniereOffre == null) {
                typeMessageSortant = Message.Type.OFFRE;
                creerNouvelleOffre = true;
                montantOffreCandidate = strategie.calculerPremiereOffre(contrainte);
            } else {
                typeMessageSortant = Message.Type.OFFRE;
            }
        }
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
