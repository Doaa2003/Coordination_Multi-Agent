public class StrategieNegociation {

    private double pourcentagePremiereOffre;
    private double hausseMaxParTour;

    public StrategieNegociation(double pourcentagePremiereOffre, double hausseMaxParTour) {
        if (pourcentagePremiereOffre <= 0.0 || pourcentagePremiereOffre > 1.0) {
            throw new IllegalArgumentException("Le pourcentage de premiere offre doit etre dans ]0, 1]");
        }
        this.pourcentagePremiereOffre = pourcentagePremiereOffre;
        this.hausseMaxParTour = hausseMaxParTour;
    }

    public int calculerPremiereOffre(Contrainte contrainte) {
        int montant = (int) Math.round(contrainte.getBudgetMax() * pourcentagePremiereOffre);
        return Math.max(1, Math.min(montant, contrainte.getBudgetMax()));
    }

    public int calculerOffreSuivante(int offreCourante, int contreOffre, Contrainte contrainte) {
        int limiteHausse = (int) Math.ceil(offreCourante * (1.0 + hausseMaxParTour));
        int objectif = Math.min(contreOffre, limiteHausse);
        return Math.min(objectif, contrainte.getBudgetMax());
    }

    public double getPourcentagePremiereOffre() {
        return pourcentagePremiereOffre;
    }
}
