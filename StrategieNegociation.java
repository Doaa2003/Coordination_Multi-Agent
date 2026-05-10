public class StrategieNegociation {

    private int offreDepart;
    private double hausseMaxParTour;

    public StrategieNegociation(int offreDepart, double hausseMaxParTour) {
        this.offreDepart = offreDepart;
        this.hausseMaxParTour = hausseMaxParTour;
    }

    public int calculerPremiereOffre(Contrainte contrainte) {
        return Math.min(offreDepart, contrainte.getBudgetMax());
    }

    public int calculerOffreSuivante(int offreCourante, int contreOffre, Contrainte contrainte) {
        int limiteHausse = (int) Math.ceil(offreCourante * (1.0 + hausseMaxParTour));
        int objectif = Math.min(contreOffre, limiteHausse);
        return Math.min(objectif, contrainte.getBudgetMax());
    }
}
