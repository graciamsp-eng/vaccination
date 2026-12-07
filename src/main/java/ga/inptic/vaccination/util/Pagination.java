package ga.inptic.vaccination.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class Pagination {
    public static final int TAILLE = 10;

    private Pagination() {}

    /** Construit la demande de page ; le champ de tri est contrôlé par une liste blanche. */
    public static Pageable demande(int page, String tri, String sens, Set<String> autorises, String parDefaut) {
        String champ = autorises.contains(tri) ? tri : parDefaut;
        Sort.Direction direction = "desc".equalsIgnoreCase(sens) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(Math.max(page, 0), TAILLE, Sort.by(direction, champ));
    }
}
