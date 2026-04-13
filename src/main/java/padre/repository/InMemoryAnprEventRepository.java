package padre.repository;

import padre.domain.AnprEventRecord;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

@Repository
public class InMemoryAnprEventRepository implements AnprEventRepository {

    private final ConcurrentLinkedDeque<AnprEventRecord> events = new ConcurrentLinkedDeque<>();

    @Override
    public void save(AnprEventRecord event) {
        events.addFirst(event);
    }

    @Override
    public List<AnprEventRecord> latest(int limit) {
        int safeLimit = Math.max(limit, 0);
        return events.stream()
                .sorted(Comparator.comparingLong(AnprEventRecord::capturedAtEpochMs).reversed())
                .limit(safeLimit)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
}