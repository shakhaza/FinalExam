package kz.iitu.finalexam.repository.jdbc;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchemaInitializerTest {

    @Test
    void splitsStatementsAndDropsComments() {
        String script = """
                -- комментарий
                CREATE TABLE a (id INT); -- хвост

                CREATE INDEX b ON a (id);
                -- последний комментарий
                """;

        assertEquals(List.of("CREATE TABLE a (id INT)", "CREATE INDEX b ON a (id)"),
                SchemaInitializer.splitStatements(script));
    }

    @Test
    void realSchemaScriptIsIdempotentDdl() throws IOException {
        String script;
        try (InputStream in = SchemaInitializerTest.class.getResourceAsStream(SchemaInitializer.SCHEMA_SCRIPT)) {
            assertNotNull(in, "db/schema.sql должен быть в ресурсах");
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        List<String> statements = SchemaInitializer.splitStatements(script);

        assertEquals(6, statements.size());
        for (String sql : statements) {
            assertTrue(sql.contains("IF NOT EXISTS"), "команда должна быть идемпотентной: " + sql);
        }
    }
}
