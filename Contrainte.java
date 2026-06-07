
public class Contrainte {

    private int budgetMax;
    private String dateLimiteAchat;
    private int maxSoumissions;

    public Contrainte(int budgetMax, String dateLimiteAchat, int maxSoumissions) {
        if (budgetMax < 0) {
            throw new IllegalArgumentException("Budget invalide");
        }
        if (maxSoumissions <= 0) {
            throw new IllegalArgumentException("Nombre de soumissions invalide");
        }
        this.budgetMax = budgetMax;
        this.dateLimiteAchat = dateLimiteAchat;
        this.maxSoumissions = maxSoumissions;
    }

    public int getBudgetMax() {
        return budgetMax;
    }

    public String getDateLimiteAchat() {
        return dateLimiteAchat;
    }

    public int getMaxSoumissions() {
        return maxSoumissions;
    }
}
