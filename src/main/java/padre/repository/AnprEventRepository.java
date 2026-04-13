package padre.repository;

import padre.domain.AnprEventRecord;
import java.util.List;

public interface AnprEventRepository {

    void save(AnprEventRecord event);

    List<AnprEventRecord> latest(int limit);
}
