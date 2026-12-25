package ru.study.qa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

final class IslandTest {
    @ParameterizedTest
    @CsvSource({"0,0,0,0","5,-1,0,0","5,6,0,0","5,3,-1,0","5,3,0,-1"})
    void rejectsImpossibleInitialState(int cap, int plants, int rabbits, int foxes) {
        assertThrows(IllegalArgumentException.class, () -> new Island(cap,plants,rabbits,foxes));
    }

    @Test
    void snapshotShowsInitialState() {
        assertEquals(new Island.Snapshot(0,3,2,1),new Island(5,3,2,1).snapshot());
    }

    @Test
    void growthRespectsCapacityEvenAtIntegerLimit() {
        Island island=new Island(5,4,0,0);
        assertEquals(new Island.Snapshot(1,5,0,0),island.advance(Integer.MAX_VALUE));
    }

    @Test
    void rabbitsUseAtMostAvailablePlants() {
        Island island=new Island(5,1,3,0);
        assertEquals(new Island.Snapshot(1,0,1,0),island.advance(0));
    }

    @Test
    void predatorsDoNotEatMorePreyThanAvailable() {
        Island island=new Island(5,4,2,3);
        assertEquals(new Island.Snapshot(1,2,0,2),island.advance(0));
    }

    @Test
    void progressionCarriesPopulationAcrossDays() {
        Island island=new Island(8,5,3,1);
        assertEquals(new Island.Snapshot(1,3,2,1),island.advance(1));
        assertEquals(new Island.Snapshot(2,2,1,1),island.advance(1));
    }

    @Test
    void rejectsNegativeGrowthWithoutChangingState() {
        Island island=new Island(5,3,2,1);
        assertThrows(IllegalArgumentException.class, () -> island.advance(-1));
        assertEquals(new Island.Snapshot(0,3,2,1),island.snapshot());
    }

    @Test
    void independentInstancesDoNotShareState() {
        Island first=new Island(10,4,3,1);
        Island second=new Island(10,4,3,1);
        first.advance(0);
        assertEquals(new Island.Snapshot(0,4,3,1),second.snapshot());
    }
}
