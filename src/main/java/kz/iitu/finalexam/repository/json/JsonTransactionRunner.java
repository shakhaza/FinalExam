package kz.iitu.finalexam.repository.json;

import kz.iitu.finalexam.repository.TransactionRunner;

/**
 * «Транзакция» для JSON-хранилища. Настоящих транзакций у файлов нет; приложение однопользовательское,
 * поэтому работа просто выполняется по шагам. Все проверки сервисы делают до первой записи,
 * а настоящий откат есть в режиме JDBC.
 */
public class JsonTransactionRunner implements TransactionRunner {

    @Override
    public void runInTransaction(Runnable work) {
        work.run();
    }
}
