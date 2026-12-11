package kz.iitu.finalexam.repository;

/**
 * Выполняет работу в одной транзакции: либо сохраняются все изменения, либо (при исключении) ни одного.
 * В JDBC это настоящая транзакция БД; в JSON-хранилище работа просто выполняется.
 */
public interface TransactionRunner {

    void runInTransaction(Runnable work);
}
