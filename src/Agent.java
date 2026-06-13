import java.util.LinkedList;
import java.util.Queue;

public abstract class Agent {

    protected String nom;
    private Queue<Message> boite;
    private Message.Type dernierTypeEnvoye;

    public Agent(String nom) {
        this.nom = nom;
        this.boite = new LinkedList<>();
    }

    public String getNom() {
        return nom;
    }

    public void recevoir(Message message) {
        boite.add(message);
    }

    protected Message lireMessage() {
        return boite.poll();
    }

    protected boolean aDesMessages() {
        return !boite.isEmpty();
    }

    protected void envoyer(Agent destinataire, Message.Type type, String contenu) {
        Message message = new Message(this, destinataire, type, contenu);
        this.dernierTypeEnvoye = type;
        destinataire.recevoir(message);
    }

    public Message.Type getDernierTypeEnvoye() {
        return dernierTypeEnvoye;
    }

    public void cycle() {
        raisonner();
        decider();
        appliquer();
        communiquer();
    }

    protected abstract void raisonner();
    protected abstract void decider();
    protected abstract void appliquer();
    protected abstract void communiquer();
}

