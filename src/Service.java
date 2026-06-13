public class Service {

    private String id;
    private String compagnie;
    private String depart;
    private String arrivee;
    private String date;
    private String dateLimiteVente;

    public Service(String id, String compagnie, String depart, String arrivee, String date) {
        this(id, compagnie, depart, arrivee, date, null);
    }

    public Service(String id, String compagnie, String depart, String arrivee, String date, String dateLimiteVente) {
        this.id = id;
        this.compagnie = compagnie;
        this.depart = depart;
        this.arrivee = arrivee;
        this.date = date;
        this.dateLimiteVente = dateLimiteVente;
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

    public String getDateLimiteVente() {
        return dateLimiteVente;
    }

    @Override
    public String toString() {
        String base = id + " [compagnie=" + compagnie + ", " + depart + " -> " + arrivee + ", date=" + date;
        if (dateLimiteVente != null && !dateLimiteVente.isBlank()) {
            base += ", dateLimiteVente=" + dateLimiteVente;
        }
        base += "]";
        return base;
    }
}
