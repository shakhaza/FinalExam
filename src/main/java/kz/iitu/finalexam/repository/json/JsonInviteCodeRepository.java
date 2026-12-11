package kz.iitu.finalexam.repository.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kz.iitu.finalexam.model.user.InviteCode;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.repository.InviteCodeRepository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Коды приглашения в файле invite_codes.json. Как и {@link JsonUserRepository},
 * каждый метод читает файл заново, а synchronized не даёт двум потокам писать одновременно.
 */
public class JsonInviteCodeRepository implements InviteCodeRepository {

    private final JsonFile file;

    public JsonInviteCodeRepository(Path dataDirectory) {
        this.file = new JsonFile(dataDirectory.resolve("invite_codes.json"));
    }

    @Override
    public synchronized Optional<InviteCode> findById(String code) {
        for (InviteCode inviteCode : readAll()) {
            if (inviteCode.getCode().equals(code)) {
                return Optional.of(inviteCode);
            }
        }
        return Optional.empty();
    }

    /** Новые коды — первыми. */
    @Override
    public synchronized List<InviteCode> findAll() {
        List<InviteCode> codes = readAll();
        codes.sort((first, second) -> second.getCreatedAt().compareTo(first.getCreatedAt()));
        return codes;
    }

    @Override
    public synchronized void save(InviteCode inviteCode) {
        List<InviteCode> codes = readAll();
        codes.removeIf(existing -> existing.getCode().equals(inviteCode.getCode()));
        codes.add(inviteCode);
        writeAll(codes);
    }

    @Override
    public synchronized void deleteById(String code) {
        List<InviteCode> codes = readAll();
        codes.removeIf(existing -> existing.getCode().equals(code));
        writeAll(codes);
    }

    @Override
    public synchronized boolean saveUsageIfUnused(InviteCode usedCode) {
        Optional<InviteCode> stored = findById(usedCode.getCode());
        if (stored.isEmpty() || stored.get().isUsed()) {
            return false;
        }
        save(usedCode);
        return true;
    }

    private List<InviteCode> readAll() {
        List<InviteCode> codes = new ArrayList<>();
        for (JsonElement record : file.read()) {
            codes.add(fromJson(record.getAsJsonObject()));
        }
        return codes;
    }

    private void writeAll(List<InviteCode> codes) {
        JsonArray records = new JsonArray();
        for (InviteCode code : codes) {
            records.add(toJson(code));
        }
        file.write(records);
    }

    private static JsonObject toJson(InviteCode code) {
        JsonObject json = new JsonObject();
        json.addProperty("code", code.getCode());
        json.addProperty("role", code.getRole().name());
        json.addProperty("createdBy", code.getCreatedBy().toString());
        json.addProperty("createdAt", code.getCreatedAt().toString());
        json.addProperty("expiresAt", code.getExpiresAt().toString());
        json.addProperty("usedBy", JsonFile.textOf(code.getUsedBy()));
        json.addProperty("usedAt", JsonFile.textOf(code.getUsedAt()));
        return json;
    }

    private static InviteCode fromJson(JsonObject json) {
        return new InviteCode(json.get("code").getAsString(), Role.valueOf(json.get("role").getAsString()),
                JsonFile.getUuid(json, "createdBy"), JsonFile.getInstant(json, "createdAt"),
                JsonFile.getInstant(json, "expiresAt"), JsonFile.getUuid(json, "usedBy"),
                JsonFile.getInstant(json, "usedAt"));
    }
}
