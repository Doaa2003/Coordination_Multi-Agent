public class Service {

    private String id;
    private String compagnie;
    private String depart;
    private String arrivee;
    private String date;

    public Service(String id, String compagnie, String depart, String arrivee, String date) {
        this.id = id;
        this.compagnie = compagnie;
        this.depart = depart;
        this.arrivee = arrivee;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public String getCompagnie() {
        return compagnie;
    }

    public String getDepart() {
        return depart;
    }

    public String getArrivee() {
        return arrivee;
    }

    public String getDate() {
        return date;
    }

    @Override
    public String toString() {
        return id + " [compagnie=" + compagnie + ", " + depart + " -> " + arrivee + ", date=" + date + "]";
    }
}
