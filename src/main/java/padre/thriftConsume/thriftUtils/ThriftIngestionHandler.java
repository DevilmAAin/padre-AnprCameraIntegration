package padre.thriftConsume.thriftUtils;

import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import padre.domain.AnprEventRecord;
import padre.repository.AnprEventRepository;
import padre.thriftConsume.thrift.ANPREvent;
import padre.thriftConsume.thrift.IngestionService;

import java.util.List;
import java.util.UUID;

@Component
public class ThriftIngestionHandler implements IngestionService.Iface {

    private static final Logger log = LoggerFactory.getLogger(ThriftIngestionHandler.class);

    private final AnprEventRepository repository;

    public ThriftIngestionHandler(AnprEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void submitEvent(ANPREvent event) throws TException {
        if (event == null) {
            return;
        }

        logIncomingEvent(event);
        repository.save(map(event));
    }

    @Override
    public void submitBatch(List<ANPREvent> events) throws TException {
        if (events == null || events.isEmpty()) {
            return;
        }

        for (ANPREvent event : events) {
            if (event != null) {
                logIncomingEvent(event);
                repository.save(map(event));
            }
        }
        log.debug("Thrift batch ingested: {} events", events.size());
    }

    private void logIncomingEvent(ANPREvent event) {
        String eventId = event.isSetEventId() ? event.getEventId() : "N/A";
        String plate = event.isSetLicensePlate() ? event.getLicensePlate() : "N/A";
        String cameraId = resolveCameraId(event);
        long capturedAt = event.isSetCapturedAtEpochMs() ? event.getCapturedAtEpochMs() : -1L;
        double confidence = event.isSetConfidence() ? event.getConfidence() : 0.0d;

        log.info("Received event -> id: {}, plate: {}, camera: {}, capturedAt: {}, confidence: {}",
                eventId, plate, cameraId, capturedAt, confidence);
    }

    private AnprEventRecord map(ANPREvent event) {
        String eventId = event.isSetEventId() ? event.getEventId() : UUID.randomUUID().toString();
        String cameraId = resolveCameraId(event);
        String licensePlate = event.isSetLicensePlate() ? event.getLicensePlate() : "";
        long capturedAt = event.isSetCapturedAtEpochMs() ? event.getCapturedAtEpochMs() : System.currentTimeMillis();
        double confidence = event.isSetConfidence() ? event.getConfidence() : 0.0d;

        return new AnprEventRecord(eventId, cameraId, licensePlate, capturedAt, confidence);
    }

    private String resolveCameraId(ANPREvent event) {
        if (event.isSetCameraId()) {
            return event.getCameraId();
        }
        if (event.isSetCamera() && event.getCamera().isSetCameraId()) {
            return event.getCamera().getCameraId();
        }
        return "unknown-camera";
    }
}