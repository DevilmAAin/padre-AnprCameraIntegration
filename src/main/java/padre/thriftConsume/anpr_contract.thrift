namespace java padre.thriftDigestion.thrift

struct ANPREvent {
  1: string eventId,
  2: string licensePlate,
  3: optional string vehicleType,
  5: optional string color,
  6: optional string brand,
  7: optional double confidence,
  8: optional string originList,
  9: optional string cameraId,
  10: optional i64 capturedAtEpochMs,
  11: Camera camera
}

struct Camera {
  1: string cameraId,
  2: optional string name,
  3: optional string ip,
  5: optional string model,
  6: optional string serialNumber,
  7: optional string locationId,
  10: optional i64 lastSeenEpochMs
}

struct Ack {
  1: bool success,
  2: string message,
  3: optional string code
}

struct HealthStatus {
  1: bool ok,
  2: string camera,
  3: i64 timestampEpochMs,
  4: optional string version
}

struct QueryRequest {
  1: optional string plate,
  2: optional string cameraId,
  3: optional i64 fromEpochMs,
  4: optional i64 toEpochMs,
  5: optional i32 page,
  6: optional i32 pageSize
}

struct QueryResult {
  1: i64 total,
  2: i32 page,
  3: i32 pageSize,
  4: list<ANPREvent> items
}

service HealthService {
  HealthStatus ping(),
  HealthStatus getStatus(),
  oneway void reportHeartbeat(1: string cameraId, 2: i64 observedAtEpochMs)
}

service IngestionService {
  oneway void submitEvent(1: ANPREvent event),
  oneway void submitBatch(1: list<ANPREvent> events)
}

service QueryService {
  QueryResult searchEvents(1: QueryRequest request),
  list<ANPREvent> latestEvents(1: i32 limit),
  list<ANPREvent> searchByPlate(1: string plate, 2: i64 fromEpochMs, 3: i64 toEpochMs)
}

service CameraRegistryService {
  Ack registerCamera(1: Camera camera),
  Ack updateCamera(1: Camera camera),
  Camera getCamera(1: string cameraId),
  list<Camera> listCameras(1: bool activeOnly),
  oneway void updateCameraHeartbeat(1: string cameraId, 2: i64 lastSeenEpochMs)
}
