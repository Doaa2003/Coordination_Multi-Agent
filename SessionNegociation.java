public class SessionNegociation {

    private AgentAcheteur acheteur;
    private AgentFournisseur fournisseur;
    private Service service;

    public SessionNegociation(AgentAcheteur acheteur, AgentFournisseur fournisseur) {
        this.acheteur = acheteur;
        this.fournisseur = fournisseur;
        this.service = fournisseur.getService();
    }

    public void lancer() {
        System.out.println("Debut session pour service: " + service);
        System.out.println("Budget max acheteur: " + acheteur.getContrainte().getBudgetMax() + " EUR");
        System.out.println("Prix min vendeur: " + fournisseur.getPrixMinimal() + " EUR");
        int pourcentage = (int) Math.round(acheteur.getStrategie().getPourcentagePremiereOffre() * 100);
        System.out.println("Pourcentage fixe premiere offre acheteur: " + pourcentage + "%");

        Offre offreInitiale = acheteur.creerPremiereOffre();
        System.out.println("Offre acheteur: " + offreInitiale.getMontant() + " EUR au tour " + offreInitiale.getTour());
        fournisseur.recevoir(new Message(acheteur, fournisseur, Message.Type.OFFRE, String.valueOf(offreInitiale.getMontant())));

        int dernierTourAffiche = offreInitiale.getTour();
        int maxCycles = 20;

        for (int i = 0; i < maxCycles && !acheteur.isTermine() && !fournisseur.isTermine(); i++) {
            fournisseur.cycle();

            if (fournisseur.isTermine()) {
                break;
            }

            acheteur.cycle();

            Offre offreCourante = acheteur.getDerniereOffre();
            if (!acheteur.isTermine() && offreCourante != null && offreCourante.getTour() > dernierTourAffiche) {
                System.out.println("Offre acheteur: " + offreCourante.getMontant() + " EUR au tour " + offreCourante.getTour());
                dernierTourAffiche = offreCourante.getTour();
            }
        }

        if (fournisseur.isAccordConclu()) {
            System.out.println("Accord: " + fournisseur.getDernierPrixAccorde() + " EUR");
        } else if (fournisseur.isTermine()) {
            System.out.println("Negociation terminee sans accord (fin cote fournisseur).");
        } else {
            System.out.println("Negociation terminee sans accord.");
        }
    }
}
