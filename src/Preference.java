import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Preference {

    private Set<String> compagniesPreferees;
    private Set<String> compagniesRefusees;

    public Preference(String compagniePreferee) {
        this.compagniesPreferees = new HashSet<>();
        this.compagniesRefusees = new HashSet<>();

        if (compagniePreferee != null && !compagniePreferee.isBlank()) {
            this.compagniesPreferees.add(compagniePreferee.trim());
        }
    }

    public Preference(Collection<String> compagniesPreferees, Collection<String> compagniesRefusees) {
        this.compagniesPreferees = new HashSet<>();
        this.compagniesRefusees = new HashSet<>();

        if (compagniesPreferees != null) {
            for (String compagnie : compagniesPreferees) {
                if (compagnie != null && !compagnie.isBlank()) {
                    this.compagniesPreferees.add(compagnie.trim());
                }
            }
        }

        if (compagniesRefusees != null) {
            for (String compagnie : compagniesRefusees) {
                if (compagnie != null && !compagnie.isBlank()) {
                    this.compagniesRefusees.add(compagnie.trim());
                }
            }
        }
    }

    public Set<String> getCompagniesPreferees() {
        return Collections.unmodifiableSet(compagniesPreferees);
    }

    public Set<String> getCompagniesRefusees() {
        return Collections.unmodifiableSet(compagniesRefusees);
    }

    public boolean estCompagnieRefusee(String compagnie) {
        if (compagnie == null) {
            return false;
        }
        return compagniesRefusees.contains(compagnie.trim());
    }

    public boolean estCompagniePreferee(String compagnie) {
        if (compagnie == null) {
            return false;
        }
        return compagniesPreferees.contains(compagnie.trim());
    }
}
