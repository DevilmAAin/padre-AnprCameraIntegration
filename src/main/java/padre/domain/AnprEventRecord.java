package padre.domain;

public record AnprEventRecord(
        String eventId,
        String cameraId,
        String licensePlate,
        long capturedAtEpochMs,
        double confidence
) {
}
