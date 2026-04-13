package padre.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "padre")
public class PadreProperties {

    private String serviceName = "padre-anpr";
    private String version = "0.1.0";
    private int defaultQueryLimit = 100;
    private boolean thriftEnabled = true;
    private int thriftPort = 9090;

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public int getDefaultQueryLimit() {
        return defaultQueryLimit;
    }

    public void setDefaultQueryLimit(int defaultQueryLimit) {
        this.defaultQueryLimit = defaultQueryLimit;
    }

    public boolean isThriftEnabled() {
        return thriftEnabled;
    }

    public void setThriftEnabled(boolean thriftEnabled) {
        this.thriftEnabled = thriftEnabled;
    }

    public int getThriftPort() {
        return thriftPort;
    }

    public void setThriftPort(int thriftPort) {
        this.thriftPort = thriftPort;
    }
}
