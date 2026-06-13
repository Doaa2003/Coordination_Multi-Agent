import java.time.LocalDateTime;

public class Message {

    public enum Type {
        DEMANDE_INFO,
        OFFRE,
        CONTRE_OFFRE,
        ACCEPTER,
        REFUSER
    }

    private Agent expediteur;
    private Agent destinataire;
    private Type type;
    private String contenu;
    private LocalDateTime horodatage;

    public Message(Agent expediteur, Agent destinataire, Type type, String contenu) {
        this.expediteur = expediteur;
        this.destinataire = destinataire;
        this.type = type;
        this.contenu = contenu;
        this.horodatage = LocalDateTime.now();
    }

    public Agent getExpediteur() {
        return expediteur;
    }

    public Agent getDestinataire() {
        return destinataire;
    }

    public Type getType() {
        return type;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getHorodatage() {
        return horodatage;
    }
}
