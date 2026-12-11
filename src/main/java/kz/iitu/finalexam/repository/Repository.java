package kz.iitu.finalexam.repository;

import java.util.List;
import java.util.Optional;

/**
 * Паттерн Repository: сервисы работают с хранилищем через этот интерфейс и не знают,
 * где лежат данные — в JSON-файле или в PostgreSQL.
 *
 * @param <T>  тип сущности
 * @param <ID> тип идентификатора
 */
public interface Repository<T, ID> {

    /** Найти по идентификатору; пустой Optional — если такой записи нет. */
    Optional<T> findById(ID id);

    List<T> findAll();

    /** Сохранить: вставить новую сущность или обновить существующую с тем же идентификатором. */
    void save(T entity);

    void deleteById(ID id);
}
