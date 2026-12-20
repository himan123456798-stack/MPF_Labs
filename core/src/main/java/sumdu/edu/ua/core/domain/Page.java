package sumdu.edu.ua.core.domain;

import java.util.List;

public record Page<T>(List<T> items, PageRequest request, long total) {
}
