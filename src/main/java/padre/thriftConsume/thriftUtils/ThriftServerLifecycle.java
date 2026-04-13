package padre.thriftConsume.thriftUtils;

import jakarta.annotation.PreDestroy;
import org.apache.thrift.server.TServer;
import org.apache.thrift.server.TThreadPoolServer;
import org.apache.thrift.transport.TServerSocket;
import org.apache.thrift.transport.TServerTransport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import padre.config.PadreProperties;
import padre.thriftConsume.thrift.IngestionService;

@Component
public class ThriftServerLifecycle implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(ThriftServerLifecycle.class);

    private final PadreProperties properties;
    private final ThriftIngestionHandler ingestionHandler;

    private volatile TServer server;
    private volatile TServerTransport serverTransport;
    private volatile Thread serverThread;
    private volatile boolean running;

    public ThriftServerLifecycle(PadreProperties properties, ThriftIngestionHandler ingestionHandler) {
        this.properties = properties;
        this.ingestionHandler = ingestionHandler;
    }

    @Override
    public void start() {
        if (!properties.isThriftEnabled()) {
            log.info("Thrift server disabled by configuration");
            return;
        }

        if (running) {
            return;
        }

        IngestionService.Processor<ThriftIngestionHandler> processor =
                new IngestionService.Processor<>(ingestionHandler);

        try {
            serverTransport = new TServerSocket(properties.getThriftPort());
            server = new TThreadPoolServer(new TThreadPoolServer.Args(serverTransport).processor(processor));
            serverThread = new Thread(() -> {
                log.info("Thrift IngestionService listening on port {}", properties.getThriftPort());
                server.serve();
            }, "thrift-server-thread");
            serverThread.setDaemon(false);
            serverThread.start();
            running = true;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to start Thrift server", ex);
        }
    }

    @PreDestroy
    @Override
    public void stop() {
        if (server != null && server.isServing()) {
            server.stop();
            log.info("Thrift server stopped");
        }
        if (serverTransport != null) {
            serverTransport.close();
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }
}
