package padre.service;

import padre.domain.AnprEventRecord;
import java.util.List;

public interface QueryService {

    List<AnprEventRecord> latestEvents(int limit);
}
