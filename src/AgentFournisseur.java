import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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
            // analyser le contenu pour recuperer depart/arrivee/dateVol et compagniesRefusees
            String contenu = dernierMessage.getContenu();
            // si le fournisseur a une date limite de vente et qu'elle est depassee,
            // refuser immediatement
            String dateLimiteVente = service.getDateLimiteVente();
            if (dateLimiteVente != null && !dateLimiteVente.isBlank()) {
                try {
                    LocalDate limite = LocalDate.parse(dateLimiteVente);
                    if (LocalDate.now().isAfter(limite)) {
                        typeMessageSortant = Message.Type.REFUSER;
                        contenuMessageSortant = "Refus: date limite vente depassee";
                        marquerTermine = true;
                        return;
                    }
                } catch (DateTimeParseException e) {
                    // si le parsing echoue, ne pas bloquer la logique; on continue
                }
            }
            String departReq = null, arriveeReq = null, dateVolReq = null;
            if (contenu != null) {
                // enlever crochets si presents
                String body = contenu;
                if (body.startsWith("[") && body.endsWith("]")) {
                    body = body.substring(1, body.length() - 1);
                }
                String[] parts = body.split(";");
                for (String p : parts) {
                    String[] kv = p.split("=", 2);
                    if (kv.length == 2) {
                        String k = kv[0].trim();
                        String v = kv[1].trim();
                        if (k.equalsIgnoreCase("depart")) departReq = v;
                        else if (k.equalsIgnoreCase("arrivee")) arriveeReq = v;
                        else if (k.equalsIgnoreCase("dateVol")) dateVolReq = v;
                    }
                }
            }

            // si le service propose par le fournisseur n'est pas compatible, refuser
            if (departReq != null && arriveeReq != null && dateVolReq != null) {
                if (!service.getDepart().equalsIgnoreCase(departReq)
                        || !service.getArrivee().equalsIgnoreCase(arriveeReq)
                        || !service.getDate().equalsIgnoreCase(dateVolReq)) {
                    typeMessageSortant = Message.Type.REFUSER;
                    contenuMessageSortant = "Refus: service incompatible";
                    marquerTermine = true;
                    return;
                }
            }

            // si le contenu inclut une liste de compagnies refusees, et si notre
            // compagnie y figure, on refuse immediatement
            if (contenu != null && contenu.contains("compagniesRefusees=")) {
                int idx = contenu.indexOf("compagniesRefusees=");
                String rest = contenu.substring(idx + "compagniesRefusees=".length());
                // retirer eventuel ']' a la fin
                if (rest.contains("]")) {
                    rest = rest.substring(0, rest.indexOf(']'));
                }
                String[] refuses = rest.split(",");
                for (String r : refuses) {
                    if (r != null && r.trim().equalsIgnoreCase(service.getCompagnie())) {
                        typeMessageSortant = Message.Type.REFUSER;
                        contenuMessageSortant = "Refus: liste noire";
                        marquerTermine = true;
                        return;
                    }
                }
            }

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