package uno.solver;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

final class Json {
    static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .registerTypeAdapter(Instant.class, (JsonDeserializer<Instant>) (json, type, ctx) -> {
                try {
                    return OffsetDateTime.parse(json.getAsString()).toInstant();
                } catch (DateTimeParseException | UnsupportedOperationException | IllegalStateException e) {
                    throw new JsonParseException("invalid timestamp", e);
                }
            })
            .registerTypeAdapter(Solution.class, (JsonDeserializer<Solution>) (json, type, ctx) ->
                    json.isJsonObject() ? new Solution(json.getAsJsonObject()) : null)
            .create();

    private Json() {
    }
}
