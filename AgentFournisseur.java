public class AgentFournisseur extends Agent {

    private Service service;
    private int prixMinimal;
    private int prixAffiche;
    private Message dernierMessage;
    private Agent destinataireDecision;
    private Message.Type typeMessageSortant;
    private String contenuMessageSortant;
    private boolean appliquerAccord;
    private int prixAccordCandidat;
    private boolean accordConclu;
    private int dernierPrixAccorde;
    private int dernierContreOffreEnvoye;
    private boolean termine;
    private boolean marquerTermine;

    public AgentFournisseur(String nom, Service service, int prixMinimal, int prixAffiche) {
        super(nom);
        this.service = service;
        this.prixMinimal = prixMinimal;
        this.prixAffiche = prixAffiche;
        this.dernierMessage = null;
        this.destinataireDecision = null;
        this.typeMessageSortant = null;
        this.contenuMessageSortant = null;
        this.appliquerAccord = false;
        this.prixAccordCandidat = 0;
        this.accordConclu = false;
        this.dernierPrixAccorde = 0;
        this.dernierContreOffreEnvoye = 0;
        this.termine = false;
        this.marquerTermine = false;
    }

    public Message.Type evaluerOffre(int montant) {
        if (montant >= prixMinimal) {
            return Message.Type.ACCEPTER;
        }
        return Message.Type.CONTRE_OFFRE;
    }

    public int calculerContreOffre(int offreAcheteur) {
        int reference = dernierContreOffreEnvoye > 0 ? dernierContreOffreEnvoye : prixAffiche;
        if (reference <= prixMinimal) {
            return prixMinimal;
        }
        int baisseMinimale = Math.max(1, (reference - prixMinimal) / 4);
        int proposition = reference - baisseMinimale;

        // Le vendeur garde une marge, mais baisse progressivement vers son minimum.
        int plancherAvecMarge = Math.max(prixMinimal, offreAcheteur + 20);
        if (proposition < plancherAvecMarge) {
            proposition = plancherAvecMarge;
        }

        return Math.max(prixMinimal, Math.min(reference - 1, proposition));
    }

    public Service getService() {
        return service;
    }

    public int getPrixMinimal() {
        return prixMinimal;
    }

    public boolean isAccordConclu() {
        return accordConclu;
    }

    public int getDernierPrixAccorde() {
        return dernierPrixAccorde;
    }

    public boolean isTermine() {
        return termine;
    }

    @Override
    protected void raisonner() {
        if (aDesMessages()) {
            dernierMessage = lireMessage();
        }
    }

    @Override
    protected void decider() {
        if (termine || dernierMessage == null) {
            return;
        }

        if (dernierMessage.getType() == Message.Type.DEMANDE_INFO) {
            destinataireDecision = dernierMessage.getExpediteur();
            typeMessageSortant = Message.Type.OFFRE;
            contenuMessageSortant = String.valueOf(prixAffiche);
            return;
        }

        if (dernierMessage.getType() == Message.Type.ACCEPTER) {
            int montantAccord = extraireMontant(dernierMessage.getContenu());
            appliquerAccord = true;
            prixAccordCandidat = montantAccord >= 0 ? montantAccord : dernierContreOffreEnvoye;
            marquerTermine = true;
            return;
        }

        if (dernierMessage.getType() == Message.Type.REFUSER) {
            marquerTermine = true;
            return;
        }

        if (dernierMessage.getType() != Message.Type.OFFRE) {
            return;
        }

        int montantOffre = extraireMontant(dernierMessage.getContenu());
        destinataireDecision = dernierMessage.getExpediteur();

        if (montantOffre < 0) {
            typeMessageSortant = Message.Type.REFUSER;
            contenuMessageSortant = "Montant invalide";
            marquerTermine = true;
            return;
        }

        Message.Type decision = evaluerOffre(montantOffre);
        if (decision == Message.Type.ACCEPTER) {
            typeMessageSortant = Message.Type.ACCEPTER;
            contenuMessageSortant = "Offre acceptee";
            appliquerAccord = true;
            prixAccordCandidat = montantOffre;
            marquerTermine = true;
        } else {
            int contreOffre = calculerContreOffre(montantOffre);
            typeMessageSortant = Message.Type.CONTRE_OFFRE;
            contenuMessageSortant = String.valueOf(contreOffre);
            dernierContreOffreEnvoye = contreOffre;
        }
    }

    @Override
    protected void appliquer() {
        if (marquerTermine) {
            termine = true;
        }

        if (appliquerAccord) {
            accordConclu = true;
            if (prixAccordCandidat > 0) {
                dernierPrixAccorde = prixAccordCandidat;
            }
            System.out.println("Vendeur accepte a: " + dernierPrixAccorde + " EUR");
        }
    }

    @Override
    protected void communiquer() {
        if (destinataireDecision != null && typeMessageSortant != null) {
            if (typeMessageSortant == Message.Type.OFFRE) {
                System.out.println("Vendeur propose: " + contenuMessageSortant + " EUR");
            } else if (typeMessageSortant == Message.Type.CONTRE_OFFRE) {
                System.out.println("Vendeur contre-propose: " + contenuMessageSortant + " EUR");
            } else if (typeMessageSortant == Message.Type.REFUSER) {
                System.out.println("Vendeur refuse");
            }
            envoyer(destinataireDecision, typeMessageSortant, contenuMessageSortant);
        }

        dernierMessage = null;
        destinataireDecision = null;
        typeMessageSortant = null;
        contenuMessageSortant = null;
        appliquerAccord = false;
        prixAccordCandidat = 0;
        marquerTermine = false;
    }

    private int extraireMontant(String contenu) {
        try {
            return Integer.parseInt(contenu.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}