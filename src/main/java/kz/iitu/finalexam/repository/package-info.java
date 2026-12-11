/**
 * Хранение данных. Паттерн Repository: интерфейс Repository&lt;T, ID&gt; и две реализации каждого
 * репозитория — JSON-файлы (по умолчанию) и PostgreSQL через JDBC. Режим выбирает {@link kz.iitu.finalexam.repository.Storage}.
 */
package kz.iitu.finalexam.repository;
