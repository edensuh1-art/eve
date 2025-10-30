package edu.augustana.csc305.project.serialization;

import edu.augustana.csc305.project.Tournament;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Interface describing how tournaments are persisted to disk.
 */
public interface TournamentSaver {

    /**
     * Saves the provided tournaments to the given path.
     *
     * @param tournaments tournaments to write
     * @param savePath destination path
     * @throws IOException if the tournaments cannot be written
     */
    void saveTournaments(List<Tournament> tournaments, Path savePath) throws IOException;

    /**
     * Loads tournaments from the provided path.
     *
     * @param loadPath path to read from
     * @return tournaments that were loaded (possibly empty)
     * @throws IOException if the tournaments cannot be read or parsed
     */
    List<Tournament> loadTournaments(Path loadPath) throws IOException;
}
