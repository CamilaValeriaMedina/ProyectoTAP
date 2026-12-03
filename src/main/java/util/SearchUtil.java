package util;

import java.text.Normalizer;

/**
 * Utilidades para las barras de búsqueda de la aplicación.
 * <p>
 * La comparación no distingue mayúsculas de minúsculas ni acentos
 * e ignora espacios de más. Si se escriben
 * varias palabras, todas deben aparecer en alguno de los campos, sin
 * importar el orden.
 *
 * @author Camila Medina
 * @version 1.0
 */
public final class SearchUtil {

    private SearchUtil() {
    }

    /**
     * Normaliza un texto para compararlo: minúsculas, sin acentos
     * y con un solo espacio entre palabras.
     *
     * @param text texto a normalizar (puede ser {@code null})
     * @return el texto normalizado, o cadena vacía si era {@code null}
     */
    public static String normalize(String text) {
        if (text == null) return "";
        String noAccents = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return noAccents.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    /**
     * Indica si el texto buscado coincide con alguno de los campos.
     *
     * @param query  texto escrito en la barra de búsqueda
     * @param fields campos del registro (nombre, correo, especialidad...)
     * @return {@code true} si la búsqueda está vacía o si cada palabra
     *         buscada aparece en al menos uno de los campos
     */
    public static boolean matches(String query, String... fields) {
        String q = normalize(query);
        if (q.isEmpty()) return true;

        StringBuilder all = new StringBuilder();
        for (String f : fields) all.append(normalize(f)).append(' ');
        String haystack = all.toString();

        for (String word : q.split(" ")) {
            if (!haystack.contains(word)) return false;
        }
        return true;
    }
}
