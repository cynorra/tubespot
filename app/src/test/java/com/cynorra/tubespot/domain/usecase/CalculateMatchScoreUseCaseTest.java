package com.cynorra.tubespot.domain.usecase;

import static org.junit.Assert.assertEquals;

import com.cynorra.tubespot.domain.model.User;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CalculateMatchScoreUseCaseTest {

    private final CalculateMatchScoreUseCase useCase = new CalculateMatchScoreUseCase();

    private static User user(List<String> artists, List<String> tracks) {
        return new User("id", "name", "photo", "role", "instrument", artists, tracks);
    }

    @Test
    public void nullUsers_returnZero() {
        assertEquals(0f, useCase.execute(null, user(Collections.emptyList(), Collections.emptyList())), 0f);
        assertEquals(0f, useCase.execute(user(Collections.emptyList(), Collections.emptyList()), null), 0f);
    }

    @Test
    public void nullArtistOrTrackLists_returnZero() {
        User withNullArtists = user(null, Collections.emptyList());
        User other = user(Collections.emptyList(), Collections.emptyList());
        assertEquals(0f, useCase.execute(withNullArtists, other), 0f);

        User withNullTracks = user(Collections.emptyList(), null);
        assertEquals(0f, useCase.execute(withNullTracks, other), 0f);
    }

    @Test
    public void commonArtistsAndTracks_areWeightedAndAveraged() {
        User a = user(Arrays.asList("Daft Punk", "Tame Impala", "The Weeknd"),
                Arrays.asList("Starboy", "Blinding Lights"));
        User b = user(Arrays.asList("Daft Punk", "Tame Impala", "Radiohead"),
                Arrays.asList("Starboy", "Fake Plastic Trees"));

        // 2 common artists * 2f + 1 common track * 1f = 5f; 5f / 30f
        float expected = 5f / 30f;
        assertEquals(expected, useCase.execute(a, b), 0.0001f);
    }

    @Test
    public void score_isCappedAtOne() {
        List<String> manyArtists = Arrays.asList(
                "A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8", "A9", "A10",
                "A11", "A12", "A13", "A14", "A15", "A16", "A17", "A18", "A19", "A20");
        User a = user(manyArtists, Collections.emptyList());
        User b = user(manyArtists, Collections.emptyList());

        assertEquals(1.0f, useCase.execute(a, b), 0f);
    }

    @Test
    public void noOverlap_returnsZero() {
        User a = user(Collections.singletonList("Daft Punk"), Collections.singletonList("Starboy"));
        User b = user(Collections.singletonList("Radiohead"), Collections.singletonList("Karma Police"));
        assertEquals(0f, useCase.execute(a, b), 0f);
    }
}
