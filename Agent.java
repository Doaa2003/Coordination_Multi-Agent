import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public abstract class Agent {

    protected String nom;          // nom de l’agent
    protected String but;          // but de l’agent
    protected List<String> infos;  // connaissances 
    private Queue<Message> boite;  // boite au lettres

    public Agent(String nom, String but){
        this.nom = nom;
        this.but = but;
        this.infos = new ArrayList<>();
        this.boite = new LinkedList<>();
    }

    protected abstract void communiquer();
    protected abstract void raisonner();
    protected abstract void decider();
    protected abstract void appliquer();

}

