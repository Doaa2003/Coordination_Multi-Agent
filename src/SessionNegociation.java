
import java.util.ArrayList;
import java.util.List;

public class SessionNegociation {

    private AgentAcheteur acheteur;
    private List<AgentFournisseur> fournisseurs;
    private Service service;

    public SessionNegociation(AgentAcheteur acheteur, AgentFournisseur fournisseur) {
        this(acheteur, List.of(fournisseur));
    }

    // Constructeur qui permet de fournir le besoin explicite de l'acheteur
    public SessionNegociation(AgentAcheteur acheteur, AgentFournisseur fournisseur, Service besoinAcheteur) {
        this(acheteur, List.of(fournisseur));
        this.service = besoinAcheteur;
    }

    public SessionNegociation(AgentAcheteur acheteur, List<AgentFournisseur> fournisseurs) {
        this.acheteur = acheteur;
        this.fournisseurs = new ArrayList<>(fournisseurs);
        this.service = this.fournisseurs.isEmpty() ? null : this.fournisseurs.get(0).getService();
    }

    public void lancer() {
        if (fournisseurs.isEmpty()) {
            System.out.println("Aucun fournisseur disponible pour la negociation.");
            return;
        }

        // Afficher les infos non privées : masquer la compagnie et ne pas afficher le budget
        System.out.println("Debut session pour service: " + service.getId() + " [" + service.getDepart() + " -> " + service.getArrivee() + ", date=" + service.getDate() + "]");
        System.out.println("Besoin acheteur: " + service.getDepart() + " -> " + service.getArrivee() + ", date=" + service.getDate());
        System.out.println("Regle de choix: l'acheteur prefere d'abord sa compagnie favorite, puis l'offre la plus basse parmi les offres recues.");
        int pourcentage = (int) Math.round(acheteur.getStrategie().getPourcentagePremiereOffre() * 100);
        System.out.println("Pourcentage fixe premiere offre acheteur: " + pourcentage + "%");

        // vérifier la date limite d'achat avant de lancer la prospection
        if (!acheteur.isDateValide()) {
            System.out.println("Negociation annulee: date limite d'achat depassee (" + acheteur.getContrainte().getDateLimiteAchat() + ").");
            return;
        }

        acheteur.demarrerRechercheVendeur();

        for (AgentFournisseur fournisseur : fournisseurs) {
            // construire le contenu detaille du DEMANDE_INFO pour affichage
            StringBuilder sb = new StringBuilder();
            sb.append("[dateLimite=").append(acheteur.getContrainte().getDateLimiteAchat())
                    .append(";depart=").append(service.getDepart())
                    .append(";arrivee=").append(service.getArrivee())
                    .append(";dateVol=").append(service.getDate());
            if (acheteur.getPreference() != null && !acheteur.getPreference().getCompagniesRefusees().isEmpty()) {
                sb.append(";compagniesRefusees=").append(String.join(",", acheteur.getPreference().getCompagniesRefusees()));
            }
            sb.append("]");

            System.out.println("Acheteur envoie DEMANDE_INFO: " + sb.toString());

            fournisseur.recevoir(new Message(acheteur, fournisseur, Message.Type.DEMANDE_INFO, sb.toString()));
        }

        for (AgentFournisseur fournisseur : fournisseurs) {
            fournisseur.cycle();
            acheteur.cycle();
        }

        AgentFournisseur vendeurChoisi = acheteur.choisirVendeur();
        if (vendeurChoisi == null) {
            // si aucune offre recue, verifier si au moins un fournisseur a refuse
            boolean refusExplicite = false;
            for (AgentFournisseur f : fournisseurs) {
                if (f.getDernierTypeEnvoye() == Message.Type.REFUSER) {
                    refusExplicite = true;
                    break;
                }
            }
            if (refusExplicite) {
                System.out.println("Aucun fournisseur n'a propose d'offre exploitable (refus explicite recu).");
            } else {
                System.out.println("Aucune offre exploitable n'a ete recuperee.");
            }
            return;
        }

        Integer offreChoisie = acheteur.getMontantOffreChoisie();
        System.out.println("Offres recues: ");
        for (AgentFournisseur fournisseur : fournisseurs) {
            Integer montant = acheteur.getOffresRecues().get(fournisseur);
            if (montant != null) {
                System.out.println("- " + fournisseur.getNom() + " (prix min=" + fournisseur.getPrixMinimal() + " EUR) propose " + montant + " EUR");
            }
        }

        System.out.println("Vendeur choisi: " + vendeurChoisi.getNom() + " (prix min=" + vendeurChoisi.getPrixMinimal() + " EUR)" + (offreChoisie != null ? " avec une offre initiale de " + offreChoisie + " EUR" : ""));

        // préparer et envoyer la première offre via le cycle de l'acheteur
        acheteur.preparerPremiereOffre(vendeurChoisi);
        // exécuter un cycle complet pour que l'acheteur applique et communique
        acheteur.cycle();

        // afficher la premiere offre de l'acheteur si elle existe
        Offre premiere = acheteur.getDerniereOffre();
        if (premiere != null) {
            System.out.println("Offre acheteur: " + premiere.getMontant() + " EUR au tour " + premiere.getTour());
        }

        int dernierTourAffiche = acheteur.getDerniereOffre() != null ? acheteur.getDerniereOffre().getTour() : 0;
        int maxCycles = 20;

        for (int i = 0; i < maxCycles && !acheteur.isTermine() && !vendeurChoisi.isTermine(); i++) {
            // traiter le fournisseur puis l'acheteur pour que l'acheteur reçoive
            // et traite les messages d'acceptation envoyés par le fournisseur
            vendeurChoisi.cycle();
            acheteur.cycle();

            Offre offreCourante = acheteur.getDerniereOffre();
            if (!acheteur.isTermine() && offreCourante != null && offreCourante.getTour() > dernierTourAffiche) {
                System.out.println("Offre acheteur: " + offreCourante.getMontant() + " EUR au tour " + offreCourante.getTour());
                dernierTourAffiche = offreCourante.getTour();
            }
        }

        if (vendeurChoisi.isAccordConclu()) {
            System.out.println("Accord: " + vendeurChoisi.getDernierPrixAccorde() + " EUR");
        } else if (vendeurChoisi.isTermine()) {
            System.out.println("Negociation terminee sans accord (fin cote fournisseur).");
        } else {
            System.out.println("Negociation terminee sans accord.");
        }
    }
}
