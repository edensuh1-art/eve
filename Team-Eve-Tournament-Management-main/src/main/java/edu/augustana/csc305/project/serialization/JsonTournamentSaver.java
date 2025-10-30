package edu.augustana.csc305.project.serialization;

import edu.augustana.csc305.project.Tournament;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Persists {@link Tournament} instances as JSON using Gson.
 */
public class JsonTournamentSaver implements TournamentSaver {

    private final Gson gson;

    public JsonTournamentSaver() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
    }

    @Override
    public void saveTournaments(List<Tournament> tournaments, Path savePath) throws IOException {
        if (savePath == null) throw new IllegalArgumentException("savePath required");
        if (tournaments == null) throw new IllegalArgumentException("tournaments required");

        try (Writer writer = Files.newBufferedWriter(savePath)) {
            gson.toJson(tournaments, writer);
        }
    }

    @Override
    public List<Tournament> loadTournaments(Path loadPath) throws IOException {
        if (loadPath == null) throw new IllegalArgumentException("loadPath required");

        try (Reader reader = Files.newBufferedReader(loadPath)) {
            Tournament[] tournaments = gson.fromJson(reader, Tournament[].class);
            if (tournaments == null) {
                return new ArrayList<>();
            }
            return new ArrayList<>(Arrays.asList(tournaments));
        } catch (JsonParseException ex) {
            throw new IOException("Unable to parse tournaments JSON", ex);
        }
    }

    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        @Override
        public JsonPrimitive serialize(LocalDateTime src, java.lang.reflect.Type typeOfSrc, JsonSerializationContext context) {
            return src == null ? null : new JsonPrimitive(src.toString());
        }

        @Override
        public LocalDateTime deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type typeOfT,
                                         com.google.gson.JsonDeserializationContext context) {
            if (json == null || json.isJsonNull()) {
                return null;
            }
            return LocalDateTime.parse(json.getAsString());
        }
    }
}
