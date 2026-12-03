package daos;

import javafx.collections.ObservableList;

/**
 * Interfaz genérica de acceso a datos (patrón DAO).
 * <p>
 * Define las operaciones básicas CRUD que implementa cada DAO del sistema.
 * Los DAOs mantienen una {@link ObservableList} sincronizada con la base de datos,
 * de modo que las vistas se actualizan solas cuando cambian los datos.
 *
 * @param <T> tipo de objeto que administra el DAO
 * @author Camila Medina
 * @version 1.1
 */
public interface DAO<T>{

    /**
     * @return la lista observable con todos los objetos cargados
     */
    ObservableList<T> getAll();

    /**
     * Busca un objeto por su identificador.
     *
     * @param id identificador del objeto
     * @return el objeto encontrado, o {@code null} si no existe
     */
    T get(String id);

    /**
     * Guarda un objeto nuevo en la base de datos y lo agrega a la lista.
     *
     * @param t objeto a guardar
     */
    void create(T t);

    /**
     * Actualiza en la base de datos un objeto existente.
     *
     * @param t objeto con los datos modificados
     */
    void update(T t);

    /**
     * Elimina un objeto de la base de datos y de la lista.
     *
     * @param t objeto a eliminar
     */
    void delete(T t);
}
